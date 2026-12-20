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
// Admin sửa, ngưng và kích hoạt đúng tài khoản customer kiểm thử rồi khôi phục
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC11_API_018_CapNhatVaKhoiPhucHoSo')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/people/customers', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/people/customers')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(3)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(4)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(4)
        CustomKeywords.'qa.StepTrace.start'(5)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(5)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(6)
    def _native4 = _native3.body.data
    assert _native4 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    Map before = _native4.find({ def it ->
    it.accountEmail == Support.account('customer').username
    })?.asType(Map)
    def _native6 = !(!(!(before)))
    if (!(_native6)) {
        _native6 = !(!(before.approvalStatus != 'APPROVED'))
    }
    if (_native6) {
        throw new PreconditionMissing('The supplied customer test account must have an APPROVED profile for this reversible lifecycle test.')
    }
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    String path = '/people/customers/' + before.customerId
    Map profile = [:]
    ['fullName', 'dateOfBirth', 'gender', 'phoneNumber', 'identifyCard', 'status'].each({ def key ->
    profile [ key] = before.userProfile [ key]
    })
    Map original = ['userProfile' : profile, 'customer' : ['customerType' : before.customerType]]
    UseCaseScenarios.savePrivate('qa-customer-restore', ['path' : path, 'body' : original, 'status' : before.status])
    CustomKeywords.'qa.StepTrace.passed'(8)
    try {
        CustomKeywords.'qa.StepTrace.start'(9)
        def _native7 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', path, ['userProfile' : profile + ['fullName' : 'QA Automation Customer'], 'customer' : ['customerType' : before.customerType]], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(9)
        CustomKeywords.'qa.StepTrace.start'(10)
        def _native8 = WS.sendRequest(_native7)
        def _native9 = NativeContext.wrap(_native8, path)
        def _native11 = NativeContext.original(_native9)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        WS.verifyResponseStatusCode(_native11, 200)
        CustomKeywords.'qa.StepTrace.passed'(11)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(12)
            WS.verifyElementPropertyValue(_native11, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(12)
            CustomKeywords.'qa.StepTrace.start'(13)
            assert _native9.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(13)
        }
        if (200 == 401) {
            assert NativeContext.header(_native11, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native11, 'success', false)
            assert _native9.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(14)
        def _native10 = _native9.body.data
        _native10
        def _native12 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(14)
        CustomKeywords.'qa.StepTrace.start'(15)
        def _native13 = WS.sendRequest(_native12)
        def _native14 = NativeContext.wrap(_native13, path)
        def _native16 = NativeContext.original(_native14)
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        WS.verifyResponseStatusCode(_native16, 200)
        CustomKeywords.'qa.StepTrace.passed'(16)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(17)
            WS.verifyElementPropertyValue(_native16, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(17)
            CustomKeywords.'qa.StepTrace.start'(18)
            assert _native14.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(18)
        }
        if (200 == 401) {
            assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native16, 'success', false)
            assert _native14.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(19)
        def _native15 = _native14.body.data
        assert _native15.userProfile.fullName == 'QA Automation Customer' : 'Customer profile update must persist.'
        CustomKeywords.'qa.StepTrace.passed'(19)
        CustomKeywords.'qa.StepTrace.start'(20)
        def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/inactivate', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(20)
        CustomKeywords.'qa.StepTrace.start'(21)
        def _native18 = WS.sendRequest(_native17)
        def _native19 = NativeContext.wrap(_native18, path + '/inactivate')
        def _native21 = NativeContext.original(_native19)
        CustomKeywords.'qa.StepTrace.passed'(21)
        CustomKeywords.'qa.StepTrace.start'(22)
        WS.verifyResponseStatusCode(_native21, 200)
        CustomKeywords.'qa.StepTrace.passed'(22)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(23)
            WS.verifyElementPropertyValue(_native21, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(23)
            CustomKeywords.'qa.StepTrace.start'(24)
            assert _native19.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(24)
        }
        if (200 == 401) {
            assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native21, 'success', false)
            assert _native19.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(25)
        def _native20 = _native19.body.data
        assert _native20.status == 'INACTIVE' : 'Inactivation must persist.'
        CustomKeywords.'qa.StepTrace.passed'(25)
        CustomKeywords.'qa.StepTrace.start'(26)
        def _native22 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/activate', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(26)
        CustomKeywords.'qa.StepTrace.start'(27)
        def _native23 = WS.sendRequest(_native22)
        def _native24 = NativeContext.wrap(_native23, path + '/activate')
        def _native26 = NativeContext.original(_native24)
        CustomKeywords.'qa.StepTrace.passed'(27)
        CustomKeywords.'qa.StepTrace.start'(28)
        WS.verifyResponseStatusCode(_native26, 200)
        CustomKeywords.'qa.StepTrace.passed'(28)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(29)
            WS.verifyElementPropertyValue(_native26, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(29)
            CustomKeywords.'qa.StepTrace.start'(30)
            assert _native24.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(30)
        }
        if (200 == 401) {
            assert NativeContext.header(_native26, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native26, 'success', false)
            assert _native24.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(31)
        def _native25 = _native24.body.data
        assert _native25.status == 'ACTIVE' : 'Approved customer must be reactivated.'
        CustomKeywords.'qa.StepTrace.passed'(31)
    }
    catch (Throwable stepProblem) { qa.StepTrace.failed(nativeState, stepProblem); throw stepProblem } finally {
        def _native27 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'system_admin', 'PUT', path, original, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native28 = WS.sendRequest(_native27)
        def _native29 = NativeContext.wrap(_native28, path)
        def _native31 = NativeContext.original(_native29)
        WS.verifyResponseStatusCode(_native31, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native31, 'success', true)
            assert _native29.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native31, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native31, 'success', false)
            assert _native29.body.message : 'Error response must have message.'
        }
        def _native30 = _native29.body.data
        _native30
        def _native32 = null
        if (before.status == 'ACTIVE') {
            _native32 = '/activate'
        } else {
            _native32 = '/inactivate'
        }
        def _native33 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + _native32, null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native34 = WS.sendRequest(_native33)
        def _native35 = NativeContext.wrap(_native34, path + _native32)
        def _native37 = NativeContext.original(_native35)
        WS.verifyResponseStatusCode(_native37, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native37, 'success', true)
            assert _native35.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native37, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native37, 'success', false)
            assert _native35.body.message : 'Error response must have message.'
        }
        def _native36 = _native35.body.data
        _native36
        def _native38 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native39 = WS.sendRequest(_native38)
        def _native40 = NativeContext.wrap(_native39, path)
        def _native42 = NativeContext.original(_native40)
        WS.verifyResponseStatusCode(_native42, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native42, 'success', true)
            assert _native40.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native42, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native42, 'success', false)
            assert _native40.body.message : 'Error response must have message.'
        }
        def _native41 = _native40.body.data
        Map restored = _native41
        def _native43 = !(!(restored.userProfile.fullName == profile.fullName))
        if (_native43) {
            _native43 = !(!(restored.status == before.status))
        }
        assert _native43 : 'Provided customer profile must be restored exactly.'
        UseCaseScenarios.savePrivate('qa-customer-restore', [:])
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
