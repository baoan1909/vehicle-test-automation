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
// Hỏi trợ lý AI cách xem vé, đợi câu trả lời và mở lại để kiểm tra lịch sử
// Checklist: GEN-28, DAB-01, GUI-10
// Business actions use only standard WebUI keywords; no API requests.
def nativeState=NativeContext.begin('TC_UC28_UI_102_TaiLaiHoiThoaiChat')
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
spec.title='Hỏi trợ lý AI cách xem vé, đợi câu trả lời và mở lại để kiểm tra lịch sử'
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
    checkpoints.aiReady=false
    checkpoints.aiReadyDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.aiReadyDeadline) { checkpoints.aiReady=(boolean)WebUI.executeJavaScript('return !!document.querySelector(\'section[data-support-floating-panel] textarea:not(:disabled)\') && !document.querySelector(\'section[data-support-floating-panel]\').innerText.includes(\'Đang tải lịch sử trò chuyện\')',null); if(checkpoints.aiReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.aiReady,true)
    CustomKeywords.'qa.StepTrace.passed'(12)
    CustomKeywords.'qa.StepTrace.start'(13)
    boolean aiDisabled=(boolean)WebUI.executeJavaScript('return document.querySelector("section[data-support-floating-panel]").innerText.includes("Trợ lý AI đang tạm không khả dụng")',null)
    if(aiDisabled)throw new PreconditionMissing('AI prerequisite: assistant is explicitly disabled on the UI; no message sent.')
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    checkpoints.aiReplies=((Number)WebUI.executeJavaScript('return document.querySelectorAll("section[data-support-floating-panel] div.tw-justify-start p").length',null)).intValue()
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),Support.timeout())
    WebUI.scrollToElement(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),Support.timeout())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),Keys.chord(Keys.CONTROL,'a'))
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),Keys.BACK_SPACE.toString())
    WebUI.sendKeys(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),'QA ' + context.unique + ': Hướng dẫn tôi xem vé tháng ở đâu? Chỉ trả lời hướng dẫn, không thực hiện thay đổi dữ liệu.')
    WebUI.verifyElementAttributeValue(findTestObject('WebUI/Checklist/UC28/CSS_4e04212be79c'),'value','QA ' + context.unique + ': Hướng dẫn tôi xem vé tháng ở đâu? Chỉ trả lời hướng dẫn, không thực hiện thay đổi dữ liệu.',Support.timeout())
    WebUI.delay(0.4)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_99359e75a794'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_99359e75a794'))
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    Object configuredAiTimeout=Support.config().aiReplyTimeoutSeconds
    long aiTimeout=60L
    if(configuredAiTimeout!=null)aiTimeout=Long.parseLong(configuredAiTimeout.toString())
    long replyDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(aiTimeout)
    int observedReplies=0
    while(System.nanoTime()<replyDeadline) { observedReplies=((Number)WebUI.executeJavaScript('return document.querySelectorAll("section[data-support-floating-panel] div.tw-justify-start p").length',null)).intValue();if(observedReplies>checkpoints.aiReplies)break;WebUI.delay(0.5) }
    WebUI.verifyGreaterThan(observedReplies,checkpoints.aiReplies)
    CustomKeywords.'qa.StepTrace.passed'(17)
    CustomKeywords.'qa.StepTrace.start'(18)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'))
    CustomKeywords.'qa.StepTrace.passed'(18)
    CustomKeywords.'qa.StepTrace.start'(19)
    WebUI.verifyElementNotPresent(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'),Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_635b2f5d8cb8'))
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'),Support.timeout())
    WebUI.verifyElementVisible(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'))
    CustomKeywords.'qa.StepTrace.passed'(21)
    CustomKeywords.'qa.StepTrace.start'(22)
    checkpoints.aiReady=false
    checkpoints.aiReadyDeadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    while(System.nanoTime()<checkpoints.aiReadyDeadline) { checkpoints.aiReady=(boolean)WebUI.executeJavaScript('return !!document.querySelector(\'section[data-support-floating-panel] textarea:not(:disabled)\') && !document.querySelector(\'section[data-support-floating-panel]\').innerText.includes(\'Đang tải lịch sử trò chuyện\')',null); if(checkpoints.aiReady)break;WebUI.delay(0.25) }
    WebUI.verifyEqual(checkpoints.aiReady,true)
    CustomKeywords.'qa.StepTrace.passed'(22)
    CustomKeywords.'qa.StepTrace.start'(23)
    WebUI.waitForElementVisible(findTestObject('WebUI/Checklist/UC28/XPATH_16fb965f8241', ['unique':context.unique]),Support.timeout())
    WebUI.verifyTextPresent('QA ' + context.unique + ': Hướng dẫn tôi xem vé tháng ở đâu? Chỉ trả lời hướng dẫn, không thực hiện thay đổi dữ liệu.',false)
    CustomKeywords.'qa.StepTrace.passed'(23)
    CustomKeywords.'qa.StepTrace.start'(24)
    WebUI.waitForElementClickable(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'),Support.timeout())
    WebUI.click(findTestObject('WebUI/Checklist/UC28/CSS_bf6eb694f7e5'))
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    WebUI.verifyElementNotPresent(findTestObject('WebUI/Checklist/UC28/CSS_2cfd453c4ae3'),Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(25)
} catch(Throwable problem) {
    nativeFailure=problem
    NativeContext.attempt(nativeState,1,problem)
    throw NativeContext.failure(problem)
} finally {

    try { if(opened) WebUI.closeBrowser() } finally { NativeContext.finish(nativeState,nativeFailure) }
}
