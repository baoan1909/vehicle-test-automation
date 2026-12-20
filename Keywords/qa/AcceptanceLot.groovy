package qa

import java.time.LocalDate

class AcceptanceLot {
    static Map prepareWithoutPricing(Fixtures fixtures,int capacity=5, LocalDate subscriptionDate=null) {
        LocalAcceptanceDb.requireLocal()
        Map lot = fixtures.newLot()
        String lotPath = '/parking/parking-lots/' + lot.id
        Set plans = null
        Set vehicleTypes = null
        if (subscriptionDate) {
            String effective = subscriptionDate.toString()
            plans = Support.list('partner_admin','/catalog/price-plans').findAll { plan ->
                plan.organizationId == lot.data.organizationId && plan.isActive == true &&
                    plan.appliesTo == 'CUSTOMER' && plan.effectiveFrom <= effective &&
                    (!plan.effectiveTo || plan.effectiveTo >= effective)
            }.collect { it.pricePlanId } as Set
            String canonical = UseCaseData.canonicalVehicleType().vehicleTypeId
            vehicleTypes = Support.list('partner_admin','/catalog/vehicle-types').findAll { type ->
                type.organizationId == lot.data.organizationId && type.canonicalVehicleTypeId == canonical
            }.collect { it.vehicleTypeId } as Set
        }
        Map template = Support.list('partner_admin','/catalog/price-rules').find {
            it.lifecycleStatus == 'ACTIVE' && it.organizationId == lot.data.organizationId &&
            it.pricePlanId && it.vehicleTypeId && it.ticketTypeId && !it.timeFrom && !it.timeTo &&
                (!subscriptionDate || (plans.contains(it.pricePlanId) && vehicleTypes.contains(it.vehicleTypeId)))
        }
        if (!template) throw new PreconditionMissing('Tổ chức QA cần một bảng giá thuê bao đang hoạt động để chọn cặp loại xe và vé.')
        Map level = UseCaseScenarios.expect('partner_admin','POST','/parking-lots/' + lot.id + '/levels',
            [parkingLotId:lot.id,code:Support.unique(),name:'Tầng QA',displayOrder:1,elevation:0,floorHeight:3,
             canvasWidth:1000,canvasHeight:800],201)
        fixtures.track('level',level.parkingLevelId)
        Map zone = UseCaseScenarios.expect('partner_admin','POST','/parking/zones',
            [parkingLotId:lot.id,parkingLevelId:level.parkingLevelId,name:'Khu sức chứa QA',vehicleTypeId:template.vehicleTypeId,
             vehicleTypeIds:[template.vehicleTypeId],capacity:capacity,trackingMode:'CAPACITY'],201)
        fixtures.track('zone',zone.zoneId)
        Map gate = UseCaseScenarios.expect('partner_admin','POST','/parking/gates',[zoneId:zone.zoneId,name:'Cổng QA'],201)
        fixtures.track('gate',gate.gateId)
        Map inbound = UseCaseScenarios.expect('partner_admin','POST','/parking/lanes',[gateId:gate.gateId,name:'Làn vào QA',direction:'IN'],201)
        fixtures.track('lane',inbound.laneId)
        Map outbound = UseCaseScenarios.expect('partner_admin','POST','/parking/lanes',[gateId:gate.gateId,name:'Làn ra QA',direction:'OUT'],201)
        fixtures.track('lane',outbound.laneId)
        String availability = '/catalog/parking-lots/' + lot.id + '/availability/'
        UseCaseScenarios.expect('partner_admin','PUT',availability + 'vehicle-types/' + template.vehicleTypeId,[enabled:true])
        UseCaseScenarios.expect('partner_admin','PUT',availability + 'ticket-types/' + template.ticketTypeId,[enabled:true])
        Map readiness = UseCaseScenarios.expect('partner_admin','GET',lotPath + '/activation-readiness')
        if (!readiness.locationReady) {
            UseCaseScenarios.expect('partner_admin','POST',lotPath + '/location-confirmation',
                [latitude:lot.data.latitude,longitude:lot.data.longitude])
            readiness = UseCaseScenarios.expect('partner_admin','GET',lotPath + '/activation-readiness')
        }
        return [lot:lot,lotPath:lotPath,template:template,readiness:readiness,inbound:inbound,gate:gate,zone:zone,level:level]
    }

    static void publishPrice(Fixtures fixtures, Map data,int lostCardFee=0) {
        Map rule = UseCaseScenarios.expect('partner_admin','POST','/catalog/price-rules',
            [parkingLotId:data.lot.id,pricePlanId:data.template.pricePlanId,vehicleTypeId:data.template.vehicleTypeId,ticketTypeId:data.template.ticketTypeId,
             ruleName:'QA kích hoạt ' + Support.unique(),basePrice:30000,unit:data.template.unit,lostCardFee:lostCardFee,priority:0],201)
        fixtures.track('rule',rule.priceRuleId)
        UseCaseScenarios.expect('partner_admin','PATCH','/catalog/price-rules/' + rule.priceRuleId + '/activate')
    }
}
