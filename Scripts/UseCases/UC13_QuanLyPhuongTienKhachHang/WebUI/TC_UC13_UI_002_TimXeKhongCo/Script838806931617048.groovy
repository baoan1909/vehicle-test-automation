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
// Lọc xe không tồn tại bằng UI
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC13_UI_002_TimXeKhongCo')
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
            def native_account151 = NativeContext.account('customer')
            WebUI.navigateToUrl(Support.web() + '/login')
            WebUI.waitForElementVisible(findTestObject('WebUI/UC13/customer_vehicles/input_EmailDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_EmailDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_EmailDangNhap'), native_account151.username.toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC13/customer_vehicles/input_MatKhauDangNhap'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_MatKhauDangNhap'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_MatKhauDangNhap'), native_account151.password.toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC13/customer_vehicles/btn_DangNhap'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC13/customer_vehicles/btn_DangNhap'))
            boolean native_authenticated152 = false
            long native_loginDeadline153 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (System.nanoTime() < native_loginDeadline153) {
                native_authenticated152 = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
                if (native_authenticated152) { break }
                WebUI.delay(0.5)
            }
            assert native_authenticated152 : 'Đăng nhập phải quay về phiên ứng dụng có OIDC user đúng hạn.'
            String route = Support.expand('/customer/vehicles', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline154 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline154) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline156 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text155 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text155.contains('Xe của tôi') && System.nanoTime() < native_textDeadline156) {
                WebUI.delay(0.25)
                native_text155 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Xe của tôi', false)
            assert native_text155.contains('Xe của tôi') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC13/customer_vehicles/input_Tim_bien_so_hang_xe_mau_xe_0c24ff'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_Tim_bien_so_hang_xe_mau_xe_0c24ff'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC13/customer_vehicles/input_Tim_bien_so_hang_xe_mau_xe_0c24ff'), 'qa_no_results_' + context.unique.toString())
            long native_textDeadline158 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text157 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text157.contains('Chưa có xe phù hợp với bộ lọc.') && System.nanoTime() < native_textDeadline158) {
                WebUI.delay(0.25)
                native_text157 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Chưa có xe phù hợp với bộ lọc.', false)
            assert native_text157.contains('Chưa có xe phù hợp với bộ lọc.') : 'Nội dung phải thực sự hiển thị trên giao diện.'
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
