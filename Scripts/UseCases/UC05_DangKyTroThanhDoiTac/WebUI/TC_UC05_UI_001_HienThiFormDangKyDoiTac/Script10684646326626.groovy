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
// Hiển thị trường tài khoản và thông tin tổ chức
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC05_UI_001_HienThiFormDangKyDoiTac')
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
            long native_routeDeadline57 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline57) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            long native_textDeadline59 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text58 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text58.contains('Đăng ký tài khoản đối tác') && System.nanoTime() < native_textDeadline59) {
                WebUI.delay(0.25)
                native_text58 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Đăng ký tài khoản đối tác', false)
            assert native_text58.contains('Đăng ký tài khoản đối tác') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'))
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'))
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
