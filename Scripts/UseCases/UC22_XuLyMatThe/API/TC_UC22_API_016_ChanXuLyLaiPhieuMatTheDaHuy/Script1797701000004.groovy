import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import qa.LocalAcceptanceDb
import qa.UseCaseData
import qa.AcceptanceFixtures

def state = NativeContext.begin('TC_UC22_API_016_ChanXuLyLaiPhieuMatTheDaHuy')
Throwable failure = null
String id = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map fixture = qa.AcceptanceFixtures.ensureIssuedPhysicalCard()
    String root = '/access-control/lost-card-reports'
    Map input = [subscriptionId:fixture.subscriptionId,timeOfLost:java.time.Instant.now().minusSeconds(60).toString(),
        reporterName:'QA Report Replay',reporterPhone:'0900000001',identifyCard:'012345678901',note:'QA replay test']
    def report = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'parking_manager', 'POST', root, input))
    WS.verifyResponseStatusCode(report, 201)
    Map created = NativeContext.data(report).lostCardReport
    id = created.lostCardReportId
    assert id && created.status == 'OPEN'
    String path = root + '/' + id
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def cancelled = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'), 'parking_manager', 'PATCH', path + '/cancel',
        [cancelReason:'QA found isolated card']))
    WS.verifyResponseStatusCode(cancelled, 200)
    def detail = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'parking_manager', 'GET', path))
    WS.verifyResponseStatusCode(detail, 200)
    Map before = NativeContext.data(detail)
    assert before.lostCardReport.status == 'CANCELLED'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def replay = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'), 'parking_manager', 'PATCH', path + '/cancel',
        [cancelReason:'QA second decision']))
    WS.verifyResponseStatusCode(replay, 409)
    def resolve = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'), 'parking_manager', 'PATCH', path + '/resolve', [:]))
    WS.verifyResponseStatusCode(resolve, 409)
    def after = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'parking_manager', 'GET', path))
    WS.verifyResponseStatusCode(after, 200)
    assert NativeContext.data(after) == before
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (id != null) {
            String path = '/access-control/lost-card-reports/' + id
            Map report = UseCaseScenarios.expect('parking_manager', 'GET', path)
            if (report.lostCardReport.status == 'OPEN') UseCaseScenarios.expect('parking_manager', 'PATCH', path + '/cancel', [cancelReason:'QA cleanup'])
        }
    } finally {
        NativeContext.finish(state, failure)
    }
}
