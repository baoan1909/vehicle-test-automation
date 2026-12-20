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

def state = NativeContext.begin('TC_UC17_UI_004_ChanDatChoKhiChuaDongYQuyDinh')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map fixture = AcceptanceReservationForm.findAvailableOption()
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
    WebUI.setText(plate,UseCaseData.plate())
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
