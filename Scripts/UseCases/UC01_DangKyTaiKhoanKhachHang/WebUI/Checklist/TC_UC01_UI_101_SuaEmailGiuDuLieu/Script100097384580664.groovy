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
// Sửa email sai sau validation, giữ nguyên họ tên và username
// Checklist: GEN-02, GUI-10, GEN-14, MAI-02
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC01_UI_101_SuaEmailGiuDuLieu')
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
    String route='/register'
    pageStarted=System.nanoTime()
    WebUI.navigateToUrl(Support.web()+route)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    if(WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'),2,FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    checkpoints.contentReady=false
    checkpoints.contentDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.contentDeadline) { checkpoints.contentReady=(boolean)WebUI.executeJavaScript('return document.body.innerText.includes("Tạo tài khoản mới")',null); if(checkpoints.contentReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.contentReady,true)
    WebUI.verifyTextPresent('Tạo tài khoản mới',false)
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),'QA Kiểm thử Đặng Ánh')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),'value','QA Kiểm thử Đặng Ánh',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),'qa_' + context.unique)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),'value','qa_' + context.unique,Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),'sai-email')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),'value','sai-email',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),'Qa!123456789')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_00c50655a8ef'),'value','Qa!123456789',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),'Qa!123456789')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_7ca80bd38a2a'),'value','Qa!123456789',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC01/CSS_b197e7538454'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC01/CSS_b197e7538454'))
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/XPATH_0b27091cdca5'),Support.timeout())
    WebUI.verifyTextPresent('Vui lòng kiểm tra lại các thông tin đăng ký.',false)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_ffc1a61ccd75'),'value','QA Kiểm thử Đặng Ánh',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_09720889bbba'),'value','qa_' + context.unique,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),'qa_' + context.unique + '@example.invalid')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),'value','qa_' + context.unique + '@example.invalid',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC01/CSS_a512dd9a875a'),'value','qa_' + context.unique + '@example.invalid',Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(16)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
