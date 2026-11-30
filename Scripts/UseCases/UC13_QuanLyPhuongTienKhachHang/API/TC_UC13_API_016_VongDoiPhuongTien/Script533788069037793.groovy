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
// Thêm, sửa, ngưng, kích hoạt, mặc định và xóa mềm xe QA
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC13_API_016_VongDoiPhuongTien')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map v = UseCaseScenarios.vehicle(f)
    String path = '/people/customer-vehicles/' + v.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'customer', 'PUT', path, v.payload + ['color' : 'QA White'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native5 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native5, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native5, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    def _native4 = _native3.body.data
    Map updated = _native4
    assert updated.color == 'QA White' : 'Vehicle update must persist the requested color.'
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, path)
    def _native10 = NativeContext.original(_native8)
    WS.verifyResponseStatusCode(_native10, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native10, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native10, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native10, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    def _native9 = _native8.body.data
    assert _native9.color == 'QA White' : 'Read after update must match.'
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/inactivate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, path + '/inactivate')
    def _native15 = NativeContext.original(_native13)
    WS.verifyResponseStatusCode(_native15, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native15, 'success', true)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    def _native14 = _native13.body.data
    assert _native14.status == 'INACTIVE' : 'Inactivate must persist.'
    def _native16 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/mark-default', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native17 = WS.sendRequest(_native16)
    def _native18 = NativeContext.wrap(_native17, path + '/mark-default')
    def _native19 = NativeContext.original(_native18)
    WS.verifyResponseStatusCode(_native19, 400)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native19, 'success', true)
        assert _native18.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native19, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        WS.verifyElementPropertyValue(_native19, 'success', false)
        assert _native18.body.message : 'Error response must have message.'
    }
    _native18.body.data
    def _native20 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native21 = WS.sendRequest(_native20)
    def _native22 = NativeContext.wrap(_native21, path + '/activate')
    def _native24 = NativeContext.original(_native22)
    WS.verifyResponseStatusCode(_native24, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native24, 'success', true)
        assert _native22.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native24, 'success', false)
        assert _native22.body.message : 'Error response must have message.'
    }
    def _native23 = _native22.body.data
    _native23
    def _native25 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/mark-default', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native26 = WS.sendRequest(_native25)
    def _native27 = NativeContext.wrap(_native26, path + '/mark-default')
    def _native29 = NativeContext.original(_native27)
    WS.verifyResponseStatusCode(_native29, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native29, 'success', true)
        assert _native27.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native29, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native29, 'success', false)
        assert _native27.body.message : 'Error response must have message.'
    }
    def _native28 = _native27.body.data
    assert _native28.isDefault == true : 'Mark default must persist.'
    def _native30 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/unmark-default', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native31 = WS.sendRequest(_native30)
    def _native32 = NativeContext.wrap(_native31, path + '/unmark-default')
    def _native34 = NativeContext.original(_native32)
    WS.verifyResponseStatusCode(_native34, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native34, 'success', true)
        assert _native32.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native34, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native34, 'success', false)
        assert _native32.body.message : 'Error response must have message.'
    }
    def _native33 = _native32.body.data
    assert _native33.isDefault == false : 'Unmark default must persist.'
    def _native35 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'customer', 'DELETE', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native36 = WS.sendRequest(_native35)
    def _native37 = NativeContext.wrap(_native36, path)
    def _native39 = NativeContext.original(_native37)
    WS.verifyResponseStatusCode(_native39, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native39, 'success', true)
        assert _native37.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native39, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native39, 'success', false)
        assert _native37.body.message : 'Error response must have message.'
    }
    def _native38 = _native37.body.data
    _native38
    def _native40 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native41 = WS.sendRequest(_native40)
    def _native42 = NativeContext.wrap(_native41, path)
    def _native44 = NativeContext.original(_native42)
    WS.verifyResponseStatusCode(_native44, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native44, 'success', true)
        assert _native42.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native44, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native44, 'success', false)
        assert _native42.body.message : 'Error response must have message.'
    }
    def _native43 = _native42.body.data
    assert _native43.status == 'INACTIVE' : 'Delete is a soft inactivation.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
