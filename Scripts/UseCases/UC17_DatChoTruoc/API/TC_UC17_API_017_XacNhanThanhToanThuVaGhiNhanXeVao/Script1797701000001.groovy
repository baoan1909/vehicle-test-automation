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

def state = NativeContext.begin('TC_UC17_API_017_XacNhanThanhToanThuVaGhiNhanXeVao')
Throwable failure = null
Map reservation = null
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map fixture = LocalSepayFixture.settings()
    reservation = LocalSepayFixture.reserve(state.fixtures)
    assert reservation.data.status == 'PENDING_PAYMENT' && reservation.payment.transactionRef
    Map invoice = UseCaseScenarios.invoice(reservation.data.invoiceId.toString())
    assert invoice.status == 'UNPAID'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    LocalSepayFixture.notifyPaid(fixture,reservation.payment.transactionRef,reservation.data.prepaidAmount)
    Map held = UseCaseScenarios.readReservation(reservation)
    assert held.status == 'HELD' && held.qrPayload
    assert java.time.Instant.parse(held.checkInDeadline) == java.time.Instant.parse(held.paidAt).plusSeconds(3600)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    visit = AcceptanceVisitor.start(state.fixtures,held)
    Map used = UseCaseScenarios.readReservation(reservation)
    assert used.status == 'CHECKED_IN'
    assert LocalAcceptanceDb.reservationLinked(reservation.id.toString(),visit.id.toString())
    assert visit.result.parkingSession.status == 'OPEN'
    assert visit.result.parkingSession.parkingLotId == used.parkingLotId
    assert visit.result.parkingSession.zoneId == used.zoneId
    assert visit.result.parkingEvent.parkingSessionId == visit.id
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try { AcceptanceVisitor.close(visit) } finally { LocalSepayFixture.release(reservation) }
    } finally {
        NativeContext.finish(state, failure)
    }
}
