import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.AcceptanceWorkforce
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseData
import qa.UseCaseScenarios
import java.time.LocalDate
import java.time.ZoneId

def state = NativeContext.begin('TC_UC10_UI_003_PhanCaQaVaXemLichNhanVien')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    LocalDate day = LocalDate.parse(Support.nextMonday()).plusDays(2)
    def start = day.atTime(9,0).atZone(ZoneId.of('Asia/Ho_Chi_Minh')).toInstant()
    Map selection = AcceptanceWorkforce.findAssignment(start,start.plusSeconds(7200))
    Map lot = selection.lot
    Map employee = UseCaseScenarios.expect('partner_admin','GET','/people/employees/' + selection.employee.employeeId)
    Map lane = UseCaseData.lane('IN',lot.parkingLotId)
    Map gate = UseCaseScenarios.expect('partner_admin','GET','/parking/gates/' + lane.gateId)
    Map shift = UseCaseScenarios.expect('partner_admin','POST','/operations/shifts',
        [parkingLotId:lot.parkingLotId,name:'Ca QA ' + Support.unique(),
         startTime:start.toString(),endTime:start.plusSeconds(7200).toString(),note:'QA isolated schedule'],201)
    state.fixtures.track('shift',shift.shiftId)
    assert shift.status == 'DRAFT' && shift.parkingLotId == lot.parkingLotId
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
    WebUI.navigateToUrl(Support.web() + '/admin/shifts')
    def lotFilter = AcceptanceDesktop.css('Lọc bãi','[aria-label="Bãi xe"]')
    WebUI.waitForElementVisible(lotFilter,Support.timeout())
    WebUI.click(lotFilter)
    WebUI.click(AcceptanceDesktop.xpath('Bãi được phân công',AcceptanceDesktop.selectOption(lot.code + ' - ' + lot.name)))
    WebUI.click(AcceptanceDesktop.css('Lịch tuần sau','button[aria-label="Tuần sau"]'))
    def card = AcceptanceDesktop.xpath('Ca QA trên lịch','//button[.//span[normalize-space(.)=' +
        Support.JSON.toJson(shift.name) + ']]')
    WebUI.waitForElementClickable(card,Support.timeout())
    WebUI.click(card)
    WebUI.click(AcceptanceDesktop.css('Danh sách nhân viên','[aria-label="Nhân viên"]'))
    String employeeName = AcceptanceWorkforce.employeeName(employee)
    WebUI.click(AcceptanceDesktop.xpath('Nhân viên QA',AcceptanceDesktop.selectOption(employeeName)))
    WebUI.click(AcceptanceDesktop.css('Danh sách cổng','[aria-label="Cổng"]'))
    String gateName = gate.code + ' - ' + gate.name
    WebUI.click(AcceptanceDesktop.xpath('Cổng vào của ca',AcceptanceDesktop.selectOption(gateName)))
    def submit = AcceptanceDesktop.xpath('Xác nhận phân công','//button[normalize-space(.)="Thêm phân công"]')
    WebUI.click(submit)
    AcceptanceDesktop.waitForText('Đã thêm phân công ca trực.')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    String path = '/operations/shifts/' + shift.shiftId
    List assignments = Support.list('partner_admin',path + '/assignments?status=DRAFT')
    Map entry = assignments.find { it.employeeId == employee.employeeId && it.gateId == gate.gateId }
    assert entry && entry.shiftId == shift.shiftId
    Map scheduled = UseCaseScenarios.expect('partner_admin','PATCH',path + '/approve',[acknowledgeStaffShortage:true])
    assert scheduled.status == 'SCHEDULED'
    String date = day.toString()
    List calendar = Support.list(selection.alias,'/operations/shift-assignments/me?' + Support.query([fromDate:date,toDate:date]))
    Map own = calendar.find { it.shiftId == shift.shiftId }
    assert own && own.parkingLotId == lot.parkingLotId && own.shiftStatus == 'SCHEDULED'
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
