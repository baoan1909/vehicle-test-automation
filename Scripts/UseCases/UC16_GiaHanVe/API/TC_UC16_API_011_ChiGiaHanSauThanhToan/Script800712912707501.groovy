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
// Chặn gia hạn trùng và chỉ kéo dài khi đã thanh toán
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC16_API_011_ChiGiaHanSauThanhToan')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    UseCaseScenarios.requireFees('SUBSCRIPTION_RENEWAL')
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map s = UseCaseScenarios.activeOwnedSubscription()
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map before = UseCaseScenarios.ownSubscription(s.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    Map request = ['ticketTypeId' : UseCaseData.ticketType('MONTHLY').ticketTypeId, 'periodQuantity' : 1, 'physicalCardRequested' : false]
    UseCaseScenarios.requireRenewalPrice(before, request.ticketTypeId.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/access-control/subscriptions/me/' + s.id + '/renewal', request, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/access-control/subscriptions/me/' + s.id + '/renewal')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WS.verifyResponseStatusCode(_native5, 201)
    CustomKeywords.'qa.StepTrace.passed'(7)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(8)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(8)
        CustomKeywords.'qa.StepTrace.start'(9)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(9)
    }
    if (201 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(10)
    def _native4 = _native3.body.data
    Map renewed = _native4
    def _native6 = renewed.invoiceId
    def _native7 = null
    if (_native6) {
        _native7 = _native6
    } else {
        _native7 = renewed.invoice?.invoiceId
    }
    String invoiceId = _native7?.toString()
    assert invoiceId : 'Renewal must expose its invoice ID.'
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    UseCaseScenarios.QA_INVOICES.add(invoiceId)
    CustomKeywords.'qa.StepTrace.passed'(11)
    try {
        CustomKeywords.'qa.StepTrace.start'(12)
        assert UseCaseScenarios.ownSubscription(s.id.toString()).effectiveTo == before.effectiveTo : 'An unpaid renewal must not extend validity.'
        CustomKeywords.'qa.StepTrace.passed'(12)
        CustomKeywords.'qa.StepTrace.start'(13)
        def _native8 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/access-control/subscriptions/me/' + s.id + '/renewal', request, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(13)
        CustomKeywords.'qa.StepTrace.start'(14)
        def _native9 = WS.sendRequest(_native8)
        def _native10 = NativeContext.wrap(_native9, '/access-control/subscriptions/me/' + s.id + '/renewal')
        def _native11 = NativeContext.original(_native10)
        CustomKeywords.'qa.StepTrace.passed'(14)
        CustomKeywords.'qa.StepTrace.start'(15)
        WS.verifyResponseStatusCode(_native11, 409)
        CustomKeywords.'qa.StepTrace.passed'(15)
        if (409 >= 200 && 409 < 300 && 409 != 204) {
            WS.verifyElementPropertyValue(_native11, 'success', true)
            assert _native10.body.timestamp : 'Successful response must have timestamp.'
        }
        if (409 == 401) {
            assert NativeContext.header(_native11, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (409 >= 400) {
            CustomKeywords.'qa.StepTrace.start'(16)
            WS.verifyElementPropertyValue(_native11, 'success', false)
            CustomKeywords.'qa.StepTrace.passed'(16)
            CustomKeywords.'qa.StepTrace.start'(17)
            assert _native10.body.message : 'Error response must have message.'
            CustomKeywords.'qa.StepTrace.passed'(17)
        }
        CustomKeywords.'qa.StepTrace.start'(18)
        _native10.body.data
        CustomKeywords.'qa.StepTrace.passed'(18)
    }
    catch (Throwable stepProblem) { qa.StepTrace.failed(nativeState, stepProblem); throw stepProblem } finally {
        UseCaseScenarios.recordQaCash(invoiceId, 'complete isolated QA renewal')
    }
    CustomKeywords.'qa.StepTrace.start'(19)
    Map after = UseCaseScenarios.ownSubscription(s.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    assert LocalDate.parse(after.effectiveTo.toString()).isAfter(LocalDate.parse(before.effectiveTo.toString())) : 'Paid renewal must extend effectiveTo.'
    CustomKeywords.'qa.StepTrace.passed'(20)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
