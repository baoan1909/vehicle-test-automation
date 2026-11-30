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
// Alias xe vào chuyển đúng màn hình vận hành
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC18_UI_002_ChuyenCheDoXeVao')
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
            def native_account242 = NativeContext.account('employee')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC18/admin_swipe_swipein/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC18/admin_swipe_swipein/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC18/admin_swipe_swipein/input_EmailDangNhap'), native_account242.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC18/admin_swipe_swipein/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC18/admin_swipe_swipein/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC18/admin_swipe_swipein/input_MatKhauDangNhap'), native_account242.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC18/admin_swipe_swipein/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC18/admin_swipe_swipein/btn_DangNhap'))
            boolean native_authenticated243 = false
            long native_loginDeadline244 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline244) {
                native_authenticated243 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated243) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated243 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/admin/swipe/swipein', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline245 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != Support.expand('/admin/swipe', context).toString() && System.nanoTime() < native_routeDeadline245) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == Support.expand('/admin/swipe', context).toString() : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline247 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text246 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text246.contains('Vận hành vào / ra bãi') && System.nanoTime() < native_textDeadline247) {
                WebUI.delay(0.25)
                native_text246 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Vận hành vào / ra bãi', false)
            assert native_text246.contains('Vận hành vào / ra bãi') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            long native_textDeadline249 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text248 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text248.contains('Check-in') && System.nanoTime() < native_textDeadline249) {
                WebUI.delay(0.25)
                native_text248 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Check-in', false)
            assert native_text248.contains('Check-in') : 'Nội dung phải thực sự hiển thị trên giao diện.'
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
