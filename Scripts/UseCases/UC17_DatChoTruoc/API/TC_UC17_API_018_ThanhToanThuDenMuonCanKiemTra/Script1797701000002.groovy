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

def state = NativeContext.begin('TC_UC17_API_018_ThanhToanThuDenMuonCanKiemTra')
Throwable failure = null
Map reservation = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map fixture = LocalSepayFixture.settings()
    reservation = LocalSepayFixture.reserve(state.fixtures)
    LocalAcceptanceDb.expireReservationHold(reservation.id.toString())
    Map overdue = UseCaseScenarios.readReservation(reservation)
    assert java.time.Instant.parse(overdue.paymentHoldExpiresAt).isBefore(java.time.Instant.now())
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    LocalSepayFixture.notifyPaid(fixture,reservation.payment.transactionRef,reservation.data.prepaidAmount)
    Map review = UseCaseScenarios.readReservation(reservation)
    assert review.status == 'PAYMENT_REVIEW'
    assert review.checkInDeadline == null && review.checkedInAt == null
    CustomKeywords.'qa.StepTrace.passed'(2)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        LocalSepayFixture.release(reservation)
    } finally {
        NativeContext.finish(state, failure)
    }
}
