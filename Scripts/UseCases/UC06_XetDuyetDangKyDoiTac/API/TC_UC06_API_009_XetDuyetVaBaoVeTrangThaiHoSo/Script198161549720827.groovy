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
// Chặn duyệt email chưa xác thực, từ chối đúng lý do và không xét duyệt lại
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC06_API_009_XetDuyetVaBaoVeTrangThaiHoSo')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map created = f.registerPartner()
    String path = '/iam/partner-registrations/' + created.data.approvalRequestId
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path + '/approve', ['note' : 'QA unverified partner'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path + '/approve')
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    _native3.body.data
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path + '/reject', ['note' : '   '], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, path + '/reject')
    def _native8 = NativeContext.original(_native7)
    WS.verifyResponseStatusCode(_native8, 400)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        WS.verifyElementPropertyValue(_native8, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    _native7.body.data
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path)
    def _native12 = NativeContext.original(_native11)
    WS.verifyResponseStatusCode(_native12, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native12, 'success', false)
        assert _native11.body.message : 'Error response must have message.'
    }
    Map pending = _native11.body.data?.asType(Map)
    assert pending.status == 'PENDING' : 'Invalid review must not change the pending request.'
    def _native13 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path + '/reject', ['note' : 'QA fixture rejected after validation'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native14 = WS.sendRequest(_native13)
    def _native15 = NativeContext.wrap(_native14, path + '/reject')
    def _native16 = NativeContext.original(_native15)
    WS.verifyResponseStatusCode(_native16, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native16, 'success', true)
        assert _native15.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native16, 'success', false)
        assert _native15.body.message : 'Error response must have message.'
    }
    Map rejected = _native15.body.data?.asType(Map)
    assert rejected.status == 'REJECTED' : 'Valid rejection must persist REJECTED state.'
    def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path + '/reject', ['note' : 'QA repeat rejection'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native18 = WS.sendRequest(_native17)
    def _native19 = NativeContext.wrap(_native18, path + '/reject')
    def _native20 = NativeContext.original(_native19)
    WS.verifyResponseStatusCode(_native20, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native20, 'success', true)
        assert _native19.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native19.body.message : 'Error response must have message.'
    }
    _native19.body.data
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', path + '/approve', ['note' : 'QA repeat approval'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, path + '/approve')
    def _native24 = NativeContext.original(_native23)
    WS.verifyResponseStatusCode(_native24, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native24, 'success', true)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native24, 'success', false)
        assert _native23.body.message : 'Error response must have message.'
    }
    _native23.body.data
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
