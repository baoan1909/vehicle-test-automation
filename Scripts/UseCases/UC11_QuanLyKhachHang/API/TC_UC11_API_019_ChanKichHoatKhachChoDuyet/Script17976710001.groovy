import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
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

def nativeState = NativeContext.begin('TC_UC11_API_019_ChanKichHoatKhachChoDuyet')
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map target = AcceptanceCustomerData.require(AcceptanceCustomerData.PENDING)
    String path = '/people/customers/' + target.customerId
    def read = NativeContext.request(findTestObject('API/Shared/GET'), 'system_admin', 'GET', path)
    def before = WS.sendRequest(read)
    WS.verifyResponseStatusCode(before, 200)
    Map original = NativeContext.data(before)
    assert original.customerId == target.customerId
    assert original.status != 'ACTIVE' && original.approvalStatus != 'APPROVED'
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def activate = NativeContext.request(findTestObject('API/Shared/PATCH'), 'system_admin', 'PATCH', path + '/activate')
    def denial = WS.sendRequest(activate)
    WS.verifyResponseStatusCode(denial, 400)
    assert Support.parse(denial.responseBodyContent).message?.contains('Only APPROVED customer')
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def after = WS.sendRequest(read)
    WS.verifyResponseStatusCode(after, 200)
    WS.verifyElementPropertyValue(after, 'data.status', original.status)
    WS.verifyElementPropertyValue(after, 'data.approvalStatus', original.approvalStatus)
    CustomKeywords.'qa.StepTrace.passed'(3)

} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
