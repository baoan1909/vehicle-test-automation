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
// Mỗi khách hàng chỉ có một xe mặc định
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC13_API_018_MotXeMacDinh')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/people/customer-vehicles/me', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/people/customer-vehicles/me')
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
    List original = _native4
    Map originalDefault = original.find({ def it ->
    it.isDefault == true
    })?.asType(Map)
    CustomKeywords.'qa.StepTrace.passed'(7)
    try {
        CustomKeywords.'qa.StepTrace.start'(8)
        Map first = UseCaseScenarios.vehicle(f)
        CustomKeywords.'qa.StepTrace.passed'(8)
        CustomKeywords.'qa.StepTrace.start'(9)
        Map second = UseCaseScenarios.vehicle(f)
        CustomKeywords.'qa.StepTrace.passed'(9)
        CustomKeywords.'qa.StepTrace.start'(10)
        def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', '/people/customer-vehicles/' + first.id + '/mark-default', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        def _native7 = WS.sendRequest(_native6)
        def _native8 = NativeContext.wrap(_native7, '/people/customer-vehicles/' + first.id + '/mark-default')
        def _native10 = NativeContext.original(_native8)
        CustomKeywords.'qa.StepTrace.passed'(11)
        CustomKeywords.'qa.StepTrace.start'(12)
        WS.verifyResponseStatusCode(_native10, 200)
        CustomKeywords.'qa.StepTrace.passed'(12)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(13)
            WS.verifyElementPropertyValue(_native10, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(13)
            CustomKeywords.'qa.StepTrace.start'(14)
            assert _native8.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(14)
        }
        if (200 == 401) {
            assert NativeContext.header(_native10, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native10, 'success', false)
            assert _native8.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(15)
        def _native9 = _native8.body.data
        _native9
        def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', '/people/customer-vehicles/' + second.id + '/mark-default', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        def _native12 = WS.sendRequest(_native11)
        def _native13 = NativeContext.wrap(_native12, '/people/customer-vehicles/' + second.id + '/mark-default')
        def _native15 = NativeContext.original(_native13)
        CustomKeywords.'qa.StepTrace.passed'(16)
        CustomKeywords.'qa.StepTrace.start'(17)
        WS.verifyResponseStatusCode(_native15, 200)
        CustomKeywords.'qa.StepTrace.passed'(17)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(18)
            WS.verifyElementPropertyValue(_native15, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(18)
            CustomKeywords.'qa.StepTrace.start'(19)
            assert _native13.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(19)
        }
        if (200 == 401) {
            assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native15, 'success', false)
            assert _native13.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(20)
        def _native14 = _native13.body.data
        _native14
        def _native16 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/people/customer-vehicles/me', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(20)
        CustomKeywords.'qa.StepTrace.start'(21)
        def _native17 = WS.sendRequest(_native16)
        def _native18 = NativeContext.wrap(_native17, '/people/customer-vehicles/me')
        def _native20 = NativeContext.original(_native18)
        CustomKeywords.'qa.StepTrace.passed'(21)
        CustomKeywords.'qa.StepTrace.start'(22)
        WS.verifyResponseStatusCode(_native20, 200)
        CustomKeywords.'qa.StepTrace.passed'(22)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            CustomKeywords.'qa.StepTrace.start'(23)
            WS.verifyElementPropertyValue(_native20, 'success', true)
            CustomKeywords.'qa.StepTrace.passed'(23)
            CustomKeywords.'qa.StepTrace.start'(24)
            assert _native18.body.timestamp : 'Successful response must have timestamp.'
            CustomKeywords.'qa.StepTrace.passed'(24)
        }
        if (200 == 401) {
            assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native20, 'success', false)
            assert _native18.body.message : 'Error response must have message.'
        }
        CustomKeywords.'qa.StepTrace.start'(25)
        def _native19 = _native18.body.data
        assert _native19 instanceof List : 'Response data must be a list.'
        CustomKeywords.'qa.StepTrace.passed'(25)
        CustomKeywords.'qa.StepTrace.start'(26)
        List current = _native19
        def _native21 = !(!(current.count({ def it ->
    it.isDefault == true
        }) == 1))
        if (_native21) {
            _native21 = !(!(current.find({ def it ->
    it.customerVehicleId == second.id
            }).isDefault == true))
        }
        assert _native21 : 'Only the selected vehicle may remain default.'
        CustomKeywords.'qa.StepTrace.passed'(26)
    }
    catch (Throwable stepProblem) { qa.StepTrace.failed(nativeState, stepProblem); throw stepProblem } finally {
        if (originalDefault) {
            def _native22 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', '/people/customer-vehicles/' + originalDefault.customerVehicleId + '/mark-default', null, null, [:])
            'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
            def _native23 = WS.sendRequest(_native22)
            def _native24 = NativeContext.wrap(_native23, '/people/customer-vehicles/' + originalDefault.customerVehicleId + '/mark-default')
            def _native26 = NativeContext.original(_native24)
            WS.verifyResponseStatusCode(_native26, 200)
            if (200 >= 200 && 200 < 300 && 200 != 204) {
                WS.verifyElementPropertyValue(_native26, 'success', true)
                assert _native24.body.timestamp : 'Successful response must have timestamp.'
            }
            if (200 == 401) {
                assert NativeContext.header(_native26, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
            } else if (200 >= 400) {
                WS.verifyElementPropertyValue(_native26, 'success', false)
                assert _native24.body.message : 'Error response must have message.'
            }
            def _native25 = _native24.body.data
            _native25
        }
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
