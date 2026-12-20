import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling
import qa.AcceptanceFixtures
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
// Tạo hold trước xe vào và hủy hold
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC18_API_016_GiuChoVaoVaHuy')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map ticket = AcceptanceFixtures.getOrCreateFreePhysicalCardBase()
    Map vehicle = UseCaseScenarios.expect('customer','GET','/people/customer-vehicles/'+ticket.customerVehicleId)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map request = ['subscriptionQrPayload' : UseCaseScenarios.qr(ticket.subscriptionId.toString()), 'laneId' : UseCaseData.lane('IN',ticket.parkingLotId.toString(),'SPACE').laneId, 'vehicleTypeId' : vehicle.vehicleTypeId, 'licensePlate' : vehicle.licensePlate, 'requestId' : Support.nonexistent()]
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), UseCaseData.operatorRole(), 'POST', '/parking/parking-sessions/check-in/space-holds', request, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/parking/parking-sessions/check-in/space-holds')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native5, 201)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (201 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    def _native4 = _native3.body.data
    Map hold = _native4
    f.track('spaceHold', hold.holdId, UseCaseData.operatorRole())
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native6 = !(!(hold.holdId))
    if (_native6) {
        _native6 = !(!(hold.status == 'HELD'))
    }
    assert _native6 : 'Admission hold must be short-lived and HELD.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native7 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), UseCaseData.operatorRole(), 'DELETE', '/parking/parking-sessions/check-in/space-holds/' + hold.holdId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    def _native8 = WS.sendRequest(_native7)
    def _native9 = NativeContext.wrap(_native8, '/parking/parking-sessions/check-in/space-holds/' + hold.holdId)
    def _native11 = NativeContext.original(_native9)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WS.verifyResponseStatusCode(_native11, 200)
    CustomKeywords.'qa.StepTrace.passed'(11)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(12)
        WS.verifyElementPropertyValue(_native11, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(12)
        CustomKeywords.'qa.StepTrace.start'(13)
        assert _native9.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(13)
    }
    if (200 == 401) {
        assert NativeContext.header(_native11, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native11, 'success', false)
        assert _native9.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native10 = _native9.body.data
    _native10
    f.resources.removeAll({ def it ->
    def _native12 = !(!(it.type == 'spaceHold'))
    if (_native12) {
        _native12 = !(!(it.id == hold.holdId))
    }
    _native12
    })
    CustomKeywords.'qa.StepTrace.passed'(14)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
