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
// Hiển thị đủ trường đăng ký khách hàng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC01_UI_001_HienThiFormDangKy')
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
            String route = Support.expand('/register', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            long native_routeDeadline1 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline1) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline3 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text2 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text2.contains('Tạo tài khoản mới') && System.nanoTime() < native_textDeadline3) {
                WebUI.delay(0.25)
                native_text2 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Tạo tài khoản mới', false)
            assert native_text2.contains('Tạo tài khoản mới') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_HoTen'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_HoTen'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_TenDangNhap'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_TenDangNhap'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_Email'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_Email'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_MatKhau'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_MatKhau'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_XacNhanMatKhau'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_XacNhanMatKhau'))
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
