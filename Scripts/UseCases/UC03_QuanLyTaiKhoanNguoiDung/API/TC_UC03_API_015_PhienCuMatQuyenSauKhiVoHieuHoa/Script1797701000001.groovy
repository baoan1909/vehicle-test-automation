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
import qa.AcceptancePartnerData

def state = NativeContext.begin('TC_UC03_API_015_PhienCuMatQuyenSauKhiVoHieuHoa')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map fixture = state.fixtures.registerPartner()
    String token = AcceptancePartnerData.verifiedToken(fixture)
    String own = '/iam/partner-registrations/me'
    String account = '/iam/accounts/provisioned/' + fixture.data.accountId
    String detail = '/iam/partner-registrations/' + fixture.data.approvalRequestId
    UseCaseScenarios.expect('system_admin','POST',detail + '/reject',[note:'QA lifecycle test',expectedReviewRevision:0])
    def permitted = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'anonymous','GET',own,null,token))
    WS.verifyResponseStatusCode(permitted,200)
    WS.verifyElementPropertyValue(permitted,'data.approvalRequestId',fixture.data.approvalRequestId)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def changed = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),'system_admin','PATCH',
        account + '/status',[status:'DISABLED',reason:'QA old session after account status change']))
    WS.verifyResponseStatusCode(changed,200)
    def read = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'system_admin','GET',account))
    WS.verifyResponseStatusCode(read,200)
    WS.verifyElementPropertyValue(read,'data.account.accountStatus','DISABLED')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def denied = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'anonymous','GET',own,null,token))
    assert denied.statusCode in [401,403]
    Map response = Support.parse(denied.responseBodyContent)
    assert response.data?.approvalRequestId == null
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state, failure)
}
