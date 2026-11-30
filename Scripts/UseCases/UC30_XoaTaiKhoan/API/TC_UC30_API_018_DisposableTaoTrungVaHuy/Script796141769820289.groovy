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
    String role = LastUseCaseScenarios.disposableRole()
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), role, 'GET', '/iam/account-deletion-requests/impact', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/account-deletion-requests/impact')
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
    String path = '/iam/account-deletion-requests'
    String pinnedAccountId = LastUseCaseScenarios.accountId(role)
    def _native12 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), role, 'POST', path, ['confirmOrganizationClosure' : false, 'confirmActiveSubscriptionTerminationWithoutRefund' : false], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native13 = WS.sendRequest(_native12)
    def _native14 = NativeContext.wrap(_native13, path)
    def _native16 = NativeContext.original(_native14)
    WS.verifyResponseStatusCode(_native16, 201)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        WS.verifyElementPropertyValue(_native16, 'success', true)
        assert _native14.body.timestamp : 'Successful response must have timestamp.'
    }
    if (201 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native16, 'success', false)
        assert _native14.body.message : 'Error response must have message.'
    }
    def _native15 = _native14.body.data
    Map created = _native15?.asType(Map)
    File checkpoint = new File(Support.projectDir(), '.local/uc21-30-deletion-restore.json')
    try {
        checkpoint.setText(Support.JSON.toJson(['role' : role, 'accountId' : pinnedAccountId, 'requestId' : created.requestId]), 'UTF-8')
        def _native17 = !(!(created.status == 'GRACE_PERIOD'))
        if (_native17) {
            _native17 = !(!(created.cancellable == true))
        }
        assert _native17 : 'Disposable deletion must be cancellable during grace period.'
        def _native18 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), role, 'POST', path, ['confirmOrganizationClosure' : false, 'confirmActiveSubscriptionTerminationWithoutRefund' : false], null, [:])
        'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
        def _native19 = WS.sendRequest(_native18)
        def _native20 = NativeContext.wrap(_native19, path)
        def _native21 = NativeContext.original(_native20)
        WS.verifyResponseStatusCode(_native21, 409)
        if (409 >= 200 && 409 < 300 && 409 != 204) {
            WS.verifyElementPropertyValue(_native21, 'success', true)
            assert _native20.body.timestamp : 'Successful response must have timestamp.'
        }
        if (409 == 401) {
            assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
        } else if (409 >= 400) {
            WS.verifyElementPropertyValue(_native21, 'success', false)
            assert _native20.body.message : 'Error response must have message.'
        }
        _native20.body.data
    }
    finally {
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
