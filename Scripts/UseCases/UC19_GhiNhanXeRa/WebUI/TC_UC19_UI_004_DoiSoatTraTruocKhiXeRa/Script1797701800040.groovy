import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.AcceptanceVisitor
import qa.LocalAcceptanceDb
import qa.LocalSepayFixture
import qa.NativeContext
import qa.Support
import qa.UseCaseData
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC19_UI_004_DoiSoatTraTruocKhiXeRa')
Throwable failure = null
Map visit = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map simulation = LocalSepayFixture.settings()
    visit = AcceptanceVisitor.start(state.fixtures)
    Map identity = [licensePlate:visit.plate,cardNumber:visit.card.cardNumber]
    String path = '/public/parking/prepayments'
    Map created = UseCaseScenarios.expect('anonymous','POST',path,
        identity+[estimatedMinutes:30,policyAccepted:true],201)
    assert created.prepayment.parkingSessionId == visit.id
    assert created.prepayment.amount > 0
    LocalSepayFixture.notifyPaid(simulation,created.payment.transactionRef,created.prepayment.amount)
    Map paid = UseCaseScenarios.expect('anonymous','POST',
        path+'/'+created.prepayment.prepaymentId+'/status',identity)
    assert paid.status == 'PAID' && paid.invoiceId == created.prepayment.invoiceId
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    LocalAcceptanceDb.ageQaVisitForPrepayment(visit)
    List rules = Support.list('anonymous','/public/pricing/price-rules?'+
        Support.query([parkingLotId:visit.lot,vehicleTypeId:visit.result.parkingSession.vehicleTypeId]))
    Map day = AcceptanceDesktop.priceAt(rules,'12:00')
    Map night = AcceptanceDesktop.priceAt(rules,'22:00')
    BigDecimal due = 2 * day.basePrice + night.basePrice - paid.amount
    assert due > 0
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    Map account = NativeContext.account('partner_admin')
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
    WebUI.navigateToUrl(Support.web()+'/admin/swipe?mode=check-out')
    def lotButton = AcceptanceDesktop.css('Chọn bãi xe vận hành','button[aria-label="Chọn bãi xe vận hành"]')
    WebUI.waitForElementVisible(lotButton,Support.timeout())
    WebUI.click(lotButton)
    Map lot = UseCaseScenarios.expect('partner_admin','GET','/parking/parking-lots/'+visit.lot)
    def option = AcceptanceDesktop.xpath('Bãi đã tạo lượt QA',
        '//button[contains(normalize-space(.),'+Support.JSON.toJson(lot.code+' — '+lot.name)+')]')
    WebUI.waitForElementVisible(option,Support.timeout())
    WebUI.click(option)
    def uid = AcceptanceDesktop.css('UID thẻ QA','input[placeholder="Quẹt hoặc nhập UID thẻ"]')
    WebUI.setText(uid,visit.card.uid.toString())
    def fee = AcceptanceDesktop.xpath('Phí còn phải trả',AcceptanceDesktop.checkoutFeeXPath(due))
    WebUI.waitForElementVisible(fee,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    Map prepared = AcceptanceVisitor.prepareCheckout(visit)
    assert prepared.invoice.status == 'UNPAID' && prepared.invoice.finalAmount == due
    assert prepared.parkingSession.status == 'OPEN' && AcceptanceVisitor.read(visit).status == 'OPEN'
    assert LocalAcceptanceDb.checkoutEventCount(visit.id) == 0
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        try {
            AcceptanceVisitor.close(visit)
        } finally {
            NativeContext.finish(state,failure)
        }
    }
}
