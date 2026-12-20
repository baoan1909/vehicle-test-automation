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

def nativeState = NativeContext.begin('TC_UC02_API_012_GioiHanQuyenHoSoChuaDuyet')
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map noProfile = AcceptanceCustomerData.require(AcceptanceCustomerData.NO_PROFILE)
    def profileResponse = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        AcceptanceCustomerData.NO_PROFILE, 'GET', '/iam/accounts/current-access'))
    WS.verifyResponseStatusCode(profileResponse, 200)
    WS.verifyElementPropertyValue(profileResponse, 'data.accountId', noProfile.accountId)
    WS.verifyElementPropertyValue(profileResponse, 'data.onboardingRequired', true)
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def missing = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        AcceptanceCustomerData.NO_PROFILE, 'GET', '/people/customer-vehicles/me'))
    WS.verifyResponseStatusCode(missing, 403)
    WS.verifyElementPropertyValue(missing, 'success', false)
    assert NativeContext.data(missing).status == 403
    assert !NativeContext.data(missing).containsKey('customerVehicleId')
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    Map pending = AcceptanceCustomerData.require(AcceptanceCustomerData.PENDING)
    def pendingResponse = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        AcceptanceCustomerData.PENDING, 'GET', '/operations/approval-requests/customer-onboarding/me'))
    WS.verifyResponseStatusCode(pendingResponse, 200)
    WS.verifyElementPropertyValue(pendingResponse, 'data.request.approvalRequestId', pending.approvalId)
    WS.verifyElementPropertyValue(pendingResponse, 'data.request.approvalRequestStatus', 'PENDING')
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    def waiting = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        AcceptanceCustomerData.PENDING, 'GET', '/people/customer-vehicles/me'))
    WS.verifyResponseStatusCode(waiting, 403)
    WS.verifyElementPropertyValue(waiting, 'success', false)
    assert NativeContext.data(waiting).status == 403
    assert !NativeContext.data(waiting).containsKey('customerVehicleId')
    CustomKeywords.'qa.StepTrace.passed'(4)

} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
