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
// Mở form đặt chỗ khách vãng lai và không cho xác nhận khi chưa đủ điều kiện
// Checklist: GEN-01, GEN-28
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC17_UI_101_QuyDinhChuaDongYKhongDat')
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
    Map qaFixture=Support.readJson(new File(Support.projectDir(),'.local/fixtures-uc11-uc20.json'))
    String route='/parking-lots/'+qaFixture.parkingLotId+'/reserve'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Đặt chỗ trước")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Đặt chỗ trước',false)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'))
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),'QA-DRAFT-17')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC17/XPATH_8192eb1c171e'),'value','QA-DRAFT-17',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.verifyElementNotClickable(findTestObject('WebUI/Checklist/UC17/XPATH_1e6fe59abc1b'))
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC17/XPATH_5c1952dec205'),'type','checkbox',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(9)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
