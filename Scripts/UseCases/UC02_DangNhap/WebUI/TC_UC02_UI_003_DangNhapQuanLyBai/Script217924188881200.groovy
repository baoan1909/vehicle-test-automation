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
// Đăng nhập giao diện và xác nhận phiên parking_manager
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC02_UI_003_DangNhapQuanLyBai')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    for (int nativeAttempt = 1; nativeAttempt <= 2; nativeAttempt++) {
        boolean nativeBrowserOpened = false
        try {
            NativeContext.frontend(spec.id.toString())
            NativeContext.configureDriver()
            WebUI.openBrowser('')
            nativeBrowserOpened = true
            if (nativeAttempt > 1) { NativeContext.frontend(spec.id.toString()) }
            def native_account26 = NativeContext.account('parking_manager')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), native_account26.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), native_account26.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC02/login/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
            boolean native_authenticated27 = false
            long native_loginDeadline28 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline28) {
                native_authenticated27 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated27) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated27 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            assert new URI(WebUI.getUrl()).path.startsWith('/admin/') : 'Vai trò phải vào đúng portal.'
            String sessionToken = NativeContext.browserToken()
            assert sessionToken : 'Phiên UI phải có access token.'
            def identityRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'anonymous', 'GET', '/iam/accounts/current-access', null, sessionToken)
            def identityResponse = WS.sendRequest(identityRequest)
            WS.verifyResponseStatusCode(identityResponse, 200)
            WS.verifyElementPropertyValue(identityResponse, 'success', true)
            assert Support.parse(identityResponse.responseBodyContent).timestamp : 'Envelope phải có timestamp.'
            WS.verifyElementPropertyValue(identityResponse, 'data.roleCode', 'PARKING_MANAGER')
            WS.verifyElementPropertyValue(identityResponse, 'data.accessState', 'ACTIVE')
            break
        } catch (Throwable attemptFailure) {
            NativeContext.attempt(nativeState, nativeAttempt, attemptFailure)
            if (nativeAttempt == 1 && !FrontendRecovery.healthy()) {
                NativeContext.frontend(spec.id.toString())
                continue
            }
            throw attemptFailure
        } finally {
            if (nativeBrowserOpened) { WebUI.closeBrowser() }
        }
    }
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
