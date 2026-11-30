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
// Khách hàng đọc vé của mình
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC14_API_001_VeCuaToi')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    def path = Support.expand('/access-control/subscriptions/me', context).toString()
    def payload = Support.expand(null, context)
    def request = NativeContext.request(findTestObject('API/UC14/TC_UC14_API_001_VeCuaToi'), 'customer', 'GET', path, payload, null, Support.expand([:], context))
    'Gửi request bằng keyword Web Service của Katalon'
    def response = WS.sendRequest(request)
    NativeContext.trackUnexpectedCreation(fixtures, response, spec, path)
    'Kiểm tra HTTP status theo hợp đồng test case'
    WS.verifyResponseStatusCode(response, 200)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert Support.parse(response.responseBodyContent).timestamp : 'Envelope thành công phải có timestamp.'
    assert NativeContext.header(response, 'Content-Type')?.contains('application/json') : 'API response phải là JSON.'
    def data = NativeContext.data(response)
    assert data instanceof List : 'Response data phải là danh sách.'
    assert data instanceof List && data.every { row -> Automation.field(row, 'approvedBy') == null } : 'Danh sách không được lộ approvedBy'
    assert data instanceof List && data.every { row -> Automation.field(row, 'rejectedBy') == null } : 'Danh sách không được lộ rejectedBy'
    assert data instanceof List && data.every { row -> Automation.field(row, 'createdBy') == null } : 'Danh sách không được lộ createdBy'
    assert data instanceof List && data.every { row -> Automation.field(row, 'updatedBy') == null } : 'Danh sách không được lộ updatedBy'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
