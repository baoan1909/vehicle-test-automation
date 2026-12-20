package qa
import java.time.LocalDate
import java.time.ZoneId

/** Read-only lookup of scoped fixture references. Never changes seeded business records. */
class UseCaseData {
    static String operatorRole() {
        String role=(Support.config().operatorRole ?: 'parking_manager').toString()
        Support.check(role in ['employee','parking_manager','partner_admin'],'operatorRole must be an operational role.')
        role
    }
    static Map publicLot() {
        Map row=(Map)Support.list('anonymous','/public/parking-lots').find { it.status=='ACTIVE' }
        if(!row) throw new PreconditionMissing('UC11–UC20 require a published ACTIVE parking lot.')
        row
    }
    static Map vehicleType(String code='MOTORBIKE') {
        Map lot=publicLot()
        Map row=(Map)Support.list('anonymous','/public/pricing/vehicle-types?parkingLotId='+lot.parkingLotId).find { it.code==code }
        if(!row) throw new PreconditionMissing('Published lot has no enabled '+code+' vehicle type.')
        row
    }
    static Map canonicalVehicleType(String code='MOTORBIKE') {
        Map row=(Map)Support.list('anonymous','/public/pricing/vehicle-types').find { it.code==code }
        if(!row) throw new PreconditionMissing('The canonical customer-vehicle catalogue has no '+code+' type.')
        row
    }
    static Map ticketType(String code='MONTHLY') {
        Map lot=publicLot()
        Map row=(Map)Support.list('anonymous','/public/pricing/ticket-types?parkingLotId='+lot.parkingLotId).find { it.code==code }
        if(!row) throw new PreconditionMissing('Published lot has no enabled '+code+' ticket type.')
        row
    }
    static Map scopedCustomer() {
        Map row=(Map)Support.list('partner_admin','/people/customers').find { it.customerId }
        if(!row) throw new PreconditionMissing('No customer visible to the supplied partner_admin.')
        row
    }
    static Map foreignVehicle() {
        Map qaOwner = AcceptanceCustomerData.available()
        if (qaOwner?.vehicleId) {
            return (Map)Support.expect(Support.api(AcceptanceCustomerData.APPROVED, 'GET',
                '/people/customer-vehicles/' + qaOwner.vehicleId), 200, 'Verify the local QA-owned fixture')
        }
        Set own=Support.list('customer','/people/customer-vehicles/me').collect { it.customerVehicleId } as Set
        Map row=(Map)Support.list('system_admin','/people/customer-vehicles').find { !own.contains(it.customerVehicleId) }
        if(!row) throw new PreconditionMissing('No other-owner vehicle is available for an IDOR check.')
        row
    }
    static Map foreignSubscription() {
        Map qaOwner = AcceptanceCustomerData.available()
        if (qaOwner?.subscriptionId) {
            return (Map)Support.expect(Support.api(AcceptanceCustomerData.APPROVED, 'GET',
                '/access-control/subscriptions/' + qaOwner.subscriptionId), 200, 'Verify the local QA-owned fixture')
        }
        Set own=Support.list('customer','/access-control/subscriptions/me').collect { it.subscriptionId } as Set
        Map row=(Map)Support.list('system_admin','/access-control/subscriptions').find { !own.contains(it.subscriptionId) }
        if(!row) throw new PreconditionMissing('No other-owner subscription is available for an IDOR check.')
        row
    }
    static Map lane(String direction='IN', String lotId=null, String trackingMode=null) {
        String selectedLotId=lotId ?: publicLot().parkingLotId
        Set zones=Support.list('partner_admin','/parking/zones').findAll {
            it.parkingLotId==selectedLotId && it.status=='ACTIVE' && (!trackingMode || it.trackingMode==trackingMode)
        }.collect { it.zoneId } as Set
        Set gates=Support.list('partner_admin','/parking/gates').findAll { zones.contains(it.zoneId) && it.status=='ACTIVE' }.collect { it.gateId } as Set
        Map row=(Map)Support.list('parking_manager','/parking/lanes').find { gates.contains(it.gateId) && it.status=='ACTIVE' && it.direction==direction }
        if(!row) throw new PreconditionMissing('No active '+direction+' lane in the scoped published lot'+(trackingMode ? ' for '+trackingMode : '')+'.')
        row
    }
    static String plate() {
        java.security.SecureRandom random=new java.security.SecureRandom()
        '59'+((char)(65+random.nextInt(26))).toString()+(1+random.nextInt(9))+String.format('%05d',random.nextInt(100000))
    }
    static Map suppliers(Map context) {
        [publicLot:{publicLot().parkingLotId},vehicleType:{vehicleType().vehicleTypeId},canonicalVehicleType:{canonicalVehicleType().vehicleTypeId},
            ticketType:{ticketType().ticketTypeId},dailyTicket:{ticketType('DAILY').ticketTypeId},
            scopedCustomer:{scopedCustomer().customerId},foreignVehicle:{foreignVehicle().customerVehicleId},
            foreignSubscription:{foreignSubscription().subscriptionId},laneIn:{lane('IN').laneId},
            laneOut:{lane('OUT').laneId},today:{LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).toString()},
            tomorrow:{LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(1).toString()},
            plate:{context.plate ?: (context.plate=plate())}]
    }
}
