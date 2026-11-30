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
// Quote gia hạn không thay đổi thời hạn vé
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC16_API_010_QuoteKhongThayDoiThoiHan')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map s = UseCaseScenarios.activeOwnedSubscription()
    Map before = UseCaseScenarios.ownSubscription(s.id.toString())
    UseCaseScenarios.requireRenewalPrice(before, s.data.ticketTypeId.toString())
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/access-control/subscriptions/me/' + s.id + '/renewal/quote', ['ticketTypeId' : s.data.ticketTypeId, 'periodQuantity' : 1, 'physicalCardRequested' : false], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/access-control/subscriptions/me/' + s.id + '/renewal/quote')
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
    Map quote = _native4
    def _native6 = !(!(quote.finalAmount != null))
    if (!(_native6)) {
        _native6 = !(!(quote.price != null))
    }
    def _native7 = !(!(_native6))
    if (!(_native7)) {
        _native7 = !(!(quote.totalAmount != null))
    }
    assert _native7 : 'Renewal quote must contain the charge.'
    assert UseCaseScenarios.ownSubscription(s.id.toString()).effectiveTo == before.effectiveTo : 'A quote must not extend the ticket.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
