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
import qa.AcceptanceVisitor
import qa.LocalAcceptanceDb

def state = NativeContext.begin('TC_UC19_API_014_HoaDonChuaTraKhongTuDongXeRa')
Throwable failure = null
Map visit = null
String paymentId = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    visit = AcceptanceVisitor.start(state.fixtures)
    Map prepared = AcceptanceVisitor.prepareCheckout(visit)
    assert prepared.parkingSession.status == 'OPEN'
    assert prepared.invoice.invoiceId && prepared.invoice.status == 'UNPAID'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/parking/parking-sessions/check-out/by-invoice?invoiceId=' + prepared.invoice.invoiceId
    def read = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),visit.role,'GET',path))
    WS.verifyResponseStatusCode(read,200)
    Map status = NativeContext.data(read)
    assert status.invoice.status == 'UNPAID' && status.parkingSession.status == 'OPEN'
    assert status.barrierAction != 'OPEN'
    assert AcceptanceVisitor.read(visit).status == 'OPEN'
    assert !LocalAcceptanceDb.hasCheckoutEvent(visit.id)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    paymentId = UUID.randomUUID().toString()
    LocalAcceptanceDb.addFailedCheckoutPayment(paymentId,visit.id,prepared.invoice.invoiceId,visit.plate)
    def afterDecline = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),visit.role,'GET',path))
    WS.verifyResponseStatusCode(afterDecline,200)
    Map declined = NativeContext.data(afterDecline)
    assert declined.invoice.status == 'UNPAID' && declined.parkingSession.status == 'OPEN'
    assert declined.barrierAction != 'OPEN'
    assert AcceptanceVisitor.read(visit).status == 'OPEN'
    assert !LocalAcceptanceDb.hasCheckoutEvent(visit.id)
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (paymentId) LocalAcceptanceDb.removeFailedCheckoutPayment(paymentId)
        } finally {
            AcceptanceVisitor.close(visit)
        }
    } finally {
        NativeContext.finish(state, failure)
    }
}
