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
// Tạo/sửa/lưu trữ loại phí QA DRAFT và chặn mã trùng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC29_API_018_DraftSuaVaLuuTru')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map v = LastUseCaseScenarios.fee(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/billing/admin/platform-fees/' + v.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', path, ['name' : 'QA Automation updated ' + f.runId, 'description' : 'QA draft update', 'feeBasis' : 'AFTER_DISCOUNT', 'stackable' : false], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    def _native4 = _native3.body.data
    _native4
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', '/billing/admin/platform-fees', v.payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/billing/admin/platform-fees')
    def _native9 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WS.verifyResponseStatusCode(_native9, 409)
    CustomKeywords.'qa.StepTrace.passed'(9)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(10)
        WS.verifyElementPropertyValue(_native9, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        assert _native8.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(11)
    }
    CustomKeywords.'qa.StepTrace.start'(12)
    _native8.body.data
    def _native10 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'system_admin', 'DELETE', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native11 = WS.sendRequest(_native10)
    def _native12 = NativeContext.wrap(_native11, path)
    def _native14 = NativeContext.original(_native12)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WS.verifyResponseStatusCode(_native14, 200)
    CustomKeywords.'qa.StepTrace.passed'(14)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(15)
        WS.verifyElementPropertyValue(_native14, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        assert _native12.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(16)
    }
    if (200 == 401) {
        assert NativeContext.header(_native14, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native14, 'success', false)
        assert _native12.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(17)
    def _native13 = _native12.body.data
    _native13
    def _native15 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    def _native16 = WS.sendRequest(_native15)
    def _native17 = NativeContext.wrap(_native16, path + '/activate')
    def _native18 = NativeContext.original(_native17)
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    WS.verifyResponseStatusCode(_native18, 409)
    CustomKeywords.'qa.StepTrace.passed'(19)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native18, 'success', true)
        assert _native17.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native18, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(20)
        WS.verifyElementPropertyValue(_native18, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(20)
        CustomKeywords.'qa.StepTrace.start'(21)
        assert _native17.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(21)
    }
    CustomKeywords.'qa.StepTrace.start'(22)
    _native17.body.data
    CustomKeywords.'qa.StepTrace.passed'(22)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
