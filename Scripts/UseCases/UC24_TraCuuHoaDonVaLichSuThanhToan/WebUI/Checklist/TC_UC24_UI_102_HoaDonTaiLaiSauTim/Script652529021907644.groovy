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
// Tìm hóa đơn có ký tự đặc biệt rồi tải lại vẫn truy cập đúng trang
// Checklist: FIL-01, SEC-01, GUI-21
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC24_UI_102_HoaDonTaiLaiSauTim')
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
    WebUI.navigateToUrl(Support.web() + '/login')
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def qaAccount = NativeContext.account('partner_admin')
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC24/CSS_8c5e634563fc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_8c5e634563fc'),qaAccount.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_a9ca1573cef4'),qaAccount.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.click(findTestObject('WebUI/Checklist/UC24/CSS_682c713d525b'))
    boolean authenticated=false
    long authDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<authDeadline) {
     authenticated=(boolean)WebUI.executeJavaScript('return location.origin===' + Support.JSON.toJson(Support.web()) + ' && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));',null)
     if(authenticated) break
     WebUI.delay(0.25)
    }
    WebUI.verifyEqual(authenticated,true)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    String route='/admin/invoices'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Quản lý hóa đơn")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Quản lý hóa đơn',false)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),'QA_NO_MATCH_\' OR \'1\'=\'1')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),'value','QA_NO_MATCH_\' OR \'1\'=\'1',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),'value','QA_NO_MATCH_\' OR \'1\'=\'1',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.verifyEqual(WebUI.executeJavaScript('return !/(Whitelabel Error Page|java\\.lang\\.|org\\.springframework\\.|at com\\.ban\\.)/.test(document.body.innerText)',null),true)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),Keys.BACK_SPACE.toString())
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),'value','',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC24/CSS_d8acb4eb5a07'),'value','',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.refresh()
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC24/XPATH_b787d52db9ed'),Support.timeout())
    WebUI.verifyTextPresent('Quản lý hóa đơn',false)
    CustomKeywords.'qa.StepTrace.passed'(16)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
