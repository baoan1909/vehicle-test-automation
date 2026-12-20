import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import qa.UseCaseData

def state = NativeContext.begin('TC_UC07_UI_004_SuaVaCongBoSoDoQa')
Throwable failure = null
boolean opened = false
String root = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map lot = state.fixtures.newLot()
    Map type = UseCaseData.canonicalVehicleType()
    Map level = UseCaseScenarios.expect('partner_admin','POST','/parking-lots/' + lot.id + '/levels',
        [parkingLotId:lot.id,code:Support.unique(),name:'Tầng QA',displayOrder:1,elevation:0,floorHeight:3,
         canvasWidth:1000,canvasHeight:800],201)
    state.fixtures.track('level',level.parkingLevelId)
    Map zone = UseCaseScenarios.expect('partner_admin','POST','/parking/zones',
        [parkingLotId:lot.id,parkingLevelId:level.parkingLevelId,name:'Khu bố cục QA',vehicleTypeId:type.vehicleTypeId,
         vehicleTypeIds:[type.vehicleTypeId],capacity:0,trackingMode:'SPACE'],201)
    state.fixtures.track('zone',zone.zoneId)
    root = '/parking/zones/' + zone.zoneId + '/layout'
    Map draft = UseCaseScenarios.expect('partner_admin','POST',root + '/draft',null,201)
    assert draft.items.isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)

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
    String webPath = '/admin/parking-layouts?lotId=' + lot.id + '&levelId=' + level.parkingLevelId + '&zoneId=' + zone.zoneId
    WebUI.navigateToUrl(Support.web() + webPath)
    def add = AcceptanceDesktop.xpath('Thêm ô trên bảng vẽ','//button[normalize-space(.)="Ô đỗ"]')
    WebUI.waitForElementClickable(add,Support.timeout())
    WebUI.click(add)
    def marker = AcceptanceDesktop.xpath('Ô vừa tạo','//*[local-name()="title"][starts-with(text(),"A-01 (")]/parent::*')
    WebUI.waitForElementVisible(marker,Support.timeout())
    WebUI.doubleClick(marker)
    def code = AcceptanceDesktop.xpath('Mã ô','//label[.//span[normalize-space(.)="Mã ô"]]//input')
    def position = AcceptanceDesktop.xpath('Tọa độ X','//label[.//span[normalize-space(.)="X (px)"]]//input')
    WebUI.waitForElementVisible(code,Support.timeout())
    WebUI.setText(position,'180')
    def save = AcceptanceDesktop.xpath('Lưu draft','//button[normalize-space(.)="Lưu draft"]')
    WebUI.click(save)
    def savedMessage = AcceptanceDesktop.xpath('Draft đã lưu','//span[starts-with(normalize-space(.),"Draft revision") and contains(.,"Đã lưu")]')
    assert WebUI.waitForElementVisible(savedMessage,Support.timeout())
    Map saved = UseCaseScenarios.expect('partner_admin','GET',root + '/draft')
    assert saved.draftRevision > draft.draftRevision
    assert saved.items.size() == 1 && saved.items[0].spaceCode == 'A-01'
    assert saved.items[0].x == 180
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def publish = AcceptanceDesktop.xpath('Xuất bản','//button[normalize-space(.)="Xuất bản"]')
    WebUI.click(publish)
    def confirm = AcceptanceDesktop.xpath('Xác nhận xuất bản','//button[normalize-space(.)="Xác nhận xuất bản"]')
    WebUI.waitForElementClickable(confirm,Support.timeout())
    WebUI.click(confirm)
    def publishedMessage = AcceptanceDesktop.xpath('Đã xuất bản','//*[starts-with(normalize-space(text()),"Đã xuất bản phiên bản")]')
    assert WebUI.waitForElementVisible(publishedMessage,Support.timeout())
    WebUI.refresh()
    Map published = UseCaseScenarios.expect('partner_admin','GET',root + '/published')
    assert published.version && published.items.size() == 1
    assert published.items[0].spaceCode == 'A-01' && published.items[0].x == 180
    def publishedPanel = AcceptanceDesktop.xpath('Phiên bản hiển thị sau khi tải lại',
        '//strong[normalize-space(.)=' + Support.JSON.toJson('Sơ đồ phát hành · Phiên bản ' + published.version.longValue()) + ']')
    assert WebUI.waitForElementVisible(publishedPanel,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        try {
            if (root) {
                Map draftNow = Support.api('partner_admin','GET',root + '/draft')
                if (draftNow.status == 200) {
                    Map current = Support.expect(draftNow,200)
                    UseCaseScenarios.expect('partner_admin','DELETE',root + '/draft?expectedDraftRevision=' + current.draftRevision.longValue())
                }
            }
        } finally {
            NativeContext.finish(state,failure)
        }
    }
}
