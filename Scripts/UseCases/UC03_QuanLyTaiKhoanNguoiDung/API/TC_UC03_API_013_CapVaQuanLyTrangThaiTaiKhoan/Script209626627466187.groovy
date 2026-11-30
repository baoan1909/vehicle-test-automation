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
    Map created = f.provisionEmployee()
    String path = '/iam/accounts/provisioned/' + created.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    Map read = _native3.body.data?.asType(Map)
    assert read.account.username == created.payload.username : 'Created account must be readable in its organization.'
    assert read.role.roleCode == 'EMPLOYEE' : 'Provisioning must persist the requested role.'
    Map duplicate = new LinkedHashMap(created.payload)
    duplicate.email = Support.unique().toLowerCase(Locale.ROOT) + '@example.invalid'
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/iam/accounts/provisioned', duplicate, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/iam/accounts/provisioned')
    def _native8 = NativeContext.original(_native7)
    WS.verifyResponseStatusCode(_native8, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native8, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    _native7.body.data
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/role', ['roleCode' : 'CUSTOMER'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path + '/role')
    def _native12 = NativeContext.original(_native11)
    WS.verifyResponseStatusCode(_native12, 403)
    if (403 >= 200 && 403 < 300 && 403 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (403 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (403 >= 400) {
        WS.verifyElementPropertyValue(_native12, 'success', false)
        assert _native11.body.message : 'Error response must have message.'
    }
    _native11.body.data
    def _native13 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/role', ['roleCode' : 'CUSTOMER'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native14 = WS.sendRequest(_native13)
    def _native15 = NativeContext.wrap(_native14, path + '/role')
    def _native16 = NativeContext.original(_native15)
    WS.verifyResponseStatusCode(_native16, 403)
    if (403 >= 200 && 403 < 300 && 403 != 204) {
        WS.verifyElementPropertyValue(_native16, 'success', true)
        assert _native15.body.timestamp : 'Successful response must have timestamp.'
    }
    if (403 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (403 >= 400) {
        WS.verifyElementPropertyValue(_native16, 'success', false)
        assert _native15.body.message : 'Error response must have message.'
    }
    _native15.body.data
    def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'LOCKED', 'reason' : 'QA lifecycle check'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native18 = WS.sendRequest(_native17)
    def _native19 = NativeContext.wrap(_native18, path + '/status')
    def _native20 = NativeContext.original(_native19)
    WS.verifyResponseStatusCode(_native20, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native20, 'success', true)
        assert _native19.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native19.body.message : 'Error response must have message.'
    }
    Map locked = _native19.body.data?.asType(Map)
    assert locked.account.accountStatus == 'LOCKED' : 'Account must become LOCKED.'
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'DISABLED', 'reason' : 'QA lifecycle check'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, path + '/status')
    def _native24 = NativeContext.original(_native23)
    WS.verifyResponseStatusCode(_native24, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native24, 'success', true)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native24, 'success', false)
        assert _native23.body.message : 'Error response must have message.'
    }
    Map disabled = _native23.body.data?.asType(Map)
    assert disabled.account.accountStatus == 'DISABLED' : 'Account must become DISABLED.'
    def _native25 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/status', ['status' : 'LOCKED', 'reason' : 'QA invalid transition'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native26 = WS.sendRequest(_native25)
    def _native27 = NativeContext.wrap(_native26, path + '/status')
    def _native28 = NativeContext.original(_native27)
    WS.verifyResponseStatusCode(_native28, 400)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native28, 'success', true)
        assert _native27.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native28, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        WS.verifyElementPropertyValue(_native28, 'success', false)
        assert _native27.body.message : 'Error response must have message.'
    }
    _native27.body.data
    def _native29 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native30 = WS.sendRequest(_native29)
    def _native31 = NativeContext.wrap(_native30, path)
    def _native32 = NativeContext.original(_native31)
    WS.verifyResponseStatusCode(_native32, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native32, 'success', true)
        assert _native31.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native32, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native32, 'success', false)
        assert _native31.body.message : 'Error response must have message.'
    }
    Map after = _native31.body.data?.asType(Map)
    assert after.account.accountStatus == 'DISABLED' : 'Rejected status change must preserve persisted state.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
