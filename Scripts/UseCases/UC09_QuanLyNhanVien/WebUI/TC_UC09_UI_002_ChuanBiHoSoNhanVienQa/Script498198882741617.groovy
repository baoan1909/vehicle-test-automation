import org.openqa.selenium.Keys
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling
import qa.NativeContext
import qa.Support
import qa.Automation
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC09_UI_002_ChuanBiHoSoNhanVienQa')
def spec = nativeState.spec
Throwable nativeFailure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    NativeContext.frontend(spec.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC09/admin_employee/input_EmailDangNhap'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def account = NativeContext.account('partner_admin')
    WebUI.setText(findTestObject('WebUI/UC09/admin_employee/input_EmailDangNhap'), account.username.toString())
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WebUI.setText(findTestObject('WebUI/UC09/admin_employee/input_MatKhauDangNhap'), account.password.toString())
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    WebUI.click(findTestObject('WebUI/UC09/admin_employee/btn_DangNhap'))
    long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    boolean authenticated = false
    while (System.nanoTime() < deadline) {
        authenticated = (boolean) WebUI.executeJavaScript('return location.href.startsWith(' + Support.JSON.toJson(Support.web()) + ') && location.pathname!=="/login" && Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"));', null)
        if (authenticated) { break }
        WebUI.delay(0.25)
    }
    assert authenticated : 'Partner Admin must have an authenticated application session.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.navigateToUrl(Support.web() + '/admin/employee')
    if (WebUI.waitForElementVisible(findTestObject('WebUI/Shared/btn_BoQuaHuongDan'), 2, FailureHandling.OPTIONAL)) { WebUI.click(findTestObject('WebUI/Shared/btn_BoQuaHuongDan')) }
    WebUI.waitForElementVisible(findTestObject('WebUI/UC09/qa_setup/Search'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.sendKeys(findTestObject('WebUI/UC09/qa_setup/Search'), Keys.chord(Keys.CONTROL, 'a'))
WebUI.sendKeys(findTestObject('WebUI/UC09/qa_setup/Search'), 'QA EMP 001')
    WebUI.waitForElementClickable(findTestObject('WebUI/UC09/qa_setup/SelectQa'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    WebUI.click(findTestObject('WebUI/UC09/qa_setup/SelectQa'))
    WebUI.waitForElementClickable(findTestObject('WebUI/UC09/qa_setup/Edit'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    WebUI.click(findTestObject('WebUI/UC09/qa_setup/Edit'))
    WebUI.waitForElementVisible(findTestObject('WebUI/UC09/qa_setup/EmployeeCode'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WebUI.sendKeys(findTestObject('WebUI/UC09/qa_setup/EmployeeCode'), Keys.chord(Keys.CONTROL, 'a'))
WebUI.sendKeys(findTestObject('WebUI/UC09/qa_setup/EmployeeCode'), 'QA_EMP_001')
    CustomKeywords.'qa.StepTrace.passed'(10)
    CustomKeywords.'qa.StepTrace.start'(11)
    WebUI.click(findTestObject('WebUI/UC09/qa_setup/Save'))
    WebUI.waitForElementNotPresent(findTestObject('WebUI/UC09/qa_setup/EmployeeCode'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(11)
    CustomKeywords.'qa.StepTrace.start'(12)
    Map person = qa.QaPrerequisites.employee('qa_employee_001')
    def request = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', '/people/employees/' + person.employeeId)
    def response = WS.sendRequest(request)
    WS.verifyResponseStatusCode(response, 200)
    WS.verifyElementPropertyValue(response, 'data.employeeCode', 'QA_EMP_001')
    WS.verifyElementPropertyValue(response, 'data.accountId', person.accountId.toString())
    CustomKeywords.'qa.StepTrace.passed'(12)
 } catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) { WebUI.closeBrowser() }
    } finally {
        NativeContext.finish(nativeState, nativeFailure)
    }
}
