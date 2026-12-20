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
// Ghi nhận xe vào QA và chặn phiên đang mở trùng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC18_API_015_GhiNhanVaChanXeVaoTrung')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map context = UseCaseScenarios.admission(f)
    int duplicateStatus = context.request.spaceHoldId ? 201 : 409
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native1 = NativeContext.multipartRequest(findTestObject('API/Shared/' + 'POST'), UseCaseData.operatorRole(), '/parking/parking-sessions/check-in', context.request + ['note' : 'QA DUPLICATE ATTEMPT'], [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/parking/parking-sessions/check-in')
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native4, duplicateStatus)
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    boolean expectedSuccess = duplicateStatus < 400
    WS.verifyElementPropertyValue(_native4, 'success', expectedSuccess)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    if (expectedSuccess) {
        assert _native3.body.timestamp : 'Successful replay must have timestamp.'
    } else {
        assert _native3.body.message : 'Rejected duplicate must have an error message.'
    }
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    if (context.request.spaceHoldId) {
        Map replay = _native3.body.data
        def replayId = replay.parkingSessionId
        if (!replayId) {
            replayId = replay.parkingSession?.parkingSessionId
        }
        assert replayId == context.id : 'Replayed consumed hold must return the original session.'
        Map freshHold = context.request.findAll { key, value -> key != 'spaceHoldId' } + [requestId:Support.nonexistent()]
        def duplicateHoldRequest = NativeContext.request(findTestObject('API/Shared/POST'), UseCaseData.operatorRole(), 'POST', '/parking/parking-sessions/check-in/space-holds', freshHold, null, [:])
        def duplicateHoldResponse = WS.sendRequest(duplicateHoldRequest)
        WS.verifyResponseStatusCode(duplicateHoldResponse, 409)
        WS.verifyElementPropertyValue(duplicateHoldResponse, 'success', false)
    }
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/parking/parking-sessions/me?keyword=' + Support.encode(context.subscription.vehicle.data.licensePlate), null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/parking/parking-sessions/me?keyword=' + Support.encode(context.subscription.vehicle.data.licensePlate))
    def _native9 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WS.verifyResponseStatusCode(_native9, 200)
    CustomKeywords.'qa.StepTrace.passed'(9)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(10)
        WS.verifyElementPropertyValue(_native9, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(11)
    }
    if (200 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(12)
    def _native8 = _native7.body.data
    assert _native8 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    assert _native8.count({ def it ->
    it.status == 'OPEN'
    }) == 1 : 'Exactly one open session must exist.'
    CustomKeywords.'qa.StepTrace.passed'(13)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
