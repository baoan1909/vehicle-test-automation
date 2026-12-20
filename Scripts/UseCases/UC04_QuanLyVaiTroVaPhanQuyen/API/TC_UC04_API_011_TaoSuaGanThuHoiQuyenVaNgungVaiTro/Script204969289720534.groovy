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
// Tạo/sửa vai trò riêng, gán đúng tập quyền, thu hồi và ngưng vai trò
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC04_API_011_TaoSuaGanThuHoiQuyenVaNgungVaiTro')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map body = ['code' : Support.unique(), 'name' : 'QA Automation Role', 'description' : 'No real accounts use this role']
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', '/iam/roles', body, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/roles')
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WS.verifyResponseStatusCode(_native4, 201)
    CustomKeywords.'qa.StepTrace.passed'(3)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(4)
        WS.verifyElementPropertyValue(_native4, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(4)
        CustomKeywords.'qa.StepTrace.start'(5)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(5)
    }
    if (201 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(6)
    Map role = _native3.body.data?.asType(Map)
    f.track('role', role.roleId, 'system_admin')
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    String path = '/iam/roles/' + role.roleId
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, path)
    def _native8 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WS.verifyResponseStatusCode(_native8, 200)
    CustomKeywords.'qa.StepTrace.passed'(9)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(10)
        WS.verifyElementPropertyValue(_native8, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(11)
    }
    if (200 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native8, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(12)
    Map read = _native7.body.data?.asType(Map)
    def _native9 = !(!(read.code == body.code))
    if (_native9) {
        _native9 = !(!(read.isSystem == false))
    }
    assert _native9 : 'New role must persist and must not become a system role.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native10 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'system_admin', 'POST', '/iam/roles', body, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native11 = WS.sendRequest(_native10)
    def _native12 = NativeContext.wrap(_native11, '/iam/roles')
    def _native13 = NativeContext.original(_native12)
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WS.verifyResponseStatusCode(_native13, 409)
    CustomKeywords.'qa.StepTrace.passed'(15)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native13, 'success', true)
        assert _native12.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native13, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(16)
        WS.verifyElementPropertyValue(_native13, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(16)
        CustomKeywords.'qa.StepTrace.start'(17)
        assert _native12.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(17)
    }
    CustomKeywords.'qa.StepTrace.start'(18)
    _native12.body.data
    Map update = body + ['name' : 'QA Automation Role Updated', 'isActive' : true]
    def _native14 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', path, update, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    def _native15 = WS.sendRequest(_native14)
    def _native16 = NativeContext.wrap(_native15, path)
    def _native17 = NativeContext.original(_native16)
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    WS.verifyResponseStatusCode(_native17, 200)
    CustomKeywords.'qa.StepTrace.passed'(20)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(21)
        WS.verifyElementPropertyValue(_native17, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(21)
        CustomKeywords.'qa.StepTrace.start'(22)
        assert _native16.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(22)
    }
    if (200 == 401) {
        assert NativeContext.header(_native17, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native17, 'success', false)
        assert _native16.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(23)
    Map updated = _native16.body.data?.asType(Map)
    assert updated.name == update.name : 'Role update must persist.'
    CustomKeywords.'qa.StepTrace.passed'(23)
    CustomKeywords.'qa.StepTrace.start'(24)
    def _native18 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/permissions', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    def _native19 = WS.sendRequest(_native18)
    def _native20 = NativeContext.wrap(_native19, '/permissions')
    def _native22 = NativeContext.original(_native20)
    CustomKeywords.'qa.StepTrace.passed'(25)
    CustomKeywords.'qa.StepTrace.start'(26)
    WS.verifyResponseStatusCode(_native22, 200)
    CustomKeywords.'qa.StepTrace.passed'(26)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(27)
        WS.verifyElementPropertyValue(_native22, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(27)
        CustomKeywords.'qa.StepTrace.start'(28)
        assert _native20.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(28)
    }
    if (200 == 401) {
        assert NativeContext.header(_native22, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native22, 'success', false)
        assert _native20.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(29)
    def _native21 = _native20.body.data
    assert _native21 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(29)
    CustomKeywords.'qa.StepTrace.start'(30)
    List permissions = _native21
    def _native23 = permissions.find({ def it ->
    it.permissionCode?.toString()?.endsWith('_READ_ALL')
    })
    def _native24 = null
    if (_native23) {
        _native24 = _native23
    } else {
        _native24 = permissions.find()
    }
    def permission = _native24
    if (!(permission)) {
        throw new PreconditionMissing('No permission available for the isolated role.')
    }
    CustomKeywords.'qa.StepTrace.passed'(30)
    CustomKeywords.'qa.StepTrace.start'(31)
    String grants = '/roles/' + role.roleId + '/permissions'
    def _native25 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', grants, ['permissionIds' : [permission.permissionId]], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(31)
    CustomKeywords.'qa.StepTrace.start'(32)
    def _native26 = WS.sendRequest(_native25)
    def _native27 = NativeContext.wrap(_native26, grants)
    def _native28 = NativeContext.original(_native27)
    CustomKeywords.'qa.StepTrace.passed'(32)
    CustomKeywords.'qa.StepTrace.start'(33)
    WS.verifyResponseStatusCode(_native28, 200)
    CustomKeywords.'qa.StepTrace.passed'(33)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(34)
        WS.verifyElementPropertyValue(_native28, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(34)
        CustomKeywords.'qa.StepTrace.start'(35)
        assert _native27.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(35)
    }
    if (200 == 401) {
        assert NativeContext.header(_native28, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native28, 'success', false)
        assert _native27.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(36)
    _native27.body.data
    def _native29 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', grants, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(36)
    CustomKeywords.'qa.StepTrace.start'(37)
    def _native30 = WS.sendRequest(_native29)
    def _native31 = NativeContext.wrap(_native30, grants)
    def _native32 = NativeContext.original(_native31)
    CustomKeywords.'qa.StepTrace.passed'(37)
    CustomKeywords.'qa.StepTrace.start'(38)
    WS.verifyResponseStatusCode(_native32, 200)
    CustomKeywords.'qa.StepTrace.passed'(38)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(39)
        WS.verifyElementPropertyValue(_native32, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(39)
        CustomKeywords.'qa.StepTrace.start'(40)
        assert _native31.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(40)
    }
    if (200 == 401) {
        assert NativeContext.header(_native32, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native32, 'success', false)
        assert _native31.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(41)
    Map assigned = _native31.body.data?.asType(Map)
    assert assigned.permissions.collect({ def it ->
    it.permissionId
    }) == [permission.permissionId] : 'Role permission synchronization must persist exactly the selected permission.'
    CustomKeywords.'qa.StepTrace.passed'(41)
    CustomKeywords.'qa.StepTrace.start'(42)
    def _native33 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'system_admin', 'DELETE', grants + '/' + permission.permissionId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(42)
    CustomKeywords.'qa.StepTrace.start'(43)
    def _native34 = WS.sendRequest(_native33)
    def _native35 = NativeContext.wrap(_native34, grants + '/' + permission.permissionId)
    def _native36 = NativeContext.original(_native35)
    CustomKeywords.'qa.StepTrace.passed'(43)
    CustomKeywords.'qa.StepTrace.start'(44)
    WS.verifyResponseStatusCode(_native36, 200)
    CustomKeywords.'qa.StepTrace.passed'(44)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(45)
        WS.verifyElementPropertyValue(_native36, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(45)
        CustomKeywords.'qa.StepTrace.start'(46)
        assert _native35.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(46)
    }
    if (200 == 401) {
        assert NativeContext.header(_native36, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native36, 'success', false)
        assert _native35.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(47)
    Map revoked = _native35.body.data?.asType(Map)
    assert revoked.permissions.isEmpty() : 'Revoked role permission must disappear.'
    CustomKeywords.'qa.StepTrace.passed'(47)
    CustomKeywords.'qa.StepTrace.start'(48)
    def _native37 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'system_admin', 'DELETE', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(48)
    CustomKeywords.'qa.StepTrace.start'(49)
    def _native38 = WS.sendRequest(_native37)
    def _native39 = NativeContext.wrap(_native38, path)
    def _native40 = NativeContext.original(_native39)
    CustomKeywords.'qa.StepTrace.passed'(49)
    CustomKeywords.'qa.StepTrace.start'(50)
    WS.verifyResponseStatusCode(_native40, 200)
    CustomKeywords.'qa.StepTrace.passed'(50)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(51)
        WS.verifyElementPropertyValue(_native40, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(51)
        CustomKeywords.'qa.StepTrace.start'(52)
        assert _native39.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(52)
    }
    if (200 == 401) {
        assert NativeContext.header(_native40, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native40, 'success', false)
        assert _native39.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(53)
    _native39.body.data
    def _native41 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(53)
    CustomKeywords.'qa.StepTrace.start'(54)
    def _native42 = WS.sendRequest(_native41)
    def _native43 = NativeContext.wrap(_native42, path)
    def _native44 = NativeContext.original(_native43)
    CustomKeywords.'qa.StepTrace.passed'(54)
    CustomKeywords.'qa.StepTrace.start'(55)
    WS.verifyResponseStatusCode(_native44, 200)
    CustomKeywords.'qa.StepTrace.passed'(55)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(56)
        WS.verifyElementPropertyValue(_native44, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(56)
        CustomKeywords.'qa.StepTrace.start'(57)
        assert _native43.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(57)
    }
    if (200 == 401) {
        assert NativeContext.header(_native44, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native44, 'success', false)
        assert _native43.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(58)
    Map inactive = _native43.body.data?.asType(Map)
    assert inactive.isActive == false : 'Role deletion must deactivate the isolated role.'
    CustomKeywords.'qa.StepTrace.passed'(58)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
