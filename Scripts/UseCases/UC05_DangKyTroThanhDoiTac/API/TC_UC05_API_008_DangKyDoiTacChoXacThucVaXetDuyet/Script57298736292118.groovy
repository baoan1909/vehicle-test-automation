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
    Map created = f.registerPartner()
    assert created.data.accountStatus == 'PENDING' : 'Partner account must remain PENDING.'
    assert created.data.approvalStatus == 'PENDING' : 'Partner registration must await review.'
    assert created.data.nextAction == 'VERIFY_EMAIL' : 'Partner registration must require verification.'
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'system_admin', 'GET', '/iam/partner-registrations/' + created.data.approvalRequestId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/iam/partner-registrations/' + created.data.approvalRequestId)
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
    Map request = _native3.body.data?.asType(Map)
    def _native5 = !(!(request.status == 'PENDING'))
    if (_native5) {
        _native5 = !(!(request.organizationCode == created.payload.organizationCode))
    }
    assert _native5 : 'Partner request must be persisted with the submitted organization.'
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'anonymous', 'POST', '/public/partner-registrations', created.payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/public/partner-registrations')
    def _native9 = NativeContext.original(_native8)
    WS.verifyResponseStatusCode(_native9, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native9, 'success', true)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    _native8.body.data
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
