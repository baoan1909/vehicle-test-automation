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
// Không sửa hoặc ngưng vai trò hệ thống
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC04_API_012_BaoVeVaiTroHeThong')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map role = Support.role('SYSTEM_ADMIN')
    Map unchanged = ['code' : role.code, 'name' : role.name, 'description' : role.description, 'isActive' : role.isActive]
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', '/iam/roles/' + role.roleId, unchanged, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/roles/' + role.roleId)
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 400)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    _native3.body.data
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'system_admin', 'DELETE', '/iam/roles/' + role.roleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/iam/roles/' + role.roleId)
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
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/iam/roles/' + role.roleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, '/iam/roles/' + role.roleId)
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
    Map after = _native11.body.data?.asType(Map)
    def _native13 = !(!(after.isSystem == true))
    if (_native13) {
        _native13 = !(!(after.isActive == true))
    }
    def _native14 = !(!(_native13))
    if (_native14) {
        _native14 = !(!(after.code == 'SYSTEM_ADMIN'))
    }
    assert _native14 : 'System role must remain unchanged.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
