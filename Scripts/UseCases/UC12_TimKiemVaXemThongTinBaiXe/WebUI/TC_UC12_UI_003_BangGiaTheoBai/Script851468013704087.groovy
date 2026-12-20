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
// Mở bảng giá bãi xe công khai
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC12_UI_003_BangGiaTheoBai')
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
            String route = Support.expand('/pricing/${publicLot}', context).toString()
            WebUI.navigateToUrl(Support.web() + route)
            CustomKeywords.'qa.StepTrace.passed'(3)
            CustomKeywords.'qa.StepTrace.start'(4)
            if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
            CustomKeywords.'qa.StepTrace.passed'(4)
            CustomKeywords.'qa.StepTrace.start'(5)
            long native_routeDeadline142 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            while (new URI(WebUI.getUrl()).path != new URI(Support.web() + route).path && System.nanoTime() < native_routeDeadline142) { WebUI.delay(0.25) }
            assert new URI(WebUI.getUrl()).path == new URI(Support.web() + route).path : 'Sai route ứng dụng mong đợi.'
            CustomKeywords.'qa.StepTrace.passed'(5)
            CustomKeywords.'qa.StepTrace.start'(6)
            long native_textDeadline144 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
            String native_text143 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            while (!native_text143.contains('Bảng giá') && System.nanoTime() < native_textDeadline144) {
                WebUI.delay(0.25)
                native_text143 = WebUI.getText(findTestObject('WebUI/Shared/body_NoiDungTrang'))
            }
            WebUI.verifyTextPresent('Bảng giá', false)
            assert native_text143.contains('Bảng giá') : 'Nội dung phải thực sự hiển thị trên giao diện.'
            CustomKeywords.'qa.StepTrace.passed'(6)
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
