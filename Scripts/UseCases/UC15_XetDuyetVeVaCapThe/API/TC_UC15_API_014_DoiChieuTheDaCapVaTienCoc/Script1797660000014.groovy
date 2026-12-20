import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceFixtures
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC15_API_014_DoiChieuTheDaCapVaTienCoc')
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map fixture = AcceptanceFixtures.ensureIssuedPhysicalCard()
    assert fixture.subscriptionId && fixture.qaPhysicalCardId && fixture.qaPhysicalCardInvoiceId
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    def ticketRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET',
        '/access-control/subscriptions/' + fixture.subscriptionId, null, null, [:])
    def ticketResponse = WS.sendRequest(ticketRequest)
    WS.verifyResponseStatusCode(ticketResponse, 200)
    WS.verifyElementPropertyValue(ticketResponse, 'data.physicalCardStatus', 'ASSIGNED')
    WS.verifyElementPropertyValue(ticketResponse, 'data.cardId', fixture.qaPhysicalCardId)
    Map ticket = NativeContext.data(ticketResponse)
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def invoiceRequest = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET',
        '/billing/invoices/' + fixture.qaPhysicalCardInvoiceId, null, null, [:])
    def invoiceResponse = WS.sendRequest(invoiceRequest)
    WS.verifyResponseStatusCode(invoiceResponse, 200)
    WS.verifyElementPropertyValue(invoiceResponse, 'data.status', 'PAID')
    WS.verifyElementPropertyValue(invoiceResponse, 'data.subscriptionId', fixture.subscriptionId)
    WS.verifyElementPropertyValue(invoiceResponse, 'data.parkingLotId', ticket.parkingLotId)
    Map invoice = NativeContext.data(invoiceResponse)
    assert invoice.paidAt
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    List payments = invoice.payments.findAll { it.status == 'SUCCESS' && it.paymentMethod == 'CASH' }
    assert payments.size() == 1
    assert payments.first().invoiceId == invoice.invoiceId
    BigDecimal paymentAmount = new BigDecimal(payments.first().amount.toString())
    assert paymentAmount > 0 && paymentAmount.compareTo(new BigDecimal(invoice.finalAmount.toString())) == 0
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
