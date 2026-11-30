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
// Bán kính sai được báo ngay trên UI
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC12_UI_002_BanKinhKhongHopLe')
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
            String route = Support.expand('/parking-lots/nearby', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            long native_routeDeadline137 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline137) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline139 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text138 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text138.contains('Tìm bãi xe gần bạn trong vài giây') && System.nanoTime() < native_textDeadline139) {
                WebUI.delay(0.25)
                native_text138 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Tìm bãi xe gần bạn trong vài giây', false)
            assert native_text138.contains('Tìm bãi xe gần bạn trong vài giây') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 1, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            WebUI.waitForElementVisible(findTestObject('WebUI/UC12/parking_lots_nearby/element_Nhap_ban_kinh_tim_kiem_ebf1fa'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC12/parking_lots_nearby/element_Nhap_ban_kinh_tim_kiem_ebf1fa'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC12/parking_lots_nearby/element_Nhap_ban_kinh_tim_kiem_ebf1fa'), Support.expand('0', context).toString())
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 1, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            WebUI.waitForElementClickable(findTestObject('WebUI/UC12/parking_lots_nearby/element_Nhap_ban_kinh_tim_kiem_5e0d71'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC12/parking_lots_nearby/element_Nhap_ban_kinh_tim_kiem_5e0d71'))
            long native_textDeadline141 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text140 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text140.contains('Nhập bán kính là số nguyên từ 1 đến 50 km.') && System.nanoTime() < native_textDeadline141) {
                WebUI.delay(0.25)
                native_text140 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Nhập bán kính là số nguyên từ 1 đến 50 km.', false)
            assert native_text140.contains('Nhập bán kính là số nguyên từ 1 đến 50 km.') : 'Nội dung phải thực sự hiển thị trên giao diện.'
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
