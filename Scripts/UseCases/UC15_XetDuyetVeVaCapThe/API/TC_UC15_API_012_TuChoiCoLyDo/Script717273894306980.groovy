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
// Từ chối yêu cầu phải có lý do và bảo vệ trạng thái cuối
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC15_API_012_TuChoiCoLyDo')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map s = UseCaseScenarios.subscription(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/access-control/subscriptions/' + s.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/reject', ['reason' : ' '], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path + '/reject')
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native4, 400)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native4, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    _native3.body.data
    assert UseCaseScenarios.ownSubscription(s.id.toString()).status == 'PENDING' : 'Invalid rejection must leave request pending.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/reject', ['reason' : 'QA isolated rejection'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, path + '/reject')
    def _native9 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WS.verifyResponseStatusCode(_native9, 200)
    CustomKeywords.'qa.StepTrace.passed'(10)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(11)
        WS.verifyElementPropertyValue(_native9, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(11)
        CustomKeywords.'qa.StepTrace.start'(12)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(12)
    }
    if (200 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native8 = _native7.body.data
    assert _native8.status == 'REJECTED' : 'Reasoned rejection must persist.'
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native10 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/approve', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    def _native11 = WS.sendRequest(_native10)
    def _native12 = NativeContext.wrap(_native11, path + '/approve')
    def _native13 = NativeContext.original(_native12)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WS.verifyResponseStatusCode(_native13, 409)
    CustomKeywords.'qa.StepTrace.passed'(16)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native13, 'success', true)
        assert _native12.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native13, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(17)
        WS.verifyElementPropertyValue(_native13, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(17)
        CustomKeywords.'qa.StepTrace.start'(18)
        assert _native12.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(18)
    }
    CustomKeywords.'qa.StepTrace.start'(19)
    _native12.body.data
    CustomKeywords.'qa.StepTrace.passed'(19)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
