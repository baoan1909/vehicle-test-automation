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
import qa.AcceptanceVisitor
import qa.AcceptanceDesktop
import qa.AcceptanceCustomerData

def state = NativeContext.begin('TC_UC22_UI_004_ChanTaoPhieuThieuGiayTo')
Throwable failure = null
boolean opened = false
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    visit = AcceptanceVisitor.start(state.fixtures)
    assert visit.result.parkingSession.status == 'OPEN'
    List before = Support.list(visit.role,'/access-control/lost-card-reports?parkingSessionId='+visit.id)
    assert before.isEmpty()
    Map account = NativeContext.account(visit.role)
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440,1000)
    WebUI.navigateToUrl(Support.web()+'/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),account.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'),account.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web()+'/admin/lost/form')
    def plate = AcceptanceDesktop.css('Biển số tra cứu','input[placeholder="VD: 59A1-12345"]')
    WebUI.waitForElementVisible(plate,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    WebUI.setText(plate,visit.plate)
    WebUI.click(AcceptanceDesktop.xpath('Tra cứu','//button[normalize-space(.)="Tra cứu"]'))
    def reporter = AcceptanceDesktop.xpath('Người báo mất','//label[.//span[normalize-space(.)="Người báo mất"]]//input')
    WebUI.waitForElementVisible(reporter,Support.timeout())
    WebUI.setText(reporter,'QA Visitor')
    def phone = AcceptanceDesktop.xpath('Số điện thoại','//label[.//span[normalize-space(.)="Số điện thoại"]]//input')
    WebUI.setText(phone,'0900000102')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.click(AcceptanceDesktop.xpath('Tạo phiếu và in biên bản','//button[normalize-space(.)="Tạo phiếu và in biên bản"]'))
    AcceptanceDesktop.waitForText('Vui lòng nhập CCCD/CMND hoặc giấy đăng ký xe.')
    List after = Support.list(visit.role,'/access-control/lost-card-reports?parkingSessionId='+visit.id)
    assert after.isEmpty()
    assert AcceptanceVisitor.read(visit).status == 'OPEN'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (opened) WebUI.closeBrowser()
        } finally {
            if (visit != null) {
                List reports = Support.list(visit.role,'/access-control/lost-card-reports?parkingSessionId='+visit.id)
                reports.findAll { it.parkingSessionId == visit.id && it.status == 'OPEN' }.each {
                    UseCaseScenarios.expect(visit.role,'PATCH','/access-control/lost-card-reports/'+it.lostCardReportId+'/cancel',
                        [cancelReason:'QA cleanup for invalid evidence test'])
                }
                AcceptanceVisitor.close(visit)
            }
        }
    } finally {
        NativeContext.finish(state, failure)
    }
}
