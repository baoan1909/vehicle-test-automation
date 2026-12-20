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

def state = NativeContext.begin('TC_UC25_API_014_DoiSoatChiSoBaiQa')
Throwable failure = null
Map data = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map lot = state.fixtures.newLot()
    def day = java.time.LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).minusDays(2)
    data = LocalAcceptanceDb.dashboardFixture(lot.id.toString(), day)
    String path = '/dashboard/overview?parkingLotId=' + lot.id + '&fromDate=' + day + '&toDate=' + day
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def overview = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', path))
    WS.verifyResponseStatusCode(overview, 200)
    Map actual = NativeContext.data(overview)
    assert actual.checkInCount.value == 2
    assert actual.checkOutCount.value == 1
    assert actual.currentParkingCount.value == 1
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    assert actual.totalRevenue.value == 30000
    def unpaid = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', '/billing/invoices/' + data.unpaid))
    WS.verifyResponseStatusCode(unpaid, 200)
    WS.verifyElementPropertyValue(unpaid, 'data.status', 'UNPAID')
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (data != null) LocalAcceptanceDb.removeDashboardFixture(data)
    } finally {
        NativeContext.finish(state, failure)
    }
}
