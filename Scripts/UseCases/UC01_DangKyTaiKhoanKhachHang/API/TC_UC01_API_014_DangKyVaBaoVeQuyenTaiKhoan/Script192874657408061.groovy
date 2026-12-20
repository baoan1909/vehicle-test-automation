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
    CustomKeywords.'qa.StepTrace.start'(1)
    Map created = f.registerCustomer(['roleCode' : 'SYSTEM_ADMIN', 'status' : 'ACTIVE', 'emailVerified' : true])
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    assert created.data.nextAction == 'VERIFY_EMAIL' : 'New customer must require email verification.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    assert created.data.accountStatus == 'PENDING' : 'New customer must remain PENDING.'
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    assert created.data.onboardingRequired == true : 'New customer must require onboarding.'
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/iam/accounts/provisioned/' + created.data.accountId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/accounts/provisioned/' + created.data.accountId)
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WS.verifyResponseStatusCode(_native4, 200)
    CustomKeywords.'qa.StepTrace.passed'(7)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(8)
        WS.verifyElementPropertyValue(_native4, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(8)
        CustomKeywords.'qa.StepTrace.start'(9)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(9)
    }
    if (200 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(10)
    Map stored = _native3.body.data?.asType(Map)
    assert stored.role.roleCode == 'CUSTOMER' : 'Registration must ignore role mass assignment.'
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    assert stored.account.accountStatus == 'PENDING' : 'Registration must ignore status mass assignment.'
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    Map duplicate = new LinkedHashMap(created.payload)
    duplicate.email = Support.unique().toLowerCase(Locale.ROOT) + '@example.invalid'
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'anonymous', 'POST', '/public/auth/register', duplicate, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/public/auth/register')
    def _native8 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WS.verifyResponseStatusCode(_native8, 409)
    CustomKeywords.'qa.StepTrace.passed'(14)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(15)
        WS.verifyElementPropertyValue(_native8, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(15)
        CustomKeywords.'qa.StepTrace.start'(16)
        assert _native7.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(16)
    }
    CustomKeywords.'qa.StepTrace.start'(17)
    _native7.body.data
    CustomKeywords.'qa.StepTrace.passed'(17)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
