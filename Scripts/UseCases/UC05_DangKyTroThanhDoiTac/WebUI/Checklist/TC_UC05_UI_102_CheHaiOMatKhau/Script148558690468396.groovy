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
// Che cả mật khẩu và xác nhận khi nhập hồ sơ đối tác
// Checklist: SEC-21, GUI-13
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC05_UI_102_CheHaiOMatKhau')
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
    String route='/become-a-partner'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Đăng ký tài khoản đối tác")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Đăng ký tài khoản đối tác',false)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),'type','password',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),'type','password',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.focus(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),Keys.TAB.toString())
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.verifyEqual(WebUI.executeJavaScript('return document.activeElement===document.querySelector("#partnerUsername")',null),true)
    CustomKeywords.'qa.StepTrace.passed'(9)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
