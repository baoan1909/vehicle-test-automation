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
// Hiển thị control đăng ký vé theo bãi, xe và loại vé
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC14_UI_002_FormDangKyVe')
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
            def native_account175 = NativeContext.account('customer')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_EmailDangNhap'), native_account175.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC14/customer_subscriptions/input_MatKhauDangNhap'), native_account175.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC14/customer_subscriptions/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC14/customer_subscriptions/btn_DangNhap'))
            boolean native_authenticated176 = false
            long native_loginDeadline177 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline177) {
                native_authenticated176 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated176) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated176 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/customer/subscriptions', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline178 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline178) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline180 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text179 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text179.contains('Vé tháng của tôi') && System.nanoTime() < native_textDeadline180) {
                WebUI.delay(0.25)
                native_text179 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Vé tháng của tôi', false)
            assert native_text179.contains('Vé tháng của tôi') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 1, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            WebUI.waitForElementClickable(findTestObject('WebUI/UC14/customer_subscriptions/button_button_data_user_guide_anchor_CUSTOMER_SUBSCR_850893'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC14/customer_subscriptions/button_button_data_user_guide_anchor_CUSTOMER_SUBSCR_850893'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_bai_xe_90a356'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_bai_xe_90a356'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_xe_ang_ky_ve_010cb6'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_xe_ang_ky_ve_010cb6'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_loai_ve_e0f97e'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC14/customer_subscriptions/button_Chon_loai_ve_e0f97e'))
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
