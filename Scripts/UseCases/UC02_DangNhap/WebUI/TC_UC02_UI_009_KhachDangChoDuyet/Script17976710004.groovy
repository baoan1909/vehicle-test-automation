import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC02_UI_009_KhachDangChoDuyet')
Throwable nativeFailure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    String alias = AcceptanceCustomerData.PENDING
    AcceptanceCustomerData.require(alias)
    NativeContext.frontend(nativeState.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1280, 900)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map account = NativeContext.account(alias)
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), account.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), account.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    String origin = Support.web()
    long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
    boolean authenticated = false
    while (!authenticated && System.nanoTime() < deadline) {
        authenticated = (boolean)WebUI.executeJavaScript(
            'return location.origin === ' + Support.JSON.toJson(origin) +
            ' && location.pathname !== "/login" && Object.keys(sessionStorage).some(k => k.startsWith("oidc.user:"));', null)
        if (!authenticated) WebUI.delay(0.5)
    }
    assert authenticated : 'Đăng nhập chưa tạo được phiên ứng dụng local: ' + new URI(WebUI.getUrl()).path
    WebUI.navigateToUrl(origin + '/customer/profile')
    AcceptanceCustomerData.waitForProfileStatus('Hồ sơ đang chờ duyệt')
    WebUI.verifyTextPresent('Hồ sơ đang chờ duyệt', false)
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.navigateToUrl(Support.web() + '/customer/subscriptions')
    AcceptanceCustomerData.waitForPath('/')
    WebUI.verifyMatch(WebUI.getUrl(), '.*/(?:[?#].*)?$', true)
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    WebUI.navigateToUrl(Support.web() + '/customer/profile')
    AcceptanceCustomerData.waitForProfileStatus('Hồ sơ đang chờ duyệt')
    WebUI.verifyTextPresent('Hồ sơ đang chờ duyệt', false)
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        NativeContext.finish(nativeState, nativeFailure)
    }
}
