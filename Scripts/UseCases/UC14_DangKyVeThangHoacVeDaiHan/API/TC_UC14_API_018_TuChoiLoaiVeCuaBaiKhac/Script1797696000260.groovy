import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import java.time.LocalDate
import java.time.ZoneId
import qa.AcceptanceFixtures
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def state = NativeContext.begin('TC_UC14_API_018_TuChoiLoaiVeCuaBaiKhac')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map pair = AcceptanceFixtures.ticketAvailabilityPair(state.fixtures)
    Map vehicle = UseCaseScenarios.vehicle(state.fixtures)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/access-control/subscriptions/me'
    Map body = [customerVehicleId:vehicle.id, ticketTypeId:pair.ticket.ticketTypeId,
        parkingLotId:pair.target, periodQuantity:1, physicalCardRequested:false,
        requestedEffectiveFrom:LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(1).toString()]
    def rejected = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', path, body))
    if (rejected.statusCode == 201) state.fixtures.track('subscription', NativeContext.data(rejected).subscriptionId, 'customer')
    assert rejected.statusCode in [400,409]
    Map error = Support.parse(rejected.responseBodyContent)
    assert error.message in ['Ticket type is not offered at this parking lot',
        'Ticket type does not belong to the selected parking lot Partner']
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def read = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path + '?limit=100'))
    WS.verifyResponseStatusCode(read, 200)
    List ownedTickets = NativeContext.data(read)
    assert !ownedTickets.any { it.customerVehicleId == vehicle.id }
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state, failure)
}
