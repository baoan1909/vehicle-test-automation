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
// Đăng ký đối tác yêu cầu đồng ý điều khoản
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC05_UI_003_ChuaDongYDieuKhoanDoiTac')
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
            String route = Support.expand('/become-a-partner', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            long native_routeDeadline64 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline64) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'), Support.expand('Automation Tester', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'), Support.expand('qa${unique}', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'), Support.expand('qa${unique}@example.invalid', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'), Support.expand('Qa!7${uuid}', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'), Support.expand('Qa!7${uuid}', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'), Support.expand('0912345678', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'), Support.expand('${unique}', context).toString())
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'), Support.timeout())
            'Chọn toàn bộ giá trị cũ và nhập dữ liệu, giữ sự kiện bàn phím của form React'
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'), Keys.chord(Keys.CONTROL, 'a'))
            WebUI.sendKeys(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'), Support.expand('QA Organization', context).toString())
            WebUI.waitForElementClickable(findTestObject('WebUI/UC05/become_a_partner/btn_GuiForm'), Support.timeout())
            WebUI.click(findTestObject('WebUI/UC05/become_a_partner/btn_GuiForm'))
            long native_textDeadline66 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text65 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text65.contains('Vui lòng đồng ý Điều khoản sử dụng và Chính sách bảo mật.') && System.nanoTime() < native_textDeadline66) {
                WebUI.delay(0.25)
                native_text65 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Vui lòng đồng ý Điều khoản sử dụng và Chính sách bảo mật.', false)
            assert native_text65.contains('Vui lòng đồng ý Điều khoản sử dụng và Chính sách bảo mật.') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            long native_routeDeadline67 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline67) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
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
