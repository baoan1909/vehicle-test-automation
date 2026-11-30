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
// Cấp, khóa, mở khóa và ngưng thẻ QA
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC21_API_018_VongDoiTheQa')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    Map c = LastUseCaseScenarios.card(f)
    String path = '/access-control/cards/' + c.cardId
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/block', ['reason' : 'QA maintenance'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path + '/block')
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
    Map blocked = _native4?.asType(Map)
    assert blocked.status == 'BLOCKED' : 'Card must be BLOCKED after reasoned block.'
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', path + '/unblock', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, path + '/unblock')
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
    assert _native9?.asType(Map).status == 'AVAILABLE' : 'Unblock must restore previous AVAILABLE state.'
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'partner_admin', 'DELETE', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, path)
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
    _native14
    def _native16 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native17 = WS.sendRequest(_native16)
    def _native18 = NativeContext.wrap(_native17, path)
    def _native20 = NativeContext.original(_native18)
    WS.verifyResponseStatusCode(_native20, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native20, 'success', true)
        assert _native18.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native18.body.message : 'Error response must have message.'
    }
    def _native19 = _native18.body.data
    assert _native19?.asType(Map).status == 'RETIRED' : 'Delete retires a card.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
