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
// Trang vé hiển thị thông tin và lịch sử cho gia hạn
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC16_UI_001_ThongTinThoiHanVe')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    for (int nativeAttempt = 1; nativeAttempt <= 1; nativeAttempt++) {
        boolean nativeBrowserOpened = false
        try {
            CustomKeywords.'qa.StepTrace.start'(1)
            NativeContext.frontend(spec.id.toString())
            CustomKeywords.'qa.StepTrace.passed'(1)
            CustomKeywords.'qa.StepTrace.start'(2)
            NativeContext.configureDriver()
            WebUI.openBrowser('')
            nativeBrowserOpened = true
            CustomKeywords.'qa.StepTrace.passed'(2)
            CustomKeywords.'qa.StepTrace.start'(3)
            def native_account205 = NativeContext.account('customer')
            CustomKeywords.'qa.StepTrace.passed'(3)
            CustomKeywords.'qa.StepTrace.start'(4)
            WebUI.navigateToUrl(Support.web() + '/login')
            CustomKeywords.'qa.StepTrace.passed'(4)
            CustomKeywords.'qa.StepTrace.start'(5)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_EmailDangNhap'), native_account205.username.toString())
            CustomKeywords.'qa.StepTrace.passed'(5)
            CustomKeywords.'qa.StepTrace.start'(6)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC16/customer_subscriptions/input_MatKhauDangNhap'), native_account205.password.toString())
            CustomKeywords.'qa.StepTrace.passed'(6)
            CustomKeywords.'qa.StepTrace.start'(7)
            WebUI.waitForElementClickable(findTestObject('WebUI/UC16/customer_subscriptions/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC16/customer_subscriptions/btn_DangNhap'))
            CustomKeywords.'qa.StepTrace.passed'(7)
            CustomKeywords.'qa.StepTrace.start'(8)
            boolean native_authenticated206 = false
            long native_loginDeadline207 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline207) {
                native_authenticated206 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated206) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated206 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            CustomKeywords.'qa.StepTrace.passed'(8)
            CustomKeywords.'qa.StepTrace.start'(9)
            String route = Support.expand('/customer/subscriptions', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            CustomKeywords.'qa.StepTrace.passed'(9)
            CustomKeywords.'qa.StepTrace.start'(10)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            CustomKeywords.'qa.StepTrace.passed'(10)
            CustomKeywords.'qa.StepTrace.start'(11)
            long native_routeDeadline208 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline208) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            CustomKeywords.'qa.StepTrace.passed'(11)
            CustomKeywords.'qa.StepTrace.start'(12)
            long native_textDeadline210 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text209 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text209.contains('Vé tháng của tôi') && System.nanoTime() < native_textDeadline210) {
                WebUI.delay(0.25)
                native_text209 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Vé tháng của tôi', false)
            assert native_text209.contains('Vé tháng của tôi') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(12)
            CustomKeywords.'qa.StepTrace.start'(13)
            long native_textDeadline212 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text211 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text211.contains('Lịch sử đăng ký') && System.nanoTime() < native_textDeadline212) {
                WebUI.delay(0.25)
                native_text211 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Lịch sử đăng ký', false)
            assert native_text211.contains('Lịch sử đăng ký') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(13)
            break
        } catch (Throwable attemptFailure) {
            qa.StepTrace.failed(nativeState, attemptFailure)
            NativeContext.attempt(nativeState, nativeAttempt, attemptFailure)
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
