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

def nativeState = NativeContext.begin('TC_UC07_API_014_ChanKichHoatBaiChuaDuDieuKien')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'Acceptance mutations use loopback only.')
    CustomKeywords.'qa.StepTrace.start'(1)
    Map lot = fixtures.newLot(true)
    String path = '/parking/parking-lots/' + lot.id
    assert lot.data.status == 'SETUP'
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def readinessRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', path + '/activation-readiness', null, null, [:])
    def readiness = WS.sendRequest(readinessRequest)
    WS.verifyResponseStatusCode(readiness, 200)
    WS.verifyElementPropertyValue(readiness, 'data.ready', false)
    WS.verifyElementPropertyValue(readiness, 'data.catalogAndPricingReady', false)
    WS.verifyElementPropertyValue(readiness, 'data.activeZoneReady', false)
    Map requirements = NativeContext.data(readiness)
    assert requirements.missingItems
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def activateRequest = NativeContext.request(findTestObject('API/Shared/PATCH'), 'partner_admin', 'PATCH', path + '/activate', null, null, [:])
    def refused = WS.sendRequest(activateRequest)
    WS.verifyResponseStatusCode(refused, 409)
    WS.verifyElementPropertyValue(refused, 'success', false)
    String detail = Support.parse(refused.responseBodyContent).message
    assert detail.contains(requirements.missingItems.first().toString())
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    def detailRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', path, null, null, [:])
    def after = WS.sendRequest(detailRequest)
    WS.verifyResponseStatusCode(after, 200)
    WS.verifyElementPropertyValue(after, 'data.status', 'SETUP')
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
