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
// Tạo xe QA qua UI, tải lại xác nhận lưu, sửa màu rồi ngưng dùng
// Checklist: DAB-01, DAB-15, DAB-18, GEN-14, GUI-10
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC13_UI_103_TaoSuaNgungXeQa')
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
    def qaAccount = NativeContext.account('customer')
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_8c5e634563fc'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_8c5e634563fc'),qaAccount.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_a9ca1573cef4'),qaAccount.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.click(findTestObject('WebUI/Checklist/UC13/CSS_682c713d525b'))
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
    String route='/customer/vehicles'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Xe của tôi")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Xe của tôi',false)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_f2888ce318a6'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_f2888ce318a6'))
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/CSS_35425f53c288'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/CSS_35425f53c288'))
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_442e48f4cb67'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_442e48f4cb67'))
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),context.plate)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/XPATH_f375132a0945'),'value',context.plate,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),'QA Checklist ' + context.unique)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_3d0cbc10ca5c'),'value','QA Checklist ' + context.unique,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),'Trắng Ngọc')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),'value','Trắng Ngọc',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    flags.vehicleAttempted=true
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_06583b047131'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_06583b047131'))
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_84ad6b0db679'),Support.timeout())
    WebUI.verifyTextPresent('Đã thêm phương tiện mới.',false)
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),context.plate)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),'value',context.plate,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_01ef62c7f248', ['plate':context.plate]),Support.timeout())
    WebUI.verifyTextPresent(context.plate,false)
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WebUI.refresh()
    CustomKeywords.'qa.StepTrace.passed'(21)
    CustomKeywords.'qa.StepTrace.start'(22)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),context.plate)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),'value',context.plate,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(22)
    CustomKeywords.'qa.StepTrace.start'(23)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_914e2ff4b16d', ['unique':context.unique]),Support.timeout())
    WebUI.verifyTextPresent('QA Checklist ' + context.unique,false)
    CustomKeywords.'qa.StepTrace.passed'(23)
    CustomKeywords.'qa.StepTrace.start'(24)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_e2f71f0eef46', ['plate':context.plate]),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_e2f71f0eef46', ['plate':context.plate]))
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),'Xanh Đặng Ánh')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_854ddbdffe79'),'value','Xanh Đặng Ánh',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(25)
    CustomKeywords.'qa.StepTrace.start'(26)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_06583b047131'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_06583b047131'))
    CustomKeywords.'qa.StepTrace.passed'(26)
    CustomKeywords.'qa.StepTrace.start'(27)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_191327e8fd4c'),Support.timeout())
    WebUI.verifyTextPresent('Đã cập nhật phương tiện.',false)
    CustomKeywords.'qa.StepTrace.passed'(27)
    CustomKeywords.'qa.StepTrace.start'(28)
    WebUI.refresh()
    CustomKeywords.'qa.StepTrace.passed'(28)
    CustomKeywords.'qa.StepTrace.start'(29)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),context.plate)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),'value',context.plate,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(29)
    CustomKeywords.'qa.StepTrace.start'(30)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_44644ff01e4c'),Support.timeout())
    WebUI.verifyTextPresent('Xanh Đặng Ánh',false)
    CustomKeywords.'qa.StepTrace.passed'(30)
    CustomKeywords.'qa.StepTrace.start'(31)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC13/XPATH_33c0f23ba937', ['plate':context.plate]),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_33c0f23ba937', ['plate':context.plate]))
    CustomKeywords.'qa.StepTrace.passed'(31)
    CustomKeywords.'qa.StepTrace.start'(32)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_8d48d6f45eaa', ['unique':context.unique, 'plate':context.plate]),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_8d48d6f45eaa', ['unique':context.unique, 'plate':context.plate]))
    CustomKeywords.'qa.StepTrace.passed'(32)
    CustomKeywords.'qa.StepTrace.start'(33)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC13/XPATH_bf1ad70b9885', ['plate':context.plate]),'aria-checked','false',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(33)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {
    if(flags.vehicleAttempted && opened) {
     try {
      WebUI.navigateToUrl(Support.web()+'/customer/vehicles')
      WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Support.timeout())
      WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),Keys.chord(Keys.CONTROL,'a'))
      WebUI.sendKeys(findTestObject('WebUI/Checklist/UC13/CSS_95422fa5dc9e'),context.plate)
      WebUI.delay(0.5)
      if(WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_9f0c9d83c2be', ['unique':context.unique, 'plate':context.plate]),3,FailureHandling.OPTIONAL) && WebUI.verifyElementPresent(findTestObject('WebUI/Checklist/UC13/XPATH_3451e655b758', ['unique':context.unique, 'plate':context.plate]),1,FailureHandling.OPTIONAL)) {WebUI.click(findTestObject('WebUI/Checklist/UC13/XPATH_3451e655b758', ['unique':context.unique, 'plate':context.plate]));WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_8d48d6f45eaa', ['unique':context.unique, 'plate':context.plate]),Support.timeout());WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC13/XPATH_8d48d6f45eaa', ['unique':context.unique, 'plate':context.plate]))}
     } catch(Throwable cleanupProblem) { nativeState.fixtures.cleanupFailures.add('WebUI owned vehicle cleanup: '+Support.redact(cleanupProblem.message)) }
    }
    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
