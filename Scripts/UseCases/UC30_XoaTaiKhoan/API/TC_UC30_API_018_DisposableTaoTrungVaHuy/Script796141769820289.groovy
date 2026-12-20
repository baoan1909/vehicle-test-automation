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
// Chỉ account QA disposable được tạo yêu cầu xóa rồi hủy trước purge
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC30_API_018_DisposableTaoTrungVaHuy')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
String method = spec.workflow.toString()
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    String role = LastUseCaseScenarios.disposableRole()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), role, 'GET', '/iam/account-deletion-requests/impact', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/account-deletion-requests/impact')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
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
    Map impact = _native4?.asType(Map)
    def _native6 = !(!(impact.accountBlockers))
    if (!(_native6)) {
        _native6 = !(!(impact.organizationBlockers))
    }
    def _native7 = !(!(_native6))
    if (!(_native7)) {
        _native7 = !(!(impact.affectedOrganizationCount != 0))
    }
    def _native11 = !(!(_native7))
    if (!(_native11)) {
        def _native9 = impact.automaticActions
        def _native10 = null
        if (_native9) {
            _native10 = _native9
        } else {
            _native10 = []
        }
        _native11 = !(!(_native10?.asType(List).any({ def it ->
    def _native8 = !(!(it.code?.toString()?.contains('SUBSCRIPTION')))
        if (!(_native8)) {
            _native8 = !(!(it.code?.toString()?.contains('SESSION')))
        }
        _native8
        })))
    }
    if (_native11) {
        throw new PreconditionMissing('Disposable account has linked obligations; this test only accepts an empty isolated account.')
    }
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    String path = '/iam/account-deletion-requests'
    String pinnedAccountId = LastUseCaseScenarios.accountId(role)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native12 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), role, 'POST', path, ['confirmOrganizationClosure' : false, 'confirmActiveSubscriptionTerminationWithoutRefund' : false], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    def _native13 = WS.sendRequest(_native12)
    def _native14 = NativeContext.wrap(_native13, path)
    def _native16 = NativeContext.original(_native14)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WS.verifyResponseStatusCode(_native16, 201)
    CustomKeywords.'qa.StepTrace.passed'(11)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(12)
        WS.verifyElementPropertyValue(_native16, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(12)
        CustomKeywords.'qa.StepTrace.start'(13)
        assert _native14.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(13)
    }
    if (201 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native16, 'success', false)
        assert _native14.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native15 = _native14.body.data
    Map created = _native15?.asType(Map)
    File checkpoint = new File(Support.projectDir(), '.local/uc21-30-deletion-restore.json')
    CustomKeywords.'qa.StepTrace.passed'(14)
    try {
        CustomKeywords.'qa.StepTrace.start'(15)
        checkpoint.setText(Support.JSON.toJson(['role' : role, 'accountId' : pinnedAccountId, 'requestId' : created.requestId]), 'UTF-8')
        def _native17 = !(!(created.status == 'GRACE_PERIOD'))
        if (_native17) {
            _native17 = !(!(created.cancellable == true))
        }
        assert _native17 : 'Disposable deletion must be cancellable during grace period.'
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        def _native18 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), role, 'POST', path, ['confirmOrganizationClosure' : false, 'confirmActiveSubscriptionTerminationWithoutRefund' : false], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        CustomKeywords.'qa.StepTrace.passed'(16)
        CustomKeywords.'qa.StepTrace.start'(17)
        def _native19 = WS.sendRequest(_native18)
        def _native20 = NativeContext.wrap(_native19, path)
        def _native21 = NativeContext.original(_native20)
        CustomKeywords.'qa.StepTrace.passed'(17)
        // EffectiveAccountAccessPolicy grants pending-deletion accounts READ/CANCEL only.
        CustomKeywords.'qa.StepTrace.start'(18)
        WS.verifyResponseStatusCode(_native21, 403)
        CustomKeywords.'qa.StepTrace.passed'(18)
        if (403 >= 200 && 403 < 300 && 403 != 204) {
            WS.verifyElementPropertyValue(_native21, 'success', true)
            assert _native20.body.timestamp : 'Successful response must have timestamp.'
        }
        if (403 == 401) {
            assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (403 >= 400) {
            CustomKeywords.'qa.StepTrace.start'(19)
            WS.verifyElementPropertyValue(_native21, 'success', false)
            CustomKeywords.'qa.StepTrace.passed'(19)
            CustomKeywords.'qa.StepTrace.start'(20)
            assert _native20.body.message : 'Error response must have message.'
            CustomKeywords.'qa.StepTrace.passed'(20)
        }
        CustomKeywords.'qa.StepTrace.start'(21)
        _native20.body.data
        CustomKeywords.'qa.StepTrace.passed'(21)
    }
    catch (Throwable stepProblem) { qa.StepTrace.failed(nativeState, stepProblem); throw stepProblem } finally {
        def _native22 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), role, 'DELETE', path + '/current', ['reason' : 'QA cancelled before irreversible deletion'], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native23 = WS.sendRequest(_native22)
        def _native24 = NativeContext.wrap(_native23, path + '/current')
        def _native26 = NativeContext.original(_native24)
        WS.verifyResponseStatusCode(_native26, 200)
        if (200 >= 200 && 200 < 300 && 200 != 204) {
            WS.verifyElementPropertyValue(_native26, 'success', true)
            assert _native24.body.timestamp : 'Successful response must have timestamp.'
        }
        if (200 == 401) {
            assert NativeContext.header(_native26, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (200 >= 400) {
            WS.verifyElementPropertyValue(_native26, 'success', false)
            assert _native24.body.message : 'Error response must have message.'
        }
        def _native25 = _native24.body.data
        Map cancelled = _native25?.asType(Map)
        assert cancelled.status == 'CANCELLED' : 'Disposable deletion request must be cancelled before teardown completes.'
        checkpoint.setText('{}', 'UTF-8')
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
