import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC14_API_017_TuChoiDangKyXeKhacChu')
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map owner = AcceptanceCustomerData.require()
    String vehiclePath = '/people/customer-vehicles/' + owner.vehicleId
    def ownRead = NativeContext.request(findTestObject('API/Shared/GET'), AcceptanceCustomerData.APPROVED, 'GET', vehiclePath)
    def owned = WS.sendRequest(ownRead)
    WS.verifyResponseStatusCode(owned, 200)
    WS.verifyElementPropertyValue(owned, 'data.customerVehicleId', owner.vehicleId)
    def tickets = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', '/access-control/subscriptions/me')
    def before = WS.sendRequest(tickets)
    WS.verifyResponseStatusCode(before, 200)
    Set previous = NativeContext.data(before).collect { it.subscriptionId } as Set
    assert !NativeContext.data(before).any { it.customerVehicleId == owner.vehicleId }
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map type = Support.list('anonymous', '/public/pricing/ticket-types?parkingLotId=' + owner.parkingLotId)
        .find { it.code == 'FREE' } as Map
    assert type?.ticketTypeId
    Map payload = [customerVehicleId:owner.vehicleId, ticketTypeId:type.ticketTypeId,
        parkingLotId:owner.parkingLotId, periodQuantity:1,
        requestedEffectiveFrom:java.time.LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).toString(),
        physicalCardRequested:false]
    def create = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', '/access-control/subscriptions/me', payload)
    def refused = WS.sendRequest(create)
    if (refused.statusCode == 201) {
        def createdId = NativeContext.data(refused)?.subscriptionId
        if (createdId) nativeState.fixtures.track('subscription', createdId, 'customer')
    }
    WS.verifyResponseStatusCode(refused, 400)
    assert Support.parse(refused.responseBodyContent).message?.contains('Customer vehicle does not belong to customer')
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def after = WS.sendRequest(tickets)
    WS.verifyResponseStatusCode(after, 200)
    assert (NativeContext.data(after).collect { it.subscriptionId } as Set) == previous
    assert !NativeContext.data(after).any { it.customerVehicleId == owner.vehicleId }
    CustomKeywords.'qa.StepTrace.passed'(3)

} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
