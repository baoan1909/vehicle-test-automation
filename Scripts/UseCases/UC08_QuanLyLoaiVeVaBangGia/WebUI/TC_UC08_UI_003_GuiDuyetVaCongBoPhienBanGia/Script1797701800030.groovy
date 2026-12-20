import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.AcceptancePriceRevision
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC08_UI_003_GuiDuyetVaCongBoPhienBanGia')
Throwable failure = null
Map fixture = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    fixture = AcceptancePriceRevision.prepare(state.fixtures)
    String context = '?parkingLotId=' + fixture.lot.id
    def edit = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PUT'),'partner_admin','PUT',
        fixture.path + context,[expectedRevision:fixture.revision.revision,fields:[basePrice:'23456']]))
    WS.verifyResponseStatusCode(edit,200)
    Map saved = NativeContext.data(edit)
    Map pending = UseCaseScenarios.expect('partner_admin','POST',fixture.path + '/submit' + context,
        [expectedRevision:saved.revision,note:'QA price approval'])
    Map read = UseCaseScenarios.expect('partner_admin','GET',fixture.path)
    assert read.state == 'PENDING' && read.parkingLotId == fixture.lot.id
    assert read.revision == pending.revision && read.fields.basePrice == '23456'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def denied = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'parking_manager','GET',fixture.path))
    assert denied.statusCode in [403,404]
    def old = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'partner_admin','POST',
        fixture.path + '/publish' + context,[expectedRevision:saved.revision,note:'QA old revision']))
    WS.verifyResponseStatusCode(old,409)
    assert UseCaseScenarios.expect('partner_admin','GET',fixture.path).state == 'PENDING'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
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
    WebUI.navigateToUrl(Support.web() + '/admin/price-rules?parkingLotId=' + fixture.lot.id)
    def pendingFilter = AcceptanceDesktop.xpath('Chờ duyệt','//button[starts-with(normalize-space(.),"Chờ duyệt (")]')
    WebUI.click(pendingFilter)
    def row = AcceptanceDesktop.xpath('Mở bản chờ của quy tắc QA','//tr[.//td[contains(normalize-space(.),' +
        Support.JSON.toJson(fixture.name) + ')]]//button[normalize-space(.)="Duyệt và xuất bản"]')
    WebUI.waitForElementVisible(row,Support.timeout())
    WebUI.click(row)
    long revision = pending.revision.longValue()
    def version = AcceptanceDesktop.xpath('Phiên bản duyệt','//p[starts-with(normalize-space(.),' +
        Support.JSON.toJson('Phiên bản ' + revision + '.') + ')]')
    WebUI.waitForElementVisible(version,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def button = AcceptanceDesktop.xpath('Duyệt bản mới','//button[normalize-space(.)="Duyệt và xuất bản" and not(ancestor::tr)]')
    WebUI.click(button)
    WebUI.waitForElementNotPresent(button,Support.timeout())
    Map published = UseCaseScenarios.expect('partner_admin','GET',fixture.path)
    assert published.state == 'PUBLISHED' && published.approvedBy && published.publishedId
    Map active = UseCaseScenarios.expect('partner_admin','GET',AcceptancePriceRevision.RULES + '/' + published.publishedId)
    assert active.lifecycleStatus == 'ACTIVE' && active.basePrice == 23456
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        try {
            AcceptancePriceRevision.cleanup(state.fixtures,fixture)
        } finally {
            NativeContext.finish(state,failure)
        }
    }
}
