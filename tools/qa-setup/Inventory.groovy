import qa.Support
import java.time.LocalDate
import java.time.ZoneId

Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'QA inventory uses the local API.')
Set partnerLots = Support.list('partner_admin','/parking/parking-lots').collect { it.parkingLotId } as Set
List managerLots = Support.list('parking_manager','/parking/parking-lots')
Set publicLots = Support.list('anonymous','/public/parking-lots').collect { it.parkingLotId } as Set
List zones = Support.list('partner_admin','/parking/zones')
LocalDate date = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))

managerLots.findAll { partnerLots.contains(it.parkingLotId) && it.status != 'CLOSED' }
    .sort { a, b -> a.name <=> b.name }.each { lot ->
    String lotId = lot.parkingLotId
    boolean published = publicLots.contains(lotId)
    String query = '?parkingLotId=' + lotId
    List activeZones = zones.findAll { it.parkingLotId == lotId && it.status == 'ACTIVE' }
    List ticketTypes = published ? Support.list('anonymous','/public/pricing/ticket-types' + query) : []
    List plans = published ? Support.list('anonymous','/public/pricing/price-plans' + query +
            '&appliesTo=CUSTOMER&effectiveDate=' + date) : []
    Map result = [name:lot.name, id:lotId, status:lot.status, publicLot:published,
        zones:activeZones.countBy {it.trackingMode}, ticketCodes:ticketTypes.collect { it.code },
        effectivePricePlans:plans.size()]
    println('QA-INVENTORY ' + Support.JSON.toJson(result).readLines().join(' '))
}

List vehicles = Support.list('customer','/people/customer-vehicles/me')
List subscriptions = Support.list('customer','/access-control/subscriptions/me')
Set qaVehicles = vehicles.findAll { it.status == 'ACTIVE' &&
    it.brand?.toString()?.startsWith('QA Automation ') }.collect { it.customerVehicleId } as Set
int qaActivePhysicalCards = subscriptions.count {
    it.status == 'ACTIVE' && it.cardId && qaVehicles.contains(it.customerVehicleId)
}
println('QA-INVENTORY ' + Support.JSON.toJson([customerActiveVehicles:vehicles.count {it.status == 'ACTIVE'},
    customerTickets:subscriptions.countBy {it.status}, issuedCards:subscriptions.count {it.cardId},
    qaActivePhysicalCards:qaActivePhysicalCards]).readLines().join(' '))
