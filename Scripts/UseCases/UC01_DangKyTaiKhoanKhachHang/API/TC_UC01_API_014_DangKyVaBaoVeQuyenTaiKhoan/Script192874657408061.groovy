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
// Tạo khách hàng PENDING, yêu cầu xác thực, chống gán quyền và phát hiện username trùng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC01_API_014_DangKyVaBaoVeQuyenTaiKhoan')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map created = f.registerCustomer(['roleCode' : 'SYSTEM_ADMIN', 'status' : 'ACTIVE', 'emailVerified' : true])
    assert created.data.nextAction == 'VERIFY_EMAIL' : 'New customer must require email verification.'
    assert created.data.accountStatus == 'PENDING' : 'New customer must remain PENDING.'
    assert created.data.onboardingRequired == true : 'New customer must require onboarding.'
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/iam/accounts/provisioned/' + created.data.accountId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/accounts/provisioned/' + created.data.accountId)
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    Map stored = _native3.body.data?.asType(Map)
    assert stored.role.roleCode == 'CUSTOMER' : 'Registration must ignore role mass assignment.'
    assert stored.account.accountStatus == 'PENDING' : 'Registration must ignore status mass assignment.'
    Map duplicate = new LinkedHashMap(created.payload)
    duplicate.email = Support.unique().toLowerCase(Locale.ROOT) + '@example.invalid'
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'anonymous', 'POST', '/public/auth/register', duplicate, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/public/auth/register')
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
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
