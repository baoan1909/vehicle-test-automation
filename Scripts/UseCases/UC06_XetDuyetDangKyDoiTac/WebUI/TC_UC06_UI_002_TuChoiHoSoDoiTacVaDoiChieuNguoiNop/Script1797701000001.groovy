import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import qa.AcceptanceDesktop
import qa.AcceptancePartnerData
import qa.AcceptanceCustomerData
import qa.LocalAcceptanceDb

def state = NativeContext.begin('TC_UC06_UI_002_TuChoiHoSoDoiTacVaDoiChieuNguoiNop')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map first = state.fixtures.registerPartner()
    Map second = state.fixtures.registerPartner()
    AcceptancePartnerData.verifiedToken(first)
    AcceptancePartnerData.verifiedToken(second)
    assert first.data.approvalRequestId != second.data.approvalRequestId
    String note = 'QA decision ' + first.payload.organizationCode
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map admin = NativeContext.account('system_admin')
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), admin.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), admin.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/admin/account?tab=onboarding')
    def tab = AcceptanceDesktop.xpath('Đối tác', '//button[starts-with(normalize-space(.),"Đối tác")]')
    WebUI.waitForElementVisible(tab, Support.timeout())
    WebUI.click(tab)
    def search = AcceptanceDesktop.css('Tìm hồ sơ đối tác', 'input[aria-label="Tìm hồ sơ đối tác"]')
    WebUI.waitForElementVisible(search, Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.setText(search, first.payload.organizationCode)
    def review = AcceptanceDesktop.xpath('Xét duyệt hồ sơ QA', '//article[.//*[normalize-space(.)=' +
        Support.JSON.toJson(first.payload.organizationCode) + ']]//button[contains(normalize-space(.),"Xét duyệt")]')
    WebUI.waitForElementVisible(review, Support.timeout())
    WebUI.click(review)
    def noteInput = AcceptanceDesktop.css('Ghi chú xét duyệt', 'textarea[placeholder="Ghi chú nội bộ hoặc lý do từ chối..."]')
    WebUI.waitForElementVisible(noteInput, Support.timeout())
    WebUI.setText(noteInput, note)
    def reject = AcceptanceDesktop.xpath('Từ chối hồ sơ', '//button[normalize-space(.)="Từ chối"]')
    WebUI.click(reject)
    AcceptanceDesktop.waitForText('Đã từ chối yêu cầu đăng ký đối tác.')
    String detail = '/iam/partner-registrations/' + first.data.approvalRequestId
    Map reviewed = UseCaseScenarios.expect('system_admin', 'GET', detail)
    assert reviewed.status == 'REJECTED' && reviewed.note == note
    WebUI.closeBrowser()
    opened = false
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    Map applicant = [username:first.payload.email, password:first.payload.password]
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), applicant.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), applicant.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/admin/profile')
    AcceptanceDesktop.waitForText('Hồ sơ cần bổ sung')
    WebUI.verifyTextPresent(note, false)
    WebUI.closeBrowser()
    opened = false
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    Map other = [username:second.payload.email,password:second.payload.password]
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), other.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), other.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/admin/profile')
    AcceptanceDesktop.waitForText('Chờ phê duyệt')
    WebUI.verifyTextNotPresent(note, false)
    CustomKeywords.'qa.StepTrace.passed'(5)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        NativeContext.finish(state, failure)
    }
}
