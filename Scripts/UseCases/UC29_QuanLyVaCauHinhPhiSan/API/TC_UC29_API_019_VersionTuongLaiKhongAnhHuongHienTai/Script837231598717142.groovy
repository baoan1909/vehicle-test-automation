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
// Phí QA hiệu lực năm 2099 không tác động giao dịch hôm nay
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC29_API_019_VersionTuongLaiKhongAnhHuongHienTai')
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
    Map ver = LastUseCaseScenarios.version(f, v.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    String path = '/billing/admin/platform-fees/' + v.id + '/versions/' + ver.platformFeeRuleVersionId
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path + '/activate')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(5)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(6)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(6)
        CustomKeywords.'qa.StepTrace.start'(7)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(7)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native4 = _native3.body.data
    _native4
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', '/billing/admin/platform-fees/' + v.id + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/billing/admin/platform-fees/' + v.id + '/activate')
    def _native10 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WS.verifyResponseStatusCode(_native10, 200)
    CustomKeywords.'qa.StepTrace.passed'(10)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(11)
        WS.verifyElementPropertyValue(_native10, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(11)
        CustomKeywords.'qa.StepTrace.start'(12)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(12)
    }
    if (200 == 401) {
        assert NativeContext.header(_native10, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native10, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native9 = _native8.body.data
    _native9
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', '/billing/admin/platform-fees/preview', ['transactionType' : 'MANUAL', 'effectiveAt' : Instant.now().toString(), 'grossAmount' : 10000, 'customerPaidAmount' : 10000], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, '/billing/admin/platform-fees/preview')
    def _native15 = NativeContext.original(_native13)
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WS.verifyResponseStatusCode(_native15, 200)
    CustomKeywords.'qa.StepTrace.passed'(15)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(16)
        WS.verifyElementPropertyValue(_native15, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(16)
        CustomKeywords.'qa.StepTrace.start'(17)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(17)
    }
    if (200 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(18)
    def _native14 = _native13.body.data
    Map preview = _native14?.asType(Map)
    def _native16 = preview.feeLines
    def _native17 = null
    if (_native16) {
        _native17 = _native16
    } else {
        _native17 = []
    }
    assert !(_native17?.asType(List).any({ def it ->
    it.feeCode == v.payload.feeCode
    })) : 'A future fee must not affect transactions today.'
    CustomKeywords.'qa.StepTrace.passed'(18)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
