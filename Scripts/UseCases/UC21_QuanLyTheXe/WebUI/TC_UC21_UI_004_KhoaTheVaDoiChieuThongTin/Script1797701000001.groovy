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
import qa.LocalAcceptanceDb
import qa.UseCaseData
import qa.LastUseCaseData
import qa.AcceptanceDesktop
import qa.AcceptanceCustomerData

def state = NativeContext.begin('TC_UC21_UI_004_KhoaTheVaDoiChieuThongTin')
Throwable failure = null
boolean opened = false
Map card = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map lot = UseCaseData.publicLot()
    Map type = LastUseCaseData.cardType('VISITOR')
    card = UseCaseScenarios.expect('partner_admin','POST','/access-control/cards',
        [parkingLotId:lot.parkingLotId,cardTypeId:type.cardTypeId],201)
    assert card.cardId && card.cardNumber && card.status == 'AVAILABLE'
    state.fixtures.track('qaVisitorCard',card.cardId,'partner_admin')
    String path = '/access-control/cards/' + card.cardId
    Map account = NativeContext.account('partner_admin')
    String actor = UseCaseScenarios.expect('partner_admin','GET','/iam/accounts/current-access').accountId
    String reason = 'QA kiem tra khoa the ' + card.cardNumber
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),account.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'),account.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/admin/card')
    def search = AcceptanceDesktop.css('Tìm mã thẻ','input[placeholder="Mã thẻ, UID, biển số, khách hàng..."]')
    WebUI.waitForElementVisible(search,Support.timeout())
    WebUI.setText(search,card.cardNumber)
    def menu = AcceptanceDesktop.xpath('Mở thao tác thẻ QA','//button[@aria-label=' +
        Support.JSON.toJson('Mở menu thao tác thẻ '+card.cardNumber) + ']')
    WebUI.waitForElementVisible(menu,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.click(menu)
    def lock = AcceptanceDesktop.xpath('Khóa thẻ','//button[normalize-space(.)="Khóa thẻ"]')
    WebUI.waitForElementVisible(lock,Support.timeout())
    WebUI.click(lock)
    def note = AcceptanceDesktop.css('Lý do khóa','textarea[placeholder="Nhập lý do để nhân sự vận hành dễ theo dõi..."]')
    WebUI.waitForElementVisible(note,Support.timeout())
    WebUI.setText(note,reason)
    WebUI.click(lock)
    AcceptanceDesktop.waitForText('Đã khóa thẻ và lưu trạng thái trước khóa.')
    Map stored = UseCaseScenarios.expect('partner_admin','GET',path)
    assert stored.status == 'BLOCKED' && stored.statusBeforeBlocked == 'AVAILABLE'
    assert stored.blockedBy == actor && stored.blockedAt && stored.blockedReason == reason
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def row = AcceptanceDesktop.xpath('Dòng thẻ QA','//tr[.//button[@aria-label=' +
        Support.JSON.toJson('Mở menu thao tác thẻ '+card.cardNumber) + ']]')
    WebUI.waitForElementVisible(row,Support.timeout())
    WebUI.click(row)
    AcceptanceDesktop.waitForText('Lý do khóa')
    AcceptanceDesktop.waitForText('Trước khóa')
    AcceptanceDesktop.waitForText('Người khóa')
    WebUI.verifyTextPresent(reason,false)
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (opened) WebUI.closeBrowser()
        } finally {
            if (card != null) {
                String current = '/access-control/cards/' + card.cardId
                Map after = UseCaseScenarios.expect('partner_admin','GET',current)
                if (after.status == 'BLOCKED') UseCaseScenarios.expect('partner_admin','PATCH',current + '/unblock')
            }
        }
    } finally {
        NativeContext.finish(state, failure)
    }
}
