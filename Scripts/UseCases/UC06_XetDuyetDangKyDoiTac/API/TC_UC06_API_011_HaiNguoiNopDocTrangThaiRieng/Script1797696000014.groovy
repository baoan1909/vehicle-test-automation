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

def state = NativeContext.begin('TC_UC06_API_011_HaiNguoiNopDocTrangThaiRieng')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def first = state.fixtures.registerPartner()
    def second = state.fixtures.registerPartner()
    def firstToken = AcceptancePartnerData.verifiedToken(first)
    def secondToken = AcceptancePartnerData.verifiedToken(second)
    assert first.data.approvalRequestId != second.data.approvalRequestId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def note = 'QA review decision for applicant one'
    def denied = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'system_admin',
        'POST', '/iam/partner-registrations/' + first.data.approvalRequestId + '/reject',
        [note:note, expectedReviewRevision:0]))
    WS.verifyResponseStatusCode(denied, 200)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def ownPath = '/iam/partner-registrations/me'
    def firstView = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        'anonymous', 'GET', ownPath, null, firstToken))
    WS.verifyResponseStatusCode(firstView, 200)
    Map rejected = NativeContext.data(firstView)
    assert rejected.approvalRequestId == first.data.approvalRequestId && rejected.status == 'REJECTED'
    assert rejected.note == note
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def secondView = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),
        'anonymous', 'GET', ownPath, null, secondToken))
    WS.verifyResponseStatusCode(secondView, 200)
    Map pending = NativeContext.data(secondView)
    assert pending.approvalRequestId == second.data.approvalRequestId && pending.status == 'PENDING'
    assert pending.note != note
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
} finally {
    NativeContext.finish(state, failure)
}
