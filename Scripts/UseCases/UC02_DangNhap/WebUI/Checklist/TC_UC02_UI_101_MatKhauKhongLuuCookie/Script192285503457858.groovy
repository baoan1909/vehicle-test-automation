import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.model.FailureHandling
import org.openqa.selenium.Keys
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
// Kiểm tra ô mật khẩu được che và không chứa mật khẩu trong cookie
// Checklist: SEC-13, SEC-21
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC02_UI_101_MatKhauKhongLuuCookie')
def spec=nativeState.spec
def context=nativeState.context
context.roleCode=UUID.randomUUID().toString().replace('-','').substring(0,12).toUpperCase(Locale.ROOT)
context.plate='88A'+String.valueOf(10000L+Math.floorMod(System.nanoTime(),90000L))
Map checkpoints=[:]
Map flags=[:]
boolean opened=false
long pageStarted=0L
Throwable nativeFailure=null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    NativeContext.frontend(spec.id.toString())
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    WebUI.setViewPortSize(1440,1000)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    String route='/login'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Đăng nhập")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Đăng nhập',false)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'))
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),'type','password',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),'Qa!OnlyBrowser123')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC02/CSS_a9ca1573cef4'),'value','Qa!OnlyBrowser123',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.verifyEqual(WebUI.executeJavaScript('return !document.cookie.includes(\'Qa!OnlyBrowser123\')',null),true)
    CustomKeywords.'qa.StepTrace.passed'(9)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
