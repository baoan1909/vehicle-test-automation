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
// Mở tạo role mới, nhập tiếng Việt và hủy không lưu
// Checklist: WIN-09, GEN-14, GUI-06
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC04_UI_101_HuyRoleUnicode')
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
    def qaAccount = NativeContext.account('system_admin')
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC04/CSS_8c5e634563fc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_8c5e634563fc'),qaAccount.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_a9ca1573cef4'),qaAccount.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.click(findTestObject('WebUI/Checklist/UC04/CSS_682c713d525b'))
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
    String route='/admin/role'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Phân quyền vai trò")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Phân quyền vai trò',false)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC04/XPATH_97e491c89d61'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC04/XPATH_97e491c89d61'))
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC04/XPATH_8728f877207d'),Support.timeout())
    WebUI.verifyTextPresent('Tạo role tùy chỉnh',false)
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),'QA_UI_' + context.unique)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC04/CSS_ade145985445'),'value','QA_UI_' + context.unique,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),'QA Giám sát Đặng Ánh')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),'value','QA Giám sát Đặng Ánh',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),'QA Dòng thứ nhất\nDòng thứ hai – tiếng Việt')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC04/CSS_d60cd07013f1'),'value','QA Dòng thứ nhất\nDòng thứ hai – tiếng Việt',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC04/CSS_be97d4f828bc'),'value','QA Giám sát Đặng Ánh',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC04/XPATH_17ffedf8f516'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC04/XPATH_17ffedf8f516'))
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WebUI.verifyElementNotPresent(findTestObject('WebUI/Checklist/UC04/CSS_b86f0db4b559'),Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(17)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
