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
// Phiên xác thực đúng vai trò parking_manager
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC02_API_003_PhienDangNhap_parking_manager')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    def path = Support.expand('/iam/accounts/current-access', context).toString()
    def payload = Support.expand(null, context)
    def request = NativeContext.request(findTestObject('API/UC02/TC_UC02_API_003_PhienDangNhap_parking_manager'), 'parking_manager', 'GET', path, payload, null, Support.expand([:], context))
    'Gửi request bằng keyword Web Service của Katalon'
    def response = WS.sendRequest(request)
    NativeContext.trackUnexpectedCreation(fixtures, response, spec, path)
    'Kiểm tra HTTP status theo hợp đồng test case'
    WS.verifyResponseStatusCode(response, 200)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert Support.parse(response.responseBodyContent).timestamp : 'Envelope thành công phải có timestamp.'
    assert NativeContext.header(response, 'Content-Type')?.contains('application/json') : 'API response phải là JSON.'
    def data = NativeContext.data(response)
    assert data instanceof Map : 'Response data phải là object.'
    assert Automation.field(data, 'roleCode') == spec.expected.fields['roleCode'] : 'Sai giá trị data.roleCode'
    assert Automation.field(data, 'accountStatus') == spec.expected.fields['accountStatus'] : 'Sai giá trị data.accountStatus'
    assert Automation.field(data, 'accessState') == spec.expected.fields['accessState'] : 'Sai giá trị data.accessState'
    assert Automation.field(data, 'accountId') != null : 'Thiếu data.accountId'
    assert Automation.field(data, 'permissionCodes') != null : 'Thiếu data.permissionCodes'
    assert Automation.field(data, 'roleId') != null : 'Thiếu data.roleId'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
