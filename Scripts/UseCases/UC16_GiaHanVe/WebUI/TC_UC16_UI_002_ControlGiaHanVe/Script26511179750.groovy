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
// Vé QA ACTIVE mở được form gia hạn
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC16_UI_002_ControlGiaHanVe')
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
            def qaSubscription
            try { qaSubscription = UseCaseScenarios.activeOwnedSubscription() } catch (Throwable missingFixture) { String fixtureDetail = missingFixture.message; if (!fixtureDetail) { fixtureDetail = missingFixture.class.simpleName }; throw new PreconditionMissing('ACTIVE QA subscription is unavailable: ' + Support.redact(fixtureDetail)) }
            if (nativeAttempt > 1) { NativeContext.frontend(spec.id.toString()) }
            def native_account213 = NativeContext.account('customer')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), native_account213.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), native_account213.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC16/customer_subscriptions/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC16/customer_subscriptions/btn_DangNhap'))
            boolean native_authenticated214 = false
            long native_loginDeadline215 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline215) {
                native_authenticated214 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated214) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated214 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/customer/subscriptions', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline216 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline216) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline218 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text217 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text217.contains('Vé tháng của tôi') && System.nanoTime() < native_textDeadline218) {
                WebUI.delay(0.25)
                native_text217 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Vé tháng của tôi', false)
            assert native_text217.contains('Vé tháng của tôi') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 1, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            String native_qaPlate219 = qaSubscription.vehicle.data.licensePlate.toString().replaceAll('[^A-Za-z0-9]', '').toUpperCase(Locale.ROOT)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/input_Tim_bien_so_ma_ve_995238'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_Tim_bien_so_ma_ve_995238'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_Tim_bien_so_ma_ve_995238'), qaSubscription.vehicle.data.licensePlate.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC16/customer_subscriptions/card_VeQA', ['plate':native_qaPlate219]), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC16/customer_subscriptions/card_VeQA', ['plate':native_qaPlate219]))
            WebUI.waitForElementClickable(findTestObject('WebUI/UC16/customer_subscriptions/element_Thong_tin_ve_thang_558516'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC16/customer_subscriptions/element_Thong_tin_ve_thang_558516'))
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 1, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            WebUI.waitForElementClickable(findTestObject('WebUI/UC16/customer_subscriptions/btn_GiaHanVe'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC16/customer_subscriptions/btn_GiaHanVe'))
            long native_textDeadline221 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text220 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text220.contains('Gia hạn vé đăng ký') && System.nanoTime() < native_textDeadline221) {
                WebUI.delay(0.25)
                native_text220 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Gia hạn vé đăng ký', false)
            assert native_text220.contains('Gia hạn vé đăng ký') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/button_Loai_ve_gia_han_7cb5ad'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/button_Loai_ve_gia_han_7cb5ad'))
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
