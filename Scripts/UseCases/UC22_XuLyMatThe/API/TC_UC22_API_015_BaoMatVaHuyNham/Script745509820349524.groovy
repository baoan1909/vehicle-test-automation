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
    CustomKeywords.'qa.StepTrace.start'(1)
    String subId = Support.config().qaLostCardSubscriptionId?.toString()
    if (!(subId)) {
        throw new PreconditionMissing('A dedicated QA subscription with a paid physical card is required; local fee/hold prerequisites are not ready. Set qaLostCardSubscriptionId after preparing it.')
    }
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/access-control/subscriptions/' + subId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/access-control/subscriptions/' + subId)
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if (_native5.statusCode == 404) {
        throw new PreconditionMissing('The saved QA subscription is missing. Rebuild the dedicated fixture with Prepare-QaPrerequisites.ps1 -Fixture PhysicalCard.')
    }
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    def _native4 = _native3.body.data
    Map sub = _native4?.asType(Map)
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'customer', 'GET', '/people/customer-vehicles/' + sub.customerVehicleId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/people/customer-vehicles/' + sub.customerVehicleId)
    def _native10 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WS.verifyResponseStatusCode(_native10, 200)
    CustomKeywords.'qa.StepTrace.passed'(9)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(10)
        WS.verifyElementPropertyValue(_native10, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(10)
        CustomKeywords.'qa.StepTrace.start'(11)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(11)
    }
    if (200 == 401) {
        assert NativeContext.header(_native10, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native10, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(12)
    def _native9 = _native8.body.data
    Map car = _native9?.asType(Map)
    assert car.brand?.startsWith('QA Automation ') : 'Lost-card test accepts a QA-owned fixture only.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    if (!(sub.cardId)) {
        throw new PreconditionMissing('QA subscription does not have an issued physical card.')
    }
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    String reportsPath = '/access-control/lost-card-reports'
    Map withoutDocuments = ['subscriptionId' : subId, 'timeOfLost' : Instant.now().minusSeconds(60).toString(), 'reporterName' : 'QA Automation', 'reporterPhone' : '0900000001', 'note' : 'Synthetic QA missing-document check']
    def missingRequest = NativeContext.request(findTestObject('API/Shared/POST'), 'parking_manager', 'POST', reportsPath, withoutDocuments, null, [:])
    def missingResponse = WS.sendRequest(missingRequest)
    if (missingResponse.statusCode == 201) {
        def unexpected = NativeContext.data(missingResponse)?.lostCardReport?.lostCardReportId
        assert unexpected : 'Unexpected creation must return a QA report ID for cleanup.'
        Support.expect(Support.api('parking_manager', 'PATCH', reportsPath + '/' + unexpected + '/cancel', ['cancelReason' : 'QA cleanup after missing-document validation failure']), 200)
    }
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WS.verifyResponseStatusCode(missingResponse, 400)
    WS.verifyElementPropertyValue(missingResponse, 'success', false)
    assert Support.parse(missingResponse.responseBodyContent).message?.contains('CCCD/CMND') : 'Missing documents must be identified in the validation response.'
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    def _native11 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'parking_manager', 'POST', '/access-control/lost-card-reports', ['subscriptionId' : subId, 'timeOfLost' : Instant.now().minusSeconds(60).toString(), 'reporterName' : 'QA Automation', 'reporterPhone' : '0900000001', 'identifyCard' : '012345678901', 'note' : 'QA reported by mistake; cancel in finally.'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    def _native12 = WS.sendRequest(_native11)
    def _native13 = NativeContext.wrap(_native12, '/access-control/lost-card-reports')
    def _native15 = NativeContext.original(_native13)
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    WS.verifyResponseStatusCode(_native15, 201)
    CustomKeywords.'qa.StepTrace.passed'(18)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(19)
        WS.verifyElementPropertyValue(_native15, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(19)
        CustomKeywords.'qa.StepTrace.start'(20)
        assert _native13.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(20)
    }
    if (201 == 401) {
        assert NativeContext.header(_native15, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native15, 'success', false)
        assert _native13.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(21)
    def _native14 = _native13.body.data
    Map report = _native14?.lostCardReport?.asType(Map)
    String id = report?.lostCardReportId
    boolean cancelledReport = false
    CustomKeywords.'qa.StepTrace.passed'(21)
    try {
        CustomKeywords.'qa.StepTrace.start'(22)
        def _native16 = !(!(id))
        if (_native16) {
            _native16 = !(!(report.status == 'OPEN'))
        }
        assert _native16 : 'Lost report must be recorded for the QA card.'
        CustomKeywords.'qa.StepTrace.passed'(22)
            CustomKeywords.'qa.StepTrace.start'(23)
        def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'parking_manager', 'PATCH', '/access-control/lost-card-reports/' + id + '/cancel', ['cancelReason' : 'QA found card; revert isolated report'], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(23)
        CustomKeywords.'qa.StepTrace.start'(24)
        def _native18 = WS.sendRequest(_native17)
        def _native19 = NativeContext.wrap(_native18, '/access-control/lost-card-reports/' + id + '/cancel')
        def _native21 = NativeContext.original(_native19)
        CustomKeywords.'qa.StepTrace.passed'(24)
        CustomKeywords.'qa.StepTrace.start'(25)
        WS.verifyResponseStatusCode(_native21, 200)
        CustomKeywords.'qa.StepTrace.passed'(25)
        CustomKeywords.'qa.StepTrace.start'(26)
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
        CustomKeywords.'qa.StepTrace.passed'(26)
        CustomKeywords.'qa.StepTrace.start'(27)
        WS.verifyElementPropertyValue(_native21, 'data.lostCardReport.status', 'CANCELLED')
        cancelledReport = true
        CustomKeywords.'qa.StepTrace.passed'(27)
    }
    catch (Throwable stepProblem) { qa.StepTrace.failed(nativeState, stepProblem); throw stepProblem } finally {
        // Cleanup is unconditional; a failure must retain its original assertion.
        if (id && !cancelledReport) {
            Map cleanup = Support.api('parking_manager','PATCH','/access-control/lost-card-reports/'+id+'/cancel',[cancelReason:'QA setup cleanup after failure'])
            if (cleanup.status != 200) fixtures.cleanupFailures.add('lostCardReport: HTTP '+cleanup.status)
        }
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
