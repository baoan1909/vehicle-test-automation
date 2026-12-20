import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.AcceptanceLot
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC07_UI_005_ChanKichHoatKhiThieuGia')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map fixture = AcceptanceLot.prepareWithoutPricing(state.fixtures)
    Map lot = fixture.lot
    String lotPath = fixture.lotPath
    Map readiness = fixture.readiness
    assert !readiness.ready && !readiness.catalogAndPricingReady
    assert readiness.missingItems.size() == 1 && readiness.missingItems[0].contains('giá đang hiệu lực')
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def rejected = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),'partner_admin','PATCH',lotPath + '/activate'))
    WS.verifyResponseStatusCode(rejected,409)
    assert Support.parse(rejected.responseBodyContent).message.contains(readiness.missingItems[0])

    Map account = NativeContext.account('partner_admin')
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440,1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),account.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'),account.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    String overview = Support.web() + '/admin/parking-lots?lotId=' + lot.id
    WebUI.navigateToUrl(overview)
    AcceptanceDesktop.waitForText('Cần xuất bản/áp dụng giá')
    AcceptanceDesktop.waitForText('Chưa thể kích hoạt')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    AcceptanceLot.publishPrice(state.fixtures,fixture)
    Map fixed = UseCaseScenarios.expect('partner_admin','GET',lotPath + '/activation-readiness')
    assert fixed.ready && fixed.catalogAndPricingReady && fixed.missingItems.isEmpty()
    WebUI.refresh()
    AcceptanceDesktop.waitForText('Đủ giá đang hiệu lực')
    def activate = AcceptanceDesktop.xpath('Kích hoạt bãi','//button[normalize-space(.)="Kích hoạt bãi"]')
    assert WebUI.waitForElementClickable(activate,Support.timeout())
    WebUI.click(activate)
    WebUI.click(AcceptanceDesktop.xpath('Xác nhận kích hoạt','//button[normalize-space(.)="Kích hoạt"]'))
    assert WebUI.waitForElementNotPresent(activate,Support.timeout())
    Map active = UseCaseScenarios.expect('partner_admin','GET',lotPath)
    assert active.status == 'ACTIVE'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        NativeContext.finish(state,failure)
    }
}
