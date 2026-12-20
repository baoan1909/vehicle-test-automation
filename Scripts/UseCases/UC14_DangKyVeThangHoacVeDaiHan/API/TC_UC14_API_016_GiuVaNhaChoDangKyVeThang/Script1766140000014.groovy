import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

def nativeState = NativeContext.begin('TC_UC14_API_016_GiuVaNhaChoDangKyVeThang')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'Acceptance mutations use loopback only.')
    CustomKeywords.'qa.StepTrace.start'(1)
    Map car = UseCaseScenarios.vehicle(fixtures)
    Map payload = qa.AcceptanceFixtures.findRegistrationSpace(car.id.toString())
    String base = '/access-control/subscriptions/me/space-selection'
    payload.registrationRequestId = UUID.randomUUID().toString()
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def holdRequest = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', base + '/hold', payload, null, [:])
    def response = WS.sendRequest(holdRequest)
    WS.verifyResponseStatusCode(response, 200)
    Map held = NativeContext.data(response)
    assert held.holdId
    fixtures.track('registrationSpaceHold', held.holdId, 'customer')
    assert held.selectedParkingSpaceId
    assert Instant.parse(held.holdExpiresAt.toString()).isAfter(Instant.now())
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def again = WS.sendRequest(holdRequest)
    WS.verifyResponseStatusCode(again, 200)
    WS.verifyElementPropertyValue(again, 'data.holdId', held.holdId)
    WS.verifyElementPropertyValue(again, 'data.selectedParkingSpaceId', held.selectedParkingSpaceId)
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    def releaseRequest = NativeContext.request(findTestObject('API/Shared/DELETE'), 'customer', 'DELETE', base + '/holds/' + held.holdId, null, null, [:])
    def released = WS.sendRequest(releaseRequest)
    WS.verifyResponseStatusCode(released, 204)
    fixtures.resources.removeAll { item -> item.type == 'registrationSpaceHold' && item.id == held.holdId }
    def previewRequest = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', base + '/preview', payload, null, [:])
    def preview = WS.sendRequest(previewRequest)
    WS.verifyResponseStatusCode(preview, 200)
    assert qa.AcceptanceFixtures.selectable(NativeContext.data(preview), held.selectedParkingSpaceId.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
