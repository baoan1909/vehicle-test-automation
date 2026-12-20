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
// UC28: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình
// Checklist: GUI-04, GUI-19, GUI-21, SEC-03, PER-01
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC28_UI_103_HienThiTaiLaiVaResponsive')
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
spec.route='/customer/profile'
spec.title='UC28: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình'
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
    def qaAccount = NativeContext.account('customer')
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_8c5e634563fc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC28/CSS_8c5e634563fc'),qaAccount.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC28/CSS_a9ca1573cef4'),qaAccount.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_682c713d525b'))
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
    String route='/customer/profile'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Xóa tài khoản")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Xóa tài khoản',false)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'))
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'))
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    long elapsedNanos=System.nanoTime()-pageStarted
    long elapsedMs=java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(elapsedNanos)
    Object configuredBudget=Support.config().webUiPageBudgetMs
    long budgetMs=20000L
    if(configuredBudget!=null) { budgetMs=Long.parseLong(configuredBudget.toString()) }
    WebUI.verifyLessThanOrEqual(elapsedMs,budgetMs)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    String title=WebUI.getWindowTitle()
    WebUI.verifyNotEqual(title.trim(),'')
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    long imageDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(10L)
    String brokenImages='pending'
    while(System.nanoTime()<imageDeadline) { brokenImages=WebUI.executeJavaScript('return Array.from(document.images).filter(i=>i.getClientRects().length && (!i.complete || i.naturalWidth===0)).map(i=>i.getAttribute(\'src\')||\'(empty)\').join(\' | \')',null).toString(); if(brokenImages.isEmpty())break; WebUI.delay(0.25) }
    WebUI.verifyEqual(brokenImages,'')
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    NativeContext.setViewport(390,844)
    WebUI.delay(0.5)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    int viewportWidth=((Number)WebUI.executeJavaScript('return window.innerWidth',null)).intValue()
    int documentWidth=((Number)WebUI.executeJavaScript('return document.documentElement.scrollWidth',null)).intValue()
    WebUI.verifyLessThanOrEqual(documentWidth,viewportWidth+2)
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WebUI.setViewPortSize(1440,1000)
    WebUI.refresh()
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Xóa tài khoản")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Xóa tài khoản',false)
    WebUI.verifyEqual(WebUI.executeJavaScript('return !/(Whitelabel Error Page|java\\.lang\\.|org\\.springframework\\.)/.test(document.body.innerText)',null),true)
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'))
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'))
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'))
    CustomKeywords.'qa.StepTrace.passed'(21)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
