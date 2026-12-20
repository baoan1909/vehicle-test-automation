import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptancePartnerData
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def state = NativeContext.begin('TC_UC06_API_010_XetDuyetDungPhienBan')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def fixture = state.fixtures.registerPartner()
    def token = AcceptancePartnerData.verifiedToken(fixture)
    def path = '/iam/partner-registrations/' + fixture.data.approvalRequestId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def before = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'system_admin', 'GET', path))
    WS.verifyResponseStatusCode(before, 200)
    Map prior = NativeContext.data(before)
    assert prior.status == 'PENDING' && prior.reviewRevision == 0
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def address = [provinceCode:'01', wardCode:'00004', addressDetail:'2 QA Test Street']
    def updatedName = 'QA Updated ' + fixture.payload.organizationCode
    def body = [fullName:'QA Revised Applicant', dateOfBirth:'1990-01-01', gender:'Nam',
        phoneNumber:fixture.payload.phoneNumber, identifyCard:'0' + System.nanoTime().toString().takeRight(11),
        structuredAddress:address, organizationCode:fixture.payload.organizationCode,
        organizationName:updatedName, organizationAddress:address]
    def update = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),
        'anonymous', 'POST', '/iam/accounts/onboarding', body, token))
    WS.verifyResponseStatusCode(update, 200)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def after = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'system_admin', 'GET', path))
    WS.verifyResponseStatusCode(after, 200)
    Map current = NativeContext.data(after)
    assert current.status == 'PENDING' && current.reviewRevision == prior.reviewRevision + 1
    assert current.organizationName == updatedName && current.updatedAt
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    def stale = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'system_admin',
        'POST', path + '/approve', [note:'QA stale browser', expectedReviewRevision:prior.reviewRevision]))
    WS.verifyResponseStatusCode(stale, 409)
    def check = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'system_admin', 'GET', path))
    WS.verifyResponseStatusCode(check, 200)
    assert NativeContext.data(check).status == 'PENDING'
    assert NativeContext.data(check).reviewRevision == current.reviewRevision
    CustomKeywords.'qa.StepTrace.passed'(5)
} catch (Throwable problem) {
    failure = problem
} finally {
    NativeContext.finish(state, failure)
}
