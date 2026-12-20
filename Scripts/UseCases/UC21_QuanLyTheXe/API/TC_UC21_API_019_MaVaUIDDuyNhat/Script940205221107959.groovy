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
// Không sửa trực tiếp mã và UID của thẻ QA
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC21_API_019_MaVaUIDDuyNhat')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map first = LastUseCaseScenarios.card(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map second = LastUseCaseScenarios.card(f)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', '/access-control/cards/' + second.cardId, ['cardNumber' : first.cardNumber, 'uid' : first.uid, 'cardTypeId' : second.cardTypeId], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/access-control/cards/' + second.cardId)
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WS.verifyResponseStatusCode(_native4, 400)
    CustomKeywords.'qa.StepTrace.passed'(5)
    if (400 >= 200 && 400 < 300 && 400 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (400 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (400 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(6)
        WS.verifyElementPropertyValue(_native4, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(6)
        CustomKeywords.'qa.StepTrace.start'(7)
        assert _native3.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(7)
    }
    CustomKeywords.'qa.StepTrace.start'(8)
    _native3.body.data
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/access-control/cards/' + second.cardId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/access-control/cards/' + second.cardId)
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
    Map unchanged = _native8?.asType(Map)
    def _native10 = !(!(unchanged.cardNumber == second.cardNumber))
    if (_native10) {
        _native10 = !(!(unchanged.uid == second.uid))
    }
    assert _native10 : 'Rejected identity update must leave original card identifiers intact.'
    CustomKeywords.'qa.StepTrace.passed'(13)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
