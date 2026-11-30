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
// Không hoàn tất xe ra khi biển số không khớp
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC19_API_013_BienSoRaKhongKhop')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map context = UseCaseScenarios.admission(f)
    Map request = ['laneId' : UseCaseData.lane('OUT').laneId, 'subscriptionQrPayload' : context.qr, 'licensePlate' : UseCaseData.plate(), 'note' : 'QA WRONG PLATE']
    def _native1 = NativeContext.multipartRequest(findTestObject('API/Shared/' + 'POST'), UseCaseData.operatorRole(), '/parking/parking-sessions/check-out', request, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/parking/parking-sessions/check-out')
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    _native3.body.data
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/parking/parking-sessions/me?keyword=' + Support.encode(context.subscription.vehicle.data.licensePlate), null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/parking/parking-sessions/me?keyword=' + Support.encode(context.subscription.vehicle.data.licensePlate))
    def _native9 = NativeContext.original(_native7)
    WS.verifyResponseStatusCode(_native9, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    def _native8 = _native7.body.data
    assert _native8 instanceof List : 'Response data must be a list.'
    List rows = _native8
    assert rows.find({ def it ->
    it.parkingSessionId == context.id
    })?.status == 'OPEN' : 'Wrong-plate checkout must leave the original session open.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
