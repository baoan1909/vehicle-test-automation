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
// Mở hồ sơ QA EMP 001, sửa mã nháp rồi hủy
// Checklist: WIN-09, DAB-09, GUI-10
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC09_UI_101_HuySuaNhanVienQa')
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
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/CSS_8c5e634563fc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_8c5e634563fc'),qaAccount.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_a9ca1573cef4'),qaAccount.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.click(findTestObject('WebUI/Checklist/UC09/CSS_682c713d525b'))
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
    String route='/admin/employee'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Danh sách nhân viên")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Danh sách nhân viên',false)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),'QA EMP 001')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),'value','QA EMP 001',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC09/XPATH_926ba7fc9b62'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC09/XPATH_926ba7fc9b62'))
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC09/XPATH_7de423bc7e8e'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC09/XPATH_7de423bc7e8e'))
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/XPATH_23136bc870bf'),Support.timeout())
    WebUI.verifyTextPresent('Cập nhật nhân viên',false)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),'QA_DRAFT_NOT_SAVED')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC09/XPATH_7d395e2bc09b'),'value','QA_DRAFT_NOT_SAVED',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC09/XPATH_17ffedf8f516'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC09/XPATH_17ffedf8f516'))
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.verifyElementNotPresent(findTestObject('WebUI/Checklist/UC09/CSS_b86f0db4b559'),Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WebUI.refresh()
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),'QA EMP 001')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC09/CSS_077e17bd0de4'),'value','QA EMP 001',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC09/XPATH_ddf1d4af7396'),Support.timeout())
    WebUI.verifyTextPresent('QA_EMP_001',false)
    CustomKeywords.'qa.StepTrace.passed'(19)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
