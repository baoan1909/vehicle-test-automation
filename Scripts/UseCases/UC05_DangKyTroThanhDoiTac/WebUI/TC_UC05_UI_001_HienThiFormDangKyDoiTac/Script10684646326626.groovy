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
            String route = Support.expand('/become-a-partner', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            CustomKeywords.'qa.StepTrace.passed'(3)
            CustomKeywords.'qa.StepTrace.start'(4)
            long native_routeDeadline57 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline57) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            CustomKeywords.'qa.StepTrace.passed'(4)
            CustomKeywords.'qa.StepTrace.start'(5)
            long native_textDeadline59 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text58 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text58.contains('Đăng ký tài khoản đối tác') && System.nanoTime() < native_textDeadline59) {
                WebUI.delay(0.25)
                native_text58 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Đăng ký tài khoản đối tác', false)
            assert native_text58.contains('Đăng ký tài khoản đối tác') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(5)
            CustomKeywords.'qa.StepTrace.start'(6)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerFullName_ec7da2'))
            CustomKeywords.'qa.StepTrace.passed'(6)
            CustomKeywords.'qa.StepTrace.start'(7)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerUsername_0124a3'))
            CustomKeywords.'qa.StepTrace.passed'(7)
            CustomKeywords.'qa.StepTrace.start'(8)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerEmail_2776af'))
            CustomKeywords.'qa.StepTrace.passed'(8)
            CustomKeywords.'qa.StepTrace.start'(9)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerPassword_6a1286'))
            CustomKeywords.'qa.StepTrace.passed'(9)
            CustomKeywords.'qa.StepTrace.start'(10)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_partnerConfirmPassword_3656d8'))
            CustomKeywords.'qa.StepTrace.passed'(10)
            CustomKeywords.'qa.StepTrace.start'(11)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_phoneNumber_81759a'))
            CustomKeywords.'qa.StepTrace.passed'(11)
            CustomKeywords.'qa.StepTrace.start'(12)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationCode_e2c9dc'))
            CustomKeywords.'qa.StepTrace.passed'(12)
            CustomKeywords.'qa.StepTrace.start'(13)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'), Support.timeout())
            WebUI.verifyElementVisible(findTestObject('WebUI/UC05/become_a_partner/element_organizationName_b8d380'))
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
