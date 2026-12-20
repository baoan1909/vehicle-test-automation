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
// Version phí giới hạn tỷ lệ và khoảng thời gian
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC29_API_020_BienTyLeVaKyHieuLuc')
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
    String path = '/billing/admin/platform-fees/' + v.id + '/versions'
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path, ['feeRate' : -0.01], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native4, 400)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native4, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    _native3.body.data
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path, ['feeRate' : 1.01], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, path)
    def _native8 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WS.verifyResponseStatusCode(_native8, 400)
    CustomKeywords.'qa.StepTrace.passed'(9)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(10)
        WS.verifyElementPropertyValue(_native8, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        assert _native7.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(11)
    }
    CustomKeywords.'qa.StepTrace.start'(12)
    _native7.body.data
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path, ['feeRate' : 0.01, 'effectiveFrom' : '2099-12-31T00:00:00Z', 'effectiveTo' : '2099-01-01T00:00:00Z'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path)
    def _native12 = NativeContext.original(_native11)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WS.verifyResponseStatusCode(_native12, 400)
    CustomKeywords.'qa.StepTrace.passed'(14)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(15)
        WS.verifyElementPropertyValue(_native12, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        assert _native11.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(16)
    }
    CustomKeywords.'qa.StepTrace.start'(17)
    _native11.body.data
    CustomKeywords.'qa.StepTrace.passed'(17)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
