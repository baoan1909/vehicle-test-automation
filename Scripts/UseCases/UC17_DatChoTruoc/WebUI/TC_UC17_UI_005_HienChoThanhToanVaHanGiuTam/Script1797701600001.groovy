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
import qa.AcceptanceDesktop
import qa.AcceptanceReservationForm
import qa.UseCaseData
import qa.LocalSepayFixture
import java.time.OffsetDateTime

def state = NativeContext.begin('TC_UC17_UI_005_HienChoThanhToanVaHanGiuTam')
Throwable failure = null
boolean opened = false
Map fixture = null
String license = null
OffsetDateTime submittedAfter = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    LocalSepayFixture.settings()
    URI webOrigin = URI.create(Support.web())
    assert webOrigin.host in ['localhost','127.0.0.1'] : 'Luồng đặt chỗ mô phỏng phải dùng frontend local.'
    fixture = AcceptanceReservationForm.findAvailableOption(true)
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440,1000)
    WebUI.navigateToUrl(Support.web() + '/parking-lots/' + fixture.lotId + '/reserve')
    def type = AcceptanceDesktop.css('Loại xe đặt chỗ','[aria-label="Loại xe đặt chỗ"]')
    WebUI.waitForElementVisible(type,Support.timeout())
    WebUI.click(type)
    def vehicle = AcceptanceDesktop.xpath('Loại xe còn chỗ',AcceptanceReservationForm.optionButton(
        'normalize-space(.)=' + Support.JSON.toJson(fixture.vehicleName)))
    WebUI.click(vehicle)
    def area = AcceptanceDesktop.css('Khu vực đặt chỗ','[aria-label="Khu vực đặt chỗ"]')
    WebUI.waitForElementVisible(area,Support.timeout())
    WebUI.click(area)
    def zone = AcceptanceDesktop.xpath('Khu vực còn chỗ',AcceptanceReservationForm.optionButton(
        'starts-with(normalize-space(.),' + Support.JSON.toJson(fixture.zoneName+' ·') + ')'))
    WebUI.click(zone)
    if (fixture.spaceCode) {
        def space = AcceptanceDesktop.xpath('Ô còn trống',AcceptanceReservationForm.availableSpace(fixture.spaceCode))
        WebUI.waitForElementVisible(space,Support.timeout())
        WebUI.click(space)
        WebUI.verifyTextPresent('Đã chọn: ' + fixture.spaceCode,false)
    }
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def plate = AcceptanceDesktop.xpath('Biển số','//label[normalize-space(text())="Biển số"]//input')
    WebUI.waitForElementVisible(plate,Support.timeout())
    license = UseCaseData.plate()
    WebUI.setText(plate,license)
    def submit = AcceptanceDesktop.xpath('Xác nhận và thanh toán','//button[starts-with(normalize-space(.),"Xác nhận và thanh toán")]')
    WebUI.waitForElementVisible(submit,Support.timeout())
    WebUI.verifyElementNotClickable(submit)
    WebUI.verifyTextPresent('Hãy hoàn tất thanh toán trong 10 phút sau khi xác nhận đặt.',false)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def policy = AcceptanceDesktop.xpath('Chấp nhận quy định','//label[.//span[contains(normalize-space(.),"Tôi đã đọc và đồng ý")]]//input[@type="checkbox"]')
    WebUI.click(policy)
    WebUI.verifyElementClickable(submit)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    submittedAfter = OffsetDateTime.now().minusSeconds(2)
    WebUI.click(submit)
    def waiting = AcceptanceDesktop.xpath('Đặt chỗ chờ thanh toán','//h2[normalize-space(.)="Chờ thanh toán"]')
    WebUI.waitForElementVisible(waiting,Support.timeout())
    def deadline = AcceptanceDesktop.xpath('Hạn thanh toán','//p[starts-with(normalize-space(.),"Hoàn tất thanh toán trước:")]//strong')
    WebUI.waitForElementVisible(deadline,Support.timeout())
    Map hold = LocalAcceptanceDb.findGuestReservation(fixture.lotId,license,submittedAfter)
    assert hold.status == 'PENDING_PAYMENT' && hold.invoice == 'UNPAID'
    assert hold.holdSeconds >= 598 && hold.holdSeconds <= 602
    String expected = WebUI.executeJavaScript(
        'return new Date(arguments[0]).toLocaleString("vi-VN", {timeZone:"Asia/Ho_Chi_Minh"})', [hold.deadline])
    WebUI.verifyMatch(WebUI.getText(deadline),expected,false)
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (opened) WebUI.closeBrowser()
        } finally {
            if (submittedAfter) {
                Map hold = LocalAcceptanceDb.findGuestReservation(fixture.lotId,license,submittedAfter)
                if (hold.status == 'PENDING_PAYMENT') LocalAcceptanceDb.expireReservationHold(hold.id)
            }
        }
    } finally {
        NativeContext.finish(state, failure)
    }
}
