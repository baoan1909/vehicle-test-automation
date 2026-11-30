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
// Cập nhật nhân viên QA và giữ nguyên dữ liệu sau cập nhật không hợp lệ
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC09_API_010_CapNhatHoSoNhanVienRieng')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    String id = Support.config().readyEmployeeId
    if (!(id)) {
        throw new PreconditionMissing('Configure readyEmployeeId for a QA employee with completed onboarding; a newly provisioned account has no employee record yet.')
    }
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/people/employees/' + id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/people/employees/' + id)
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
    Map employee = _native3.body.data?.asType(Map)
    assert employee.employeeCode?.toString()?.toUpperCase(Locale.ROOT)?.startsWith('QA') : 'readyEmployeeId must reference an isolated employee with a QA-prefixed code.'
    String path = '/people/employees/' + employee.employeeId
    Map original = ['employeeCode' : employee.employeeCode, 'jobTitle' : employee.jobTitle, 'hiredAt' : employee.hiredAt, 'status' : employee.status]
    try {
        Map body = original + ['jobTitle' : 'QA Isolated Employee']
        def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', path, body, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native6 = WS.sendRequest(_native5)
        def _native7 = NativeContext.wrap(_native6, path)
        def _native8 = NativeContext.original(_native7)
        WS.verifyResponseStatusCode(_native8, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native8, 'success', true)
            assert _native7.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native8, 'success', false)
            assert _native7.body.message : 'Error response must have message.'
        }
        Map updated = _native7.body.data?.asType(Map)
        def _native9 = !(!(updated.employeeCode == body.employeeCode))
        if (_native9) {
            _native9 = !(!(updated.jobTitle == body.jobTitle))
        }
        assert _native9 : 'Employee update must persist its business fields.'
        Map invalid = new LinkedHashMap(body)
        invalid.employeeCode = 'INVALID<CODE>'
        def _native10 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', path, invalid, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native11 = WS.sendRequest(_native10)
        def _native12 = NativeContext.wrap(_native11, path)
        def _native13 = NativeContext.original(_native12)
        WS.verifyResponseStatusCode(_native13, 400)
        if (400 >= 200 && 400 < 300 && 400 != 204) {
            WS.verifyElementPropertyValue(_native13, 'success', true)
            assert _native12.body.timestamp : 'Successful response must have timestamp.'
        }
        if (400 == 401) {
            assert NativeContext.header(_native13, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (400 >= 400) {
            WS.verifyElementPropertyValue(_native13, 'success', false)
            assert _native12.body.message : 'Error response must have message.'
        }
        _native12.body.data
        def _native14 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native15 = WS.sendRequest(_native14)
        def _native16 = NativeContext.wrap(_native15, path)
        def _native17 = NativeContext.original(_native16)
        WS.verifyResponseStatusCode(_native17, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native17, 'success', true)
            assert _native16.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native17, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native17, 'success', false)
            assert _native16.body.message : 'Error response must have message.'
        }
        Map unchanged = _native16.body.data?.asType(Map)
        assert unchanged.employeeCode == body.employeeCode : 'Rejected employee update must preserve prior data.'
    }
    finally {
        def _native18 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', path, original, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native19 = WS.sendRequest(_native18)
        def _native20 = NativeContext.wrap(_native19, path)
        def _native21 = NativeContext.original(_native20)
        WS.verifyResponseStatusCode(_native21, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native21, 'success', true)
            assert _native20.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native21, 'success', false)
            assert _native20.body.message : 'Error response must have message.'
        }
        _native20.body.data
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
