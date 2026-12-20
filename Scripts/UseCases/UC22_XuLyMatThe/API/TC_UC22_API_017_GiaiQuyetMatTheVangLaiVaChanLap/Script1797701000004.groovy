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
import qa.AcceptanceVisitor
import qa.LocalAcceptanceDb

def state = NativeContext.begin('TC_UC22_API_017_GiaiQuyetMatTheVangLaiVaChanLap')
Throwable failure = null
Map visit = null
String reportId = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    visit = AcceptanceVisitor.start(state.fixtures)
    String path = '/access-control/lost-card-reports'
    Map body = [parkingSessionId:visit.id, timeOfLost:java.time.Instant.now().toString(),reporterName:'QA Visitor',reporterPhone:'0900000101',
        identifyCard:'012345678901', note:'QA paid and resolved visitor']
    def created = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),visit.role,'POST',path,body))
    WS.verifyResponseStatusCode(created,201)
    Map result = NativeContext.data(created)
    reportId = result.lostCardReport.lostCardReportId
    assert reportId && result.lostCardReport.status == 'OPEN'
    assert result.parkingSession.parkingSessionId == visit.id && result.invoice.invoiceId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    UseCaseScenarios.QA_INVOICES.add(result.invoice.invoiceId.toString())
    UseCaseScenarios.recordQaCash(result.invoice.invoiceId.toString(),'QA lost card local')
    def resolved = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),visit.role,'PATCH',path + '/' + reportId + '/resolve',[:]))
    WS.verifyResponseStatusCode(resolved,200)
    Map decision = NativeContext.data(resolved)
    assert decision.lostCardReport.status == 'RESOLVED'
    assert decision.lostCardReport.resolvedAt && decision.lostCardReport.resolvedBy
    assert decision.parkingSession.status == 'CLOSED'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def replay = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),visit.role,'PATCH',path + '/' + reportId + '/resolve',[:]))
    WS.verifyResponseStatusCode(replay,409)
    def cancel = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),visit.role,'PATCH',path + '/' + reportId + '/cancel',[cancelReason:'QA repeated decision']))
    WS.verifyResponseStatusCode(cancel,409)
    Map finalState = UseCaseScenarios.expect(visit.role,'GET',path + '/' + reportId)
    assert finalState.lostCardReport.status == 'RESOLVED' && finalState.parkingSession.status == 'CLOSED'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (reportId != null) {
            String path = '/access-control/lost-card-reports/' + reportId
            Map current = UseCaseScenarios.expect(visit.role,'GET',path)
            if (current.lostCardReport.status == 'OPEN' && current.invoice?.status == 'UNPAID') {
                UseCaseScenarios.expect(visit.role,'PATCH',path + '/cancel',[cancelReason:'QA cleanup'])
            }
            if (current.lostCardReport.status == 'OPEN' && current.invoice?.status == 'PAID') {
                UseCaseScenarios.expect(visit.role,'PATCH',path + '/resolve',[:])
            }
        }
        AcceptanceVisitor.close(visit)
    } finally {
        NativeContext.finish(state, failure)
    }
}
