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
// Guest đặt chỗ, bảo vệ token truy cập và hủy
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC17_API_014_DatChoGuestBaoVeToken')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map r = UseCaseScenarios.reservation(f, spec.workflow == 'reservationGuestLifecycle')
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    assert UseCaseScenarios.readReservation(r).status == 'PENDING_PAYMENT' : 'Reservation must be retrievable before payment.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    if (r.guest) {
        def _native1 = NativeContext.guestRequest(findTestObject('API/Shared/' + 'GET'), 'GET', r.id.toString(), 'qa-invalid-access', null)
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native2 = WS.sendRequest(_native1)
        def _native3 = NativeContext.wrap(_native2, '/public/parking/reservations/' + r.id.toString())
        def _native4 = NativeContext.original(_native3)
        WS.verifyResponseStatusCode(_native4, 403)
        if (403 >= 200 && 403 < 300 && 403 != 204) {
            WS.verifyElementPropertyValue(_native4, 'success', true)
            assert _native3.body.timestamp : 'Successful response must have timestamp.'
        }
        if (403 == 401) {
            assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (403 >= 400) {
            WS.verifyElementPropertyValue(_native4, 'success', false)
            assert _native3.body.message : 'Error response must have message.'
        }
        _native3.body.data
    } else {
        def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'customer', 'POST', '/parking/reservations/' + r.id + '/cancel', null, null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native6 = WS.sendRequest(_native5)
        def _native7 = NativeContext.wrap(_native6, '/parking/reservations/' + r.id + '/cancel')
        def _native8 = NativeContext.original(_native7)
        WS.verifyResponseStatusCode(_native8, 409)
        if (409 >= 200 && 409 < 300 && 409 != 204) {
            WS.verifyElementPropertyValue(_native8, 'success', true)
            assert _native7.body.timestamp : 'Successful response must have timestamp.'
        }
        if (409 == 401) {
            assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (409 >= 400) {
            WS.verifyElementPropertyValue(_native8, 'success', false)
            assert _native7.body.message : 'Error response must have message.'
        }
        _native7.body.data
    }
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    UseCaseScenarios.recordQaCash(r.data.invoiceId.toString(), 'QA reservation payment')
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    assert UseCaseScenarios.readReservation(r).status == 'HELD' : 'Payment must hold the chosen space.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    UseCaseScenarios.cleanupReservation(r.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    f.resources.removeAll({ def it ->
    def _native9 = !(!(it.type == 'reservation'))
    if (_native9) {
        _native9 = !(!(it.id == r.id))
    }
    _native9
    })
    CustomKeywords.'qa.StepTrace.passed'(7)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
