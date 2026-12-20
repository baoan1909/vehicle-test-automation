package qa

class AcceptanceAdmissionLimits {
    static Map createSpaceLane(Fixtures fixtures, Map setup) {
        Map zone = UseCaseScenarios.expect('partner_admin','POST','/parking/zones',
            [parkingLotId:setup.lot.id,parkingLevelId:setup.level.parkingLevelId,name:'Khu sơ đồ QA',
             vehicleTypeId:setup.template.vehicleTypeId,vehicleTypeIds:[setup.template.vehicleTypeId],
             capacity:0,trackingMode:'SPACE'],201)
        fixtures.track('zone',zone.zoneId)
        Map gate = UseCaseScenarios.expect('partner_admin','POST','/parking/gates',
            [zoneId:zone.zoneId,name:'Cổng sơ đồ QA'],201)
        fixtures.track('gate',gate.gateId)
        Map lane = UseCaseScenarios.expect('partner_admin','POST','/parking/lanes',
            [gateId:gate.gateId,name:'Làn vào sơ đồ QA',direction:'IN'],201)
        fixtures.track('lane',lane.laneId)
        String root = '/parking/zones/' + zone.zoneId + '/layout'
        Map draft = UseCaseScenarios.expect('partner_admin','POST',root+'/draft',null,201)
        Map saved = UseCaseScenarios.expect('partner_admin','PUT',root+'/draft',
            [expectedDraftRevision:draft.draftRevision,items:[[spaceCode:'QA-SPACE-01',
            vehicleTypeId:setup.template.vehicleTypeId,x:100,y:100,width:60,height:120,rotation:0]],elements:[]])
        Map published = UseCaseScenarios.expect('partner_admin','POST',root+'/publish',
            [expectedDraftRevision:saved.draftRevision])
        return [laneId:lane.laneId,spaceId:published.items[0].parkingSpaceId]
    }

    static Map request(Fixtures fixtures, Map setup, String laneId) {
        Map type = LastUseCaseData.cardType('VISITOR')
        Map card = UseCaseScenarios.expect('partner_admin','POST','/access-control/cards',
            [cardTypeId:type.cardTypeId, parkingLotId:setup.lot.id],201)
        fixtures.track('qaVisitorCard',card.cardId,'partner_admin')
        return [card:card,request:[cardUid:card.uid,laneId:laneId,
             vehicleTypeId:setup.template.vehicleTypeId,licensePlate:UseCaseData.plate()]]
    }

    static List openSessions(String role, String generatedPlate) {
        return Support.list(role,'/parking/parking-sessions?keyword='+Support.encode(generatedPlate))
            .findAll { it.status == 'OPEN' }
    }
}
