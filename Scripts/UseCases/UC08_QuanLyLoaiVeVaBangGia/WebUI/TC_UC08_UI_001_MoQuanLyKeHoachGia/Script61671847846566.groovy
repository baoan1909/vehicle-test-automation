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
// Partner Admin mở quản lý kế hoạch giá
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC08_UI_001_MoQuanLyKeHoachGia')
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
            def native_account90 = NativeContext.account('partner_admin')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC08/admin_price_plans/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC08/admin_price_plans/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC08/admin_price_plans/input_EmailDangNhap'), native_account90.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC08/admin_price_plans/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC08/admin_price_plans/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC08/admin_price_plans/input_MatKhauDangNhap'), native_account90.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC08/admin_price_plans/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC08/admin_price_plans/btn_DangNhap'))
            boolean native_authenticated91 = false
            long native_loginDeadline92 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline92) {
                native_authenticated91 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated91) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated91 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/admin/price-plans', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            long native_routeDeadline93 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline93) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline95 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text94 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text94.contains('Kế hoạch giá') && System.nanoTime() < native_textDeadline95) {
                WebUI.delay(0.25)
                native_text94 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Kế hoạch giá', false)
            assert native_text94.contains('Kế hoạch giá') : 'Nội dung phải thực sự hiển thị trên giao diện.'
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
