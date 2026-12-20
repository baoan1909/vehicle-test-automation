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
// Requester tạo, sửa, theo dõi, mở lại và đóng yêu cầu QA
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC26_API_017_NguoiGuiTheoDoiMoLaiVaDong')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map t = LastUseCaseScenarios.ticket(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/operations/support-tickets/' + t.id
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', '/operations/support-tickets/mine/' + t.id, t.payload + ['title' : 'QA Automation updated ' + f.runId], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/operations/support-tickets/mine/' + t.id)
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    def _native4 = _native3.body.data
    Map changed = _native4?.asType(Map)
    assert changed.title.startsWith('QA Automation updated') : 'Owner edit must persist.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    LastUseCaseScenarios.startTicket(t.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/resolve', ['resolutionNote' : 'QA request resolved'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, path + '/resolve')
    def _native10 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WS.verifyResponseStatusCode(_native10, 200)
    CustomKeywords.'qa.StepTrace.passed'(11)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(12)
        WS.verifyElementPropertyValue(_native10, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(12)
        CustomKeywords.'qa.StepTrace.start'(13)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(13)
    }
    if (200 == 401) {
        assert NativeContext.header(_native10, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native10, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native9 = _native8.body.data
    _native9
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/operations/support-tickets/mine/' + t.id + '/reopen', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, '/operations/support-tickets/mine/' + t.id + '/reopen')
    def _native15 = NativeContext.original(_native13)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WS.verifyResponseStatusCode(_native15, 200)
    CustomKeywords.'qa.StepTrace.passed'(16)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(17)
        WS.verifyElementPropertyValue(_native15, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(17)
        CustomKeywords.'qa.StepTrace.start'(18)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(18)
    }
    if (200 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(19)
    def _native14 = _native13.body.data
    _native14
    def _native16 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/operations/support-tickets/mine/' + t.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    def _native17 = WS.sendRequest(_native16)
    def _native18 = NativeContext.wrap(_native17, '/operations/support-tickets/mine/' + t.id)
    def _native20 = NativeContext.original(_native18)
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WS.verifyResponseStatusCode(_native20, 200)
    CustomKeywords.'qa.StepTrace.passed'(21)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(22)
        WS.verifyElementPropertyValue(_native20, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(22)
        CustomKeywords.'qa.StepTrace.start'(23)
        assert _native18.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(23)
    }
    if (200 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native18.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(24)
    def _native19 = _native18.body.data
    assert _native19?.asType(Map).status == 'IN_PROGRESS' : 'Owner must see reopened request in progress.'
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(25)
    CustomKeywords.'qa.StepTrace.start'(26)
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, path)
    def _native25 = NativeContext.original(_native23)
    CustomKeywords.'qa.StepTrace.passed'(26)
    CustomKeywords.'qa.StepTrace.start'(27)
    WS.verifyResponseStatusCode(_native25, 200)
    CustomKeywords.'qa.StepTrace.passed'(27)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(28)
        WS.verifyElementPropertyValue(_native25, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(28)
        CustomKeywords.'qa.StepTrace.start'(29)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(29)
    }
    if (200 == 401) {
        assert NativeContext.header(_native25, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native25, 'success', false)
        assert _native23.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(30)
    def _native24 = _native23.body.data
    assert _native24?.asType(Map).reopenCount == 1 : 'Admin audit must expose incremented reopen counter.'
    CustomKeywords.'qa.StepTrace.passed'(30)
    CustomKeywords.'qa.StepTrace.start'(31)
    def _native26 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'system_admin', 'PATCH', path + '/resolve', ['resolutionNote' : 'QA reopened request resolved'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(31)
    CustomKeywords.'qa.StepTrace.start'(32)
    def _native27 = WS.sendRequest(_native26)
    def _native28 = NativeContext.wrap(_native27, path + '/resolve')
    def _native30 = NativeContext.original(_native28)
    CustomKeywords.'qa.StepTrace.passed'(32)
    CustomKeywords.'qa.StepTrace.start'(33)
    WS.verifyResponseStatusCode(_native30, 200)
    CustomKeywords.'qa.StepTrace.passed'(33)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(34)
        WS.verifyElementPropertyValue(_native30, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(34)
        CustomKeywords.'qa.StepTrace.start'(35)
        assert _native28.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(35)
    }
    if (200 == 401) {
        assert NativeContext.header(_native30, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native30, 'success', false)
        assert _native28.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(36)
    def _native29 = _native28.body.data
    _native29
    def _native31 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/operations/support-tickets/mine/' + t.id + '/close', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(36)
    CustomKeywords.'qa.StepTrace.start'(37)
    def _native32 = WS.sendRequest(_native31)
    def _native33 = NativeContext.wrap(_native32, '/operations/support-tickets/mine/' + t.id + '/close')
    def _native35 = NativeContext.original(_native33)
    CustomKeywords.'qa.StepTrace.passed'(37)
    CustomKeywords.'qa.StepTrace.start'(38)
    WS.verifyResponseStatusCode(_native35, 200)
    CustomKeywords.'qa.StepTrace.passed'(38)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(39)
        WS.verifyElementPropertyValue(_native35, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(39)
        CustomKeywords.'qa.StepTrace.start'(40)
        assert _native33.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(40)
    }
    if (200 == 401) {
        assert NativeContext.header(_native35, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native35, 'success', false)
        assert _native33.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(41)
    def _native34 = _native33.body.data
    _native34
    def _native36 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/operations/support-tickets/mine/' + t.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(41)
    CustomKeywords.'qa.StepTrace.start'(42)
    def _native37 = WS.sendRequest(_native36)
    def _native38 = NativeContext.wrap(_native37, '/operations/support-tickets/mine/' + t.id)
    def _native40 = NativeContext.original(_native38)
    CustomKeywords.'qa.StepTrace.passed'(42)
    CustomKeywords.'qa.StepTrace.start'(43)
    WS.verifyResponseStatusCode(_native40, 200)
    CustomKeywords.'qa.StepTrace.passed'(43)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(44)
        WS.verifyElementPropertyValue(_native40, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(44)
        CustomKeywords.'qa.StepTrace.start'(45)
        assert _native38.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(45)
    }
    if (200 == 401) {
        assert NativeContext.header(_native40, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native40, 'success', false)
        assert _native38.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(46)
    def _native39 = _native38.body.data
    assert _native39?.asType(Map).status == 'CLOSED' : 'Requester must be able to close resolved QA ticket.'
    CustomKeywords.'qa.StepTrace.passed'(46)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
