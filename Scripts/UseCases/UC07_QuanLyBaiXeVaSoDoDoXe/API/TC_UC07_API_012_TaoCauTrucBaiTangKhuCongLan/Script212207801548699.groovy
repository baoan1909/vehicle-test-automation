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
// Tạo bãi SETUP, tầng, khu, cổng, làn và kiểm tra quan hệ
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC07_API_012_TaoCauTrucBaiTangKhuCongLan')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map s = Workflows.structure(f, true)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/parking-lots/' + s.lot.id + '/levels', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/parking-lots/' + s.lot.id + '/levels')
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
    assert _native4 instanceof List : 'Response data must be a list.'
    List levels = _native4
    assert levels.any({ def it ->
    it.parkingLevelId == s.level.parkingLevelId
    }) : 'New level must belong to the isolated lot.'
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/parking/zones/' + s.zone.zoneId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/parking/zones/' + s.zone.zoneId)
    def _native9 = NativeContext.original(_native8)
    WS.verifyResponseStatusCode(_native9, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    Map zone = _native8.body.data?.asType(Map)
    def _native10 = !(!(zone.parkingLotId == s.lot.id))
    if (_native10) {
        _native10 = !(!(zone.parkingLevelId == s.level.parkingLevelId))
    }
    def _native11 = !(!(_native10))
    if (_native11) {
        _native11 = !(!(zone.capacity == 3))
    }
    assert _native11 : 'Zone structure and capacity must persist.'
    def _native12 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/parking/lanes/' + s.lane.laneId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native13 = WS.sendRequest(_native12)
    def _native14 = NativeContext.wrap(_native13, '/parking/lanes/' + s.lane.laneId)
    def _native15 = NativeContext.original(_native14)
    WS.verifyResponseStatusCode(_native15, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native15, 'success', true)
        assert _native14.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native14.body.message : 'Error response must have message.'
    }
    Map lane = _native14.body.data?.asType(Map)
    def _native16 = !(!(lane.gateId == s.gate.gateId))
    if (_native16) {
        _native16 = !(!(lane.direction == 'IN'))
    }
    assert _native16 : 'Lane must retain its gate and direction.'
    def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'parking_manager', 'GET', '/parking/parking-lots/' + s.lot.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native18 = WS.sendRequest(_native17)
    def _native19 = NativeContext.wrap(_native18, '/parking/parking-lots/' + s.lot.id)
    def _native20 = NativeContext.original(_native19)
    WS.verifyResponseStatusCode(_native20, 403)
    if (403 >= 200 && 403 < 300 && 403 != 204) {
        WS.verifyElementPropertyValue(_native20, 'success', true)
        assert _native19.body.timestamp : 'Successful response must have timestamp.'
    }
    if (403 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (403 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native19.body.message : 'Error response must have message.'
    }
    _native19.body.data
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
