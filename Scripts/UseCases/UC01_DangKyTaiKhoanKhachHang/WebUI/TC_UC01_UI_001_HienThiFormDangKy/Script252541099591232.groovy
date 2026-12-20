import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import qa.NativeContext as NativeContext
import qa.Support as Support
import qa.Automation as Automation
import qa.LastUseCaseScenarios as LastUseCaseScenarios
import qa.Workflows as Workflows
import qa.UseCaseScenarios as UseCaseScenarios
import qa.UseCaseData as UseCaseData
import qa.LastUseCaseData as LastUseCaseData
import qa.Fixtures as Fixtures
import qa.LastFixtures as LastFixtures
import qa.FrontendRecovery as FrontendRecovery
import qa.PreconditionMissing as PreconditionMissing
import org.openqa.selenium.Keys as Keys
import java.time.Instant as Instant
import java.time.LocalDate as LocalDate
import java.util.concurrent.TimeUnit as TimeUnit
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import com.kms.katalon.core.llm.keyword.LlmKeywords as LLM
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import internal.GlobalVariable as GlobalVariable

// Hiển thị đủ trường đăng ký khách hàng
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC01_UI_001_HienThiFormDangKy')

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
            String route = Support.expand('/register', context).toString()

            WebUI.navigateToUrl(Support.web() + route)
            CustomKeywords.'qa.StepTrace.passed'(3)

            CustomKeywords.'qa.StepTrace.start'(4)
            long native_routeDeadline1 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())

            while ((new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path) && (System.nanoTime() < native_routeDeadline1)) {
                WebUI.delay(0.25)
            }

            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            CustomKeywords.'qa.StepTrace.passed'(4)
            CustomKeywords.'qa.StepTrace.start'(5)
            long native_textDeadline3 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())

            String native_text2 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))

            while (!(native_text2.contains('Tạo tài khoản mới')) && (System.nanoTime() < native_textDeadline3)) {
                WebUI.delay(0.25)

                native_text2 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }

            WebUI.verifyTextPresent('Tạo tài khoản mới', false)

            assert native_text2.contains('Tạo tài khoản mới') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(5)

            CustomKeywords.'qa.StepTrace.start'(6)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_HoTen'), Support.timeout())

            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_HoTen'))
            CustomKeywords.'qa.StepTrace.passed'(6)

            CustomKeywords.'qa.StepTrace.start'(7)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_TenDangNhap'), Support.timeout())

            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_TenDangNhap'))
            CustomKeywords.'qa.StepTrace.passed'(7)

            CustomKeywords.'qa.StepTrace.start'(8)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_Email'), Support.timeout())

            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_Email'))
            CustomKeywords.'qa.StepTrace.passed'(8)

            CustomKeywords.'qa.StepTrace.start'(9)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_MatKhau'), Support.timeout())

            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_MatKhau'))
            CustomKeywords.'qa.StepTrace.passed'(9)

            CustomKeywords.'qa.StepTrace.start'(10)
            WebUI.waitForElementVisible(findTestObject('WebUI/UC01/register/input_XacNhanMatKhau'), Support.timeout())

            WebUI.verifyElementVisible(findTestObject('WebUI/UC01/register/input_XacNhanMatKhau'))
            CustomKeywords.'qa.StepTrace.passed'(10)
            break
        }
        catch (Throwable attemptFailure) {
            qa.StepTrace.failed(nativeState, attemptFailure)
            NativeContext.attempt(nativeState, nativeAttempt, attemptFailure)


            throw attemptFailure
        }
        finally {
            if (nativeBrowserOpened) {
                WebUI.closeBrowser()
            }
        }
    }
}
catch (Throwable problem) {
    nativeFailure = problem

    throw NativeContext.failure(problem)
}
finally {
    NativeContext.finish(nativeState, nativeFailure)
}
