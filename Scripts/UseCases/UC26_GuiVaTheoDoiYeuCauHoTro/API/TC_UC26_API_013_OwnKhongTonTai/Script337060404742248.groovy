import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling
import qa.NativeContext
import qa.Support
import qa.Automation
import qa.LastUseCaseScenarios
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.LastUseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import org.openqa.selenium.Keys
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit
// Yêu cầu own không tồn tại
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC26_API_013_OwnKhongTonTai')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LastUseCaseScenarios.deletionGuard(spec)
    def path = Support.expand('/operations/support-tickets/mine/${uuid}', context).toString()
    def payload = Support.expand(null, context)
    def request = NativeContext.request(findTestObject('API/UC26/TC_UC26_API_013_OwnKhongTonTai'), 'customer', 'GET', path, payload, null, Support.expand([:], context))
    'Gửi request bằng keyword Web Service của Katalon'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def response = WS.sendRequest(request)
    NativeContext.trackUnexpectedCreation(fixtures, response, spec, path)
    'Kiểm tra HTTP status theo hợp đồng test case'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WS.verifyResponseStatusCode(response, 404)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyElementPropertyValue(response, 'success', false)
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    assert Support.parse(response.responseBodyContent).message : 'Response lỗi phải có message.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    assert NativeContext.header(response, 'Content-Type')?.contains('application/json') : 'API response phải là JSON.'
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    def data = NativeContext.data(response)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'Support fixtures require the loopback API.')
    Map qaConfig = Support.config()
    String otherRole = qaConfig.qaDisposableDeletionRole?.toString()
    if (otherRole != 'qa_disposable_customer' || !qaConfig.qaDisposableDeletionAccountId) {
        throw new PreconditionMissing('Prepare the independently owned QA customer before checking ticket ownership.')
    }
    Map other = Support.expect(Support.api(otherRole, 'GET', '/iam/accounts/current-access'), 200, 'Verify second QA customer')
    Map owner = Support.expect(Support.api('customer', 'GET', '/iam/accounts/current-access'), 200, 'Verify QA ticket owner')
    assert other.accountId == qaConfig.qaDisposableDeletionAccountId
    assert other.accountId != owner.accountId : 'The two QA customers must be distinct.'
    assert other.roleCode == 'CUSTOMER'
    CustomKeywords.'qa.StepTrace.passed'(8)

    CustomKeywords.'qa.StepTrace.start'(9)
    Map ticket = LastUseCaseScenarios.ticket(fixtures)
    String ticketPath = '/operations/support-tickets/mine/' + ticket.id
    def ownRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', ticketPath, null, null, [:])
    def visibleToOwner = WS.sendRequest(ownRequest)
    WS.verifyResponseStatusCode(visibleToOwner, 200)
    WS.verifyElementPropertyValue(visibleToOwner, 'data.supportTicketId', ticket.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(9)

    CustomKeywords.'qa.StepTrace.start'(10)
    def otherRequest = NativeContext.request(findTestObject('API/Shared/GET'), otherRole, 'GET', ticketPath, null, null, [:])
    def denied = WS.sendRequest(otherRequest)
    WS.verifyResponseStatusCode(denied, 403)
    WS.verifyElementPropertyValue(denied, 'success', false)
    Map errorData = NativeContext.data(denied)
    assert errorData.status == 403 : 'The response must only carry the access denial.'
    assert errorData.supportTicketId == null
    assert errorData.title == null
    assert errorData.content == null
    assert !denied.responseBodyContent.contains(ticket.payload.content) : 'The response must not expose the QA ticket content.'
    CustomKeywords.'qa.StepTrace.passed'(10)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
