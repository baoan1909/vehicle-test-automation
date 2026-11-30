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
// Tạo và kích hoạt quy tắc giá trên bãi QA riêng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC08_API_013_TaoSuaKichHoatVaNgungBangGia')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map lot = f.newLot()
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-rules', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/catalog/price-rules')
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
    Map seed = _native4.find({ def it ->
    it.lifecycleStatus == 'ACTIVE'
    })
    if (!(seed)) {
        throw new PreconditionMissing('No active price rule available as an input template.')
    }
    Map ruleBody = ['parkingLotId' : lot.id, 'pricePlanId' : seed.pricePlanId, 'vehicleTypeId' : seed.vehicleTypeId, 'ticketTypeId' : seed.ticketTypeId, 'ruleName' : 'QA Isolated Rule', 'timeFrom' : seed.timeFrom, 'timeTo' : seed.timeTo, 'basePrice' : 12345, 'unit' : seed.unit, 'lostCardFee' : 0, 'priority' : 0]
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/catalog/price-rules', ruleBody, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/catalog/price-rules')
    def _native9 = NativeContext.original(_native8)
    WS.verifyResponseStatusCode(_native9, 201)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (201 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    Map rule = _native8.body.data?.asType(Map)
    f.track('rule', rule.priceRuleId)
    def _native10 = !(!(rule.lifecycleStatus == 'DRAFT'))
    if (_native10) {
        _native10 = !(!(rule.basePrice == 12345))
    }
    assert _native10 : 'New price rule must persist its price in DRAFT.'
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', '/catalog/price-rules/' + rule.priceRuleId + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, '/catalog/price-rules/' + rule.priceRuleId + '/activate')
    def _native14 = NativeContext.original(_native13)
    WS.verifyResponseStatusCode(_native14, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native14, 'success', true)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native14, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native14, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    Map activated = _native13.body.data?.asType(Map)
    assert activated.lifecycleStatus == 'ACTIVE' : 'Price rule activation must persist.'
    def _native15 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'partner_admin', 'DELETE', '/catalog/price-rules/' + rule.priceRuleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native16 = WS.sendRequest(_native15)
    def _native17 = NativeContext.wrap(_native16, '/catalog/price-rules/' + rule.priceRuleId)
    def _native18 = NativeContext.original(_native17)
    WS.verifyResponseStatusCode(_native18, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native18, 'success', true)
        assert _native17.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native18, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native18, 'success', false)
        assert _native17.body.message : 'Error response must have message.'
    }
    _native17.body.data
    def _native19 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-rules/' + rule.priceRuleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native20 = WS.sendRequest(_native19)
    def _native21 = NativeContext.wrap(_native20, '/catalog/price-rules/' + rule.priceRuleId)
    def _native22 = NativeContext.original(_native21)
    WS.verifyResponseStatusCode(_native22, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native22, 'success', true)
        assert _native21.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native22, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native22, 'success', false)
        assert _native21.body.message : 'Error response must have message.'
    }
    Map read = _native21.body.data?.asType(Map)
    assert read.lifecycleStatus == 'INACTIVE' : 'Price rule deactivation must persist.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
