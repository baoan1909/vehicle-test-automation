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
// Parking Manager mở cấu trúc bãi xe được phân công
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC07_UI_002_MoCauTrucBaiXe')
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
            def native_account84 = NativeContext.account('parking_manager')
            CustomKeywords.'qa.StepTrace.passed'(3)
            CustomKeywords.'qa.StepTrace.start'(4)
            WebUI.navigateToUrl(Support.web() + '/login')
            CustomKeywords.'qa.StepTrace.passed'(4)
            CustomKeywords.'qa.StepTrace.start'(5)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC07/admin_parking_structure/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC07/admin_parking_structure/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC07/admin_parking_structure/input_EmailDangNhap'), native_account84.username.toString())
            CustomKeywords.'qa.StepTrace.passed'(5)
            CustomKeywords.'qa.StepTrace.start'(6)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC07/admin_parking_structure/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC07/admin_parking_structure/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC07/admin_parking_structure/input_MatKhauDangNhap'), native_account84.password.toString())
            CustomKeywords.'qa.StepTrace.passed'(6)
            CustomKeywords.'qa.StepTrace.start'(7)
            WebUI.waitForElementClickable(findTestObject('WebUI/UC07/admin_parking_structure/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC07/admin_parking_structure/btn_DangNhap'))
            CustomKeywords.'qa.StepTrace.passed'(7)
            CustomKeywords.'qa.StepTrace.start'(8)
            boolean native_authenticated85 = false
            long native_loginDeadline86 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline86) {
                native_authenticated85 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated85) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated85 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            CustomKeywords.'qa.StepTrace.passed'(8)
            CustomKeywords.'qa.StepTrace.start'(9)
            String route = Support.expand('/admin/parking-structure', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            CustomKeywords.'qa.StepTrace.passed'(9)
            CustomKeywords.'qa.StepTrace.start'(10)
            long native_routeDeadline87 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline87) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            CustomKeywords.'qa.StepTrace.passed'(10)
            CustomKeywords.'qa.StepTrace.start'(11)
            long native_textDeadline89 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text88 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text88.contains('Cấu trúc bãi xe') && System.nanoTime() < native_textDeadline89) {
                WebUI.delay(0.25)
                native_text88 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Cấu trúc bãi xe', false)
            assert native_text88.contains('Cấu trúc bãi xe') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(11)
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
