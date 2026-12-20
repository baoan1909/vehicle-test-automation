import qa.AcceptanceVisitor
import qa.LocalAcceptanceDb
import qa.LocalSepayFixture
import qa.NativeContext
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC19_API_016_DoiSoatTienDatChoKhiXeRaQuaNgay')
Throwable failure = null
Map reservation = null
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map simulation = LocalSepayFixture.settings()
    reservation = LocalSepayFixture.reserve(state.fixtures)
    LocalSepayFixture.notifyPaid(simulation,reservation.payment.transactionRef,reservation.data.prepaidAmount)
    Map held = UseCaseScenarios.readReservation(reservation)
    visit = AcceptanceVisitor.start(state.fixtures,held)
    Map price = LocalAcceptanceDb.moveQaReservationPaymentBack(reservation.id,visit.id,visit.plate)
    BigDecimal due = 2 * price.dayPrice + price.nightPrice - price.prepaidAmount
    assert due > 0
    assert visit.result.parkingSession.status == 'OPEN'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map quote = AcceptanceVisitor.prepareCheckout(visit)
    assert quote.parkingSession.status == 'OPEN' && quote.invoice.status == 'UNPAID'
    assert quote.invoice.finalAmount == due && quote.barrierAction != 'OPEN'
    String invoice = quote.invoice.invoiceId
    Map again = AcceptanceVisitor.prepareCheckout(visit)
    assert again.invoice.invoiceId == invoice && again.invoice.finalAmount == due
    assert LocalAcceptanceDb.checkoutEventCount(visit.id) == 0
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map exit = AcceptanceVisitor.settleCheckout(visit,quote)
    assert exit.parkingSession.status == 'CLOSED' && exit.invoice.status == 'PAID'
    assert exit.parkingEvent.eventType == 'CHECK_OUT' && exit.parkingEvent.parkingSessionId == visit.id
    assert exit.parkingEvent.licensePlateImagePath && exit.parkingEvent.vehicleImagePath && exit.parkingEvent.personImagePath
    assert LocalAcceptanceDb.checkoutEventCount(visit.id) == 1
    Map card = UseCaseScenarios.expect('partner_admin','GET','/access-control/cards/' + visit.card.cardId)
    assert card.status == 'AVAILABLE'
    if (exit.parkingSession.parkingSpaceId) {
        Map space = UseCaseScenarios.expect(visit.role,'GET','/parking/spaces/' + exit.parkingSession.parkingSpaceId)
        assert space.status == 'AVAILABLE'
    }
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            AcceptanceVisitor.close(visit)
        } finally {
            LocalSepayFixture.release(reservation)
        }
    } finally {
        NativeContext.finish(state,failure)
    }
}
