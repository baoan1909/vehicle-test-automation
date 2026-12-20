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
// Lịch sử cá nhân phản ánh xe đang gửi và đã ra
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC20_API_016_LichSuOpenSangClosed')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map context = UseCaseScenarios.admission(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/parking/parking-sessions/me?keyword=' + Support.encode(context.subscription.vehicle.data.licensePlate)
    def _native2 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native3 = WS.sendRequest(_native2)
    def _native4 = NativeContext.wrap(_native3, path)
    def _native6 = NativeContext.original(_native4)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native6, 200)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native6, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native4.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (200 == 401) {
        assert NativeContext.header(_native6, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native6, 'success', false)
        assert _native4.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    def _native5 = _native4.body.data
    assert _native5 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    assert _native5.any({ def it ->
    def _native1 = !(!(it.parkingSessionId == context.id))
    if (_native1) {
        _native1 = !(!(it.status == 'OPEN'))
    }
    _native1
    }) : 'Own history must show the open QA session.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    UseCaseScenarios.checkout(context)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    UseCaseScenarios.cleanupSession(context.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    f.resources.removeAll({ def it ->
    def _native7 = !(!(it.type == 'parkingSession'))
    if (_native7) {
        _native7 = !(!(it.id == context.id))
    }
    _native7
    })
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path)
    def _native13 = NativeContext.original(_native11)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WS.verifyResponseStatusCode(_native13, 200)
    CustomKeywords.'qa.StepTrace.passed'(13)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(14)
        WS.verifyElementPropertyValue(_native13, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(14)
        CustomKeywords.'qa.StepTrace.start'(15)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(15)
    }
    if (200 == 401) {
        assert NativeContext.header(_native13, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native13, 'success', false)
        assert _native11.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(16)
    def _native12 = _native11.body.data
    assert _native12 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    assert _native12.any({ def it ->
    def _native8 = !(!(it.parkingSessionId == context.id))
    if (_native8) {
        _native8 = !(!(it.status == 'CLOSED'))
    }
    _native8
    }) : 'Own history must show the closed QA session.'
    CustomKeywords.'qa.StepTrace.passed'(17)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
