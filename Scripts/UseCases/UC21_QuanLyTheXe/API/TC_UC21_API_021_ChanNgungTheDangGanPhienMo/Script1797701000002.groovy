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

def state = NativeContext.begin('TC_UC21_API_021_ChanNgungTheDangGanPhienMo')
Throwable failure = null
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    visit = AcceptanceVisitor.start(state.fixtures)
    assert visit.result.parkingSession.cardId == visit.card.cardId && visit.result.parkingSession.status == 'OPEN'
    String path = '/access-control/cards/' + visit.card.cardId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def reply = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/DELETE'),'partner_admin','DELETE',path))
    WS.verifyResponseStatusCode(reply,400)
    Map refusal = Support.parse(reply.responseBodyContent)
    String message = refusal.message
    assert message.contains('phiên gửi xe đang hoạt động') && message.contains('checkout')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def after = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'partner_admin','GET',path))
    WS.verifyResponseStatusCode(after,200)
    WS.verifyElementPropertyValue(after,'data.status','IN_USE')
    assert AcceptanceVisitor.read(visit).status == 'OPEN'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        AcceptanceVisitor.close(visit)
    } finally {
        NativeContext.finish(state, failure)
    }
}
