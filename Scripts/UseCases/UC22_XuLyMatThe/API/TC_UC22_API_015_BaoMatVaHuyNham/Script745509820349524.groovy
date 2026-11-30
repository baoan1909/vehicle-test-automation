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
// Báo mất nhầm rồi hủy trên thẻ vật lý QA riêng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC22_API_015_BaoMatVaHuyNham')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    String subId = Support.config().qaLostCardSubscriptionId?.toString()
    if (!(subId)) {
        throw new PreconditionMissing('A dedicated QA subscription with a paid physical card is required; local fee/hold prerequisites are not ready. Set qaLostCardSubscriptionId after preparing it.')
    }
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/access-control/subscriptions/' + subId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/access-control/subscriptions/' + subId)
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
    Map sub = _native4?.asType(Map)
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/people/customer-vehicles/' + sub.customerVehicleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/people/customer-vehicles/' + sub.customerVehicleId)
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
    Map car = _native9?.asType(Map)
    assert car.brand?.startsWith('QA Automation ') : 'Lost-card test accepts a QA-owned fixture only.'
    if (!(sub.cardId)) {
        throw new PreconditionMissing('QA subscription does not have an issued physical card.')
    }
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'parking_manager', 'POST', '/access-control/lost-card-reports', ['subscriptionId' : subId, 'timeOfLost' : Instant.now().minusSeconds(60).toString(), 'reporterName' : 'QA Automation', 'reporterPhone' : '0900000001', 'identifyCard' : '012345678901', 'note' : 'QA reported by mistake; cancel in finally.'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, '/access-control/lost-card-reports')
    def _native15 = NativeContext.original(_native13)
    WS.verifyResponseStatusCode(_native15, 201)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        WS.verifyElementPropertyValue(_native15, 'success', true)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
    }
    if (201 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    def _native14 = _native13.body.data
    Map report = _native14?.asType(Map)
    String id = report.lostCardReportId
    try {
        def _native16 = !(!(id))
        if (_native16) {
            _native16 = !(!(report.status == 'OPEN'))
        }
        assert _native16 : 'Lost report must be recorded for the QA card.'
    }
    finally {
        def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'parking_manager', 'PATCH', '/access-control/lost-card-reports/' + id + '/cancel', ['cancelReason' : 'QA found card; revert isolated report'], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native18 = WS.sendRequest(_native17)
        def _native19 = NativeContext.wrap(_native18, '/access-control/lost-card-reports/' + id + '/cancel')
        def _native21 = NativeContext.original(_native19)
        WS.verifyResponseStatusCode(_native21, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native21, 'success', true)
            assert _native19.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native21, 'success', false)
            assert _native19.body.message : 'Error response must have message.'
        }
        def _native20 = _native19.body.data
        _native20
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
