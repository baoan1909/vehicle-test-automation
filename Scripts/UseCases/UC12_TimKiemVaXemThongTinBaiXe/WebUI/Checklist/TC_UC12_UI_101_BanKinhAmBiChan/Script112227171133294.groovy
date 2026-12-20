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
// Chặn ký tự âm và bán kính 0/51 km; giữ thông báo validation đúng phạm vi 1–50
// Checklist: GEN-13, GEN-25, GEN-26, FIL-05
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC12_UI_101_BanKinhAmBiChan')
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
    String route='/parking-lots/nearby'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Tìm bãi xe gần bạn trong vài giây")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Tìm bãi xe gần bạn trong vài giây',false)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),'-1')
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.verifyEqual(WebUI.executeJavaScript('return /^\\d*$/.test(document.querySelector(\'form[aria-label="Nhập bán kính tìm kiếm"] input\').value)',null),true)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),'0')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),'value','0',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC12/CSS_bbe67275ee6d'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC12/CSS_bbe67275ee6d'))
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC12/XPATH_9280f3987df3'),Support.timeout())
    WebUI.verifyTextPresent('Nhập bán kính là số nguyên từ 1 đến 50 km.',false)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),'51')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC12/CSS_476884023faa'),'value','51',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC12/CSS_bbe67275ee6d'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC12/CSS_bbe67275ee6d'))
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC12/XPATH_9280f3987df3'),Support.timeout())
    WebUI.verifyTextPresent('Nhập bán kính là số nguyên từ 1 đến 50 km.',false)
    CustomKeywords.'qa.StepTrace.passed'(13)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
