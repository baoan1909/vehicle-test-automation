import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import java.time.LocalDate
import java.util.UUID

def nativeState = NativeContext.begin('TC_UC14_API_015_DangKyQrGuiLapMotLan')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    if (!(URI.create(Support.api()).host in ['localhost', '127.0.0.1'])) {
        throw new PreconditionMissing('Run the synthetic subscription fixture on a local API.')
    }
    CustomKeywords.'qa.StepTrace.start'(1)
    Map car = UseCaseScenarios.vehicle(fixtures)
    String path = '/access-control/subscriptions/me'
    Map draft = [
        customerVehicleId: car.id,
        ticketTypeId: UseCaseData.ticketType('MONTHLY').ticketTypeId,
        parkingLotId: UseCaseData.publicLot().parkingLotId,
        periodQuantity: 1,
        requestedEffectiveFrom: LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(1).toString(),
        physicalCardRequested: false
    ]
    Map headers = ['Idempotency-Key': UUID.randomUUID().toString()]
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def request = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', path, draft, null, headers)
    def response = WS.sendRequest(request)
    Map original = (Map) NativeContext.data(response)
    if (original?.subscriptionId) {
        fixtures.track('subscription', original.subscriptionId, 'customer')
    }
    WS.verifyResponseStatusCode(response, 201)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert original?.subscriptionId : 'A pending QR request must have a subscription ID.'
    assert original.status == 'PENDING'
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    (1..5).each {
        def replay = WS.sendRequest(request)
        Map repeated = (Map) NativeContext.data(replay)
        if (repeated?.subscriptionId && repeated.subscriptionId != original.subscriptionId) {
            fixtures.track('subscription', repeated.subscriptionId, 'customer')
        }
        WS.verifyResponseStatusCode(replay, 201)
        assert repeated?.subscriptionId == original.subscriptionId : 'A replay must return the existing subscription.'
    }
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    Map saved = UseCaseScenarios.ownSubscription(original.subscriptionId.toString())
    List own = Support.list('customer', path)
    assert saved.customerVehicleId == car.id
    assert saved.status == 'PENDING'
    assert saved.physicalCardRequested == false && saved.cardId == null
    assert own.findAll { it.customerVehicleId == car.id }.collect { it.subscriptionId } == [original.subscriptionId]
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
