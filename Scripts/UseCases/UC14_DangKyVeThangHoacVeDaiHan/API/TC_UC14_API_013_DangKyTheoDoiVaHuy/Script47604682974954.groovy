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
// Đăng ký vé chờ duyệt, đọc lại và hủy
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC14_API_013_DangKyTheoDoiVaHuy')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map s = UseCaseScenarios.subscription(f)
    String path = '/access-control/subscriptions/' + s.id
    Map read = UseCaseScenarios.ownSubscription(s.id.toString())
    def _native1 = !(!(read.customerVehicleId == s.vehicle.id))
    if (_native1) {
        _native1 = !(!(read.status == 'PENDING'))
    }
    assert _native1 : 'Own request must be readable and pending.'
    def _native2 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'customer', 'PATCH', path + '/cancel', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native3 = WS.sendRequest(_native2)
    def _native4 = NativeContext.wrap(_native3, path + '/cancel')
    def _native6 = NativeContext.original(_native4)
    WS.verifyResponseStatusCode(_native6, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native6, 'success', true)
        assert _native4.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native6, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native6, 'success', false)
        assert _native4.body.message : 'Error response must have message.'
    }
    def _native5 = _native4.body.data
    assert _native5.status == 'CANCELLED' : 'Unapproved request must be cancellable.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
