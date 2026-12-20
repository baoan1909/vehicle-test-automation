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
// Cấp tài khoản riêng, kiểm tra trùng, đổi trạng thái và từ chối chuyển trạng thái không hợp lệ
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC03_API_013_CapVaQuanLyTrangThaiTaiKhoan')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map created = f.provisionEmployee()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/iam/accounts/provisioned/' + created.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native4, 200)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native4, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (200 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    Map read = _native3.body.data?.asType(Map)
    assert read.account.username == created.payload.username : 'Created account must be readable in its organization.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    assert read.role.roleCode == 'EMPLOYEE' : 'Provisioning must persist the requested role.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    Map duplicate = new LinkedHashMap(created.payload)
    duplicate.email = Support.unique().toLowerCase(Locale.ROOT) + '@example.invalid'
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/iam/accounts/provisioned', duplicate, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/iam/accounts/provisioned')
    def _native8 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WS.verifyResponseStatusCode(_native8, 409)
    CustomKeywords.'qa.StepTrace.passed'(11)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(12)
        WS.verifyElementPropertyValue(_native8, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(12)
        CustomKeywords.'qa.StepTrace.start'(13)
        assert _native7.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(13)
    }
    CustomKeywords.'qa.StepTrace.start'(14)
    _native7.body.data
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/role', ['roleCode' : 'CUSTOMER'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path + '/role')
    def _native12 = NativeContext.original(_native11)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WS.verifyResponseStatusCode(_native12, 403)
    CustomKeywords.'qa.StepTrace.passed'(16)
    if (403 >= 200 && 403 < 300 && 403 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (403 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (403 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(17)
        WS.verifyElementPropertyValue(_native12, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(17)
        CustomKeywords.'qa.StepTrace.start'(18)
        assert _native11.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(18)
    }
    CustomKeywords.'qa.StepTrace.start'(19)
    _native11.body.data
    def _native13 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/role', ['roleCode' : 'CUSTOMER'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    def _native14 = WS.sendRequest(_native13)
    def _native15 = NativeContext.wrap(_native14, path + '/role')
    def _native16 = NativeContext.original(_native15)
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WS.verifyResponseStatusCode(_native16, 403)
    CustomKeywords.'qa.StepTrace.passed'(21)
    if (403 >= 200 && 403 < 300 && 403 != 204) {
        WS.verifyElementPropertyValue(_native16, 'success', true)
        assert _native15.body.timestamp : 'Successful response must have timestamp.'
    }
    if (403 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (403 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(22)
        WS.verifyElementPropertyValue(_native16, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(22)
        CustomKeywords.'qa.StepTrace.start'(23)
        assert _native15.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(23)
    }
    CustomKeywords.'qa.StepTrace.start'(24)
    _native15.body.data
    def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'LOCKED', 'reason' : 'QA lifecycle check'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    def _native18 = WS.sendRequest(_native17)
    def _native19 = NativeContext.wrap(_native18, path + '/status')
    def _native20 = NativeContext.original(_native19)
    CustomKeywords.'qa.StepTrace.passed'(25)
    CustomKeywords.'qa.StepTrace.start'(26)
    WS.verifyResponseStatusCode(_native20, 200)
    CustomKeywords.'qa.StepTrace.passed'(26)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(27)
        WS.verifyElementPropertyValue(_native20, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(27)
        CustomKeywords.'qa.StepTrace.start'(28)
        assert _native19.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(28)
    }
    if (200 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native19.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(29)
    Map locked = _native19.body.data?.asType(Map)
    assert locked.account.accountStatus == 'LOCKED' : 'Account must become LOCKED.'
    CustomKeywords.'qa.StepTrace.passed'(29)
    CustomKeywords.'qa.StepTrace.start'(30)
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'DISABLED', 'reason' : 'QA lifecycle check'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(30)
    CustomKeywords.'qa.StepTrace.start'(31)
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, path + '/status')
    def _native24 = NativeContext.original(_native23)
    CustomKeywords.'qa.StepTrace.passed'(31)
    CustomKeywords.'qa.StepTrace.start'(32)
    WS.verifyResponseStatusCode(_native24, 200)
    CustomKeywords.'qa.StepTrace.passed'(32)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(33)
        WS.verifyElementPropertyValue(_native24, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(33)
        CustomKeywords.'qa.StepTrace.start'(34)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(34)
    }
    if (200 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native24, 'success', false)
        assert _native23.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(35)
    Map disabled = _native23.body.data?.asType(Map)
    assert disabled.account.accountStatus == 'DISABLED' : 'Account must become DISABLED.'
    CustomKeywords.'qa.StepTrace.passed'(35)
    CustomKeywords.'qa.StepTrace.start'(36)
    def _native25 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'LOCKED', 'reason' : 'QA invalid transition'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(36)
    CustomKeywords.'qa.StepTrace.start'(37)
    def _native26 = WS.sendRequest(_native25)
    def _native27 = NativeContext.wrap(_native26, path + '/status')
    def _native28 = NativeContext.original(_native27)
    CustomKeywords.'qa.StepTrace.passed'(37)
    CustomKeywords.'qa.StepTrace.start'(38)
    WS.verifyResponseStatusCode(_native28, 400)
    CustomKeywords.'qa.StepTrace.passed'(38)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native28, 'success', true)
        assert _native27.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native28, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(39)
        WS.verifyElementPropertyValue(_native28, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(39)
        CustomKeywords.'qa.StepTrace.start'(40)
        assert _native27.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(40)
    }
    CustomKeywords.'qa.StepTrace.start'(41)
    _native27.body.data
    def _native29 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(41)
    CustomKeywords.'qa.StepTrace.start'(42)
    def _native30 = WS.sendRequest(_native29)
    def _native31 = NativeContext.wrap(_native30, path)
    def _native32 = NativeContext.original(_native31)
    CustomKeywords.'qa.StepTrace.passed'(42)
    CustomKeywords.'qa.StepTrace.start'(43)
    WS.verifyResponseStatusCode(_native32, 200)
    CustomKeywords.'qa.StepTrace.passed'(43)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(44)
        WS.verifyElementPropertyValue(_native32, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(44)
        CustomKeywords.'qa.StepTrace.start'(45)
        assert _native31.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(45)
    }
    if (200 == 401) {
        assert NativeContext.header(_native32, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native32, 'success', false)
        assert _native31.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(46)
    Map after = _native31.body.data?.asType(Map)
    assert after.account.accountStatus == 'DISABLED' : 'Rejected status change must preserve persisted state.'
    CustomKeywords.'qa.StepTrace.passed'(46)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
