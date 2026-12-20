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
// Tạo đối tác PENDING và kiểm tra request đã được lưu
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC05_API_008_DangKyDoiTacChoXacThucVaXetDuyet')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map created = f.registerPartner()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    assert created.data.accountStatus == 'PENDING' : 'Partner account must remain PENDING.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    assert created.data.approvalStatus == 'PENDING' : 'Partner registration must await review.'
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    assert created.data.nextAction == 'VERIFY_EMAIL' : 'Partner registration must require verification.'
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/iam/partner-registrations/' + created.data.approvalRequestId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/partner-registrations/' + created.data.approvalRequestId)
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
    Map request = _native3.body.data?.asType(Map)
    def _native5 = !(!(request.status == 'PENDING'))
    if (_native5) {
        _native5 = !(!(request.organizationCode == created.payload.organizationCode))
    }
    assert _native5 : 'Partner request must be persisted with the submitted organization.'
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'anonymous', 'POST', '/public/partner-registrations', created.payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/public/partner-registrations')
    def _native9 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WS.verifyResponseStatusCode(_native9, 409)
    CustomKeywords.'qa.StepTrace.passed'(13)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(14)
        WS.verifyElementPropertyValue(_native9, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(14)
        CustomKeywords.'qa.StepTrace.start'(15)
        assert _native8.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(15)
    }
    CustomKeywords.'qa.StepTrace.start'(16)
    _native8.body.data
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    String registrationPath = '/public/partner-registrations'
    Map duplicateUsername = f.partnerPayload()
    duplicateUsername.username = created.payload.username
    def duplicateUsernameRequest = NativeContext.request(findTestObject('API/Shared/POST'), 'anonymous', 'POST', registrationPath, duplicateUsername, null, [:])
    def duplicateUsernameResponse = WS.sendRequest(duplicateUsernameRequest)
    if (duplicateUsernameResponse.statusCode == 201) {
        Map unexpected = NativeContext.data(duplicateUsernameResponse)
        f.track('account', unexpected.accountId, 'system_admin')
        f.track('partner', unexpected.approvalRequestId, 'system_admin')
    }
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    WS.verifyResponseStatusCode(duplicateUsernameResponse, 409)
    WS.verifyElementPropertyValue(duplicateUsernameResponse, 'message', 'Tên đăng nhập đã tồn tại.')
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    Map duplicateOrganization = f.partnerPayload()
    duplicateOrganization.organizationCode = created.payload.organizationCode
    def duplicateOrganizationRequest = NativeContext.request(findTestObject('API/Shared/POST'), 'anonymous', 'POST', registrationPath, duplicateOrganization, null, [:])
    def duplicateOrganizationResponse = WS.sendRequest(duplicateOrganizationRequest)
    if (duplicateOrganizationResponse.statusCode == 201) {
        Map unexpected = NativeContext.data(duplicateOrganizationResponse)
        f.track('account', unexpected.accountId, 'system_admin')
        f.track('partner', unexpected.approvalRequestId, 'system_admin')
    }
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    WS.verifyResponseStatusCode(duplicateOrganizationResponse, 409)
    WS.verifyElementPropertyValue(duplicateOrganizationResponse, 'message', 'A partner registration with this organization code is already pending')
    CustomKeywords.'qa.StepTrace.passed'(20)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
