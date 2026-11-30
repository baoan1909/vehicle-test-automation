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
// Tìm vé không tồn tại trên UI
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC14_UI_003_TimVeKhongCo')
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
            def native_account181 = NativeContext.account('customer')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), native_account181.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), native_account181.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC14/customer_subscriptions/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC14/customer_subscriptions/btn_DangNhap'))
            boolean native_authenticated182 = false
            long native_loginDeadline183 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline183) {
                native_authenticated182 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated182) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated182 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/customer/subscriptions', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline184 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline184) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline186 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text185 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text185.contains('Lịch sử đăng ký') && System.nanoTime() < native_textDeadline186) {
                WebUI.delay(0.25)
                native_text185 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Lịch sử đăng ký', false)
            assert native_text185.contains('Lịch sử đăng ký') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/input_Tim_bien_so_hoac_ma_ve_3c338a'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_Tim_bien_so_hoac_ma_ve_3c338a'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_Tim_bien_so_hoac_ma_ve_3c338a'), 'qa_no_results_' + context.unique.toString())
            long native_textDeadline188 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text187 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text187.contains('Chưa có vé phù hợp với bộ lọc.') && System.nanoTime() < native_textDeadline188) {
                WebUI.delay(0.25)
                native_text187 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Chưa có vé phù hợp với bộ lọc.', false)
            assert native_text187.contains('Chưa có vé phù hợp với bộ lọc.') : 'Nội dung phải thực sự hiển thị trên giao diện.'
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
