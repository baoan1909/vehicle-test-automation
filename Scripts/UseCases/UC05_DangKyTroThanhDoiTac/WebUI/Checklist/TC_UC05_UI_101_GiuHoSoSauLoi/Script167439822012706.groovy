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
// Đăng ký đối tác sai mật khẩu xác nhận vẫn giữ họ tên, mã và tên đơn vị
// Checklist: GUI-10, GEN-02, GEN-14
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC05_UI_101_GiuHoSoSauLoi')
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
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),'QA Đối tác Đặng Ánh')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),'value','QA Đối tác Đặng Ánh',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),'qa_' + context.unique)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_460c4dd4dd0c'),'value','qa_' + context.unique,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),'qa_' + context.unique + '@example.invalid')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_2776d99c56ca'),'value','qa_' + context.unique + '@example.invalid',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),'Qa!123456789')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_350ae2030986'),'value','Qa!123456789',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),'Different!123')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_8c359bb6e072'),'value','Different!123',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),'0900000011')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_19c1a2551ec5'),'value','0900000011',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),'QA_' + context.unique)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_e03dfab29fd2'),'value','QA_' + context.unique,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),'QA Bãi xe Nguyễn Huệ')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),'value','QA Bãi xe Nguyễn Huệ',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC05/CSS_b197e7538454'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC05/CSS_b197e7538454'))
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC05/XPATH_53df803fa581'),Support.timeout())
    WebUI.verifyTextPresent('Vui lòng kiểm tra các thông tin được đánh dấu bên dưới.',false)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_0b1b657257e6'),'value','QA Bãi xe Nguyễn Huệ',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC05/CSS_6282ed24dec7'),'value','QA Đối tác Đặng Ánh',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(17)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
