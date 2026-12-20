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
import qa.LocalSepayFixture
import qa.LocalAcceptanceDb
import qa.AcceptanceVisitor

def state = NativeContext.begin('TC_UC23_API_016_DungLaiGiaoDichChoSepayQa')
Throwable failure = null
Map visit = null
Map instructions = null
Map fixture = null
Object amount = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    fixture = LocalSepayFixture.settings()
    visit = AcceptanceVisitor.start(state.fixtures)
    Map prepared = AcceptanceVisitor.prepareCheckout(visit)
    amount = prepared.invoice.finalAmount
    assert prepared.invoice.status == 'UNPAID' && prepared.parkingSession.status == 'OPEN'
    String invoiceId = prepared.invoice.invoiceId
    String path = '/billing/invoices/' + invoiceId + '/payments/sepay'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def first = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),visit.role,'POST',path))
    WS.verifyResponseStatusCode(first,201)
    Map payment = NativeContext.data(first)
    instructions = payment
    assert payment.paymentId && payment.invoiceId == invoiceId && payment.transactionRef && payment.qrCodeUrl
    def repeat = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),visit.role,'POST',path))
    WS.verifyResponseStatusCode(repeat,201)
    WS.verifyElementPropertyValue(repeat,'data.paymentId',payment.paymentId)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map after = UseCaseScenarios.expect(visit.role,'GET','/parking/parking-sessions/check-out/by-invoice?invoiceId=' + invoiceId)
    assert after.invoice.status == 'UNPAID' && after.parkingSession.status == 'OPEN' && after.barrierAction != 'OPEN'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (instructions != null && visit != null && AcceptanceVisitor.read(visit)?.status == 'OPEN') {
            LocalSepayFixture.notifyPaid(fixture,instructions.transactionRef,amount)
        }
        AcceptanceVisitor.close(visit)
    } finally {
        NativeContext.finish(state, failure)
    }
}
