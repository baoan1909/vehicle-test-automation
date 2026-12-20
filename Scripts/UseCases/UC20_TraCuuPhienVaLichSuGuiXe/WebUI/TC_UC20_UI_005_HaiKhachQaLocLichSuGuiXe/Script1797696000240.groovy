import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceCustomerData
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def state = NativeContext.begin('TC_UC20_UI_005_HaiKhachQaLocLichSuGuiXe')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map first = UseCaseScenarios.activeOwnedSubscription(true)
    Map fixture = AcceptanceCustomerData.require()
    String other = AcceptanceCustomerData.APPROVED
    Map otherTicket = UseCaseScenarios.expect(other, 'GET', '/access-control/subscriptions/' + fixture.subscriptionId)
    Map otherVehicle = UseCaseScenarios.expect(other, 'GET', '/people/customer-vehicles/' + fixture.vehicleId)
    Map second = [id:fixture.subscriptionId, data:otherTicket, vehicle:[data:otherVehicle]]
    assert first.id != second.id && otherTicket.customerVehicleId == fixture.vehicleId
    assert first.data.status == 'ACTIVE' && otherTicket.status == 'ACTIVE'
    String firstPlate = first.vehicle.data.licensePlate
    String secondPlate = otherVehicle.licensePlate
    assert firstPlate != secondPlate
    Map firstSession = UseCaseScenarios.admission(state.fixtures, first)
    Map secondSession = UseCaseScenarios.admission(state.fixtures, second, other)
    UseCaseScenarios.checkout(firstSession)
    UseCaseScenarios.checkout(secondSession)
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    def filter = findTestObject('WebUI/UC20/customer_parking_history/input_Bien_so_ma_phien_the_5cfab5')
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map firstAccount = NativeContext.account('customer')
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), firstAccount.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), firstAccount.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/customer/parking-history')
    WebUI.waitForElementVisible(filter, Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.setText(filter, firstPlate)
    assert AcceptanceCustomerData.awaitHistoryRows(firstPlate, false) == true
    WebUI.verifyTextPresent('Đã hoàn tất', false)
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    WebUI.setText(filter, secondPlate)
    assert AcceptanceCustomerData.awaitHistoryRows(firstPlate, true) == true
    WebUI.verifyTextPresent('Chưa có phiên gửi xe phù hợp với bộ lọc.', false)
    WebUI.closeBrowser()
    opened = false
    CustomKeywords.'qa.StepTrace.passed'(4)

    CustomKeywords.'qa.StepTrace.start'(5)
    Map secondAccount = NativeContext.account(other)
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440, 1000)
    WebUI.navigateToUrl(Support.web() + '/login')
    WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), Support.timeout())
    WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'), secondAccount.username.toString())
    WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'), secondAccount.password.toString())
    WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
    assert AcceptanceCustomerData.awaitBrowserSession() == true
    WebUI.navigateToUrl(Support.web() + '/customer/parking-history')
    WebUI.waitForElementVisible(filter, Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(5)

    CustomKeywords.'qa.StepTrace.start'(6)
    WebUI.setText(filter, secondPlate)
    assert AcceptanceCustomerData.awaitHistoryRows(secondPlate, false) == true
    WebUI.verifyTextPresent('Đã hoàn tất', false)
    CustomKeywords.'qa.StepTrace.passed'(6)

    CustomKeywords.'qa.StepTrace.start'(7)
    WebUI.setText(filter, firstPlate)
    assert AcceptanceCustomerData.awaitHistoryRows(secondPlate, true) == true
    WebUI.verifyTextPresent('Chưa có phiên gửi xe phù hợp với bộ lọc.', false)
    CustomKeywords.'qa.StepTrace.passed'(7)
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
