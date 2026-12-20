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

def state = NativeContext.begin('TC_UC18_API_017_VangLaiGhiNhanAnhVaoVaRa')
Throwable failure = null
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    visit = AcceptanceVisitor.start(state.fixtures)
    Map entry = visit.result
    assert entry.parkingSession.status == 'OPEN'
    assert entry.parkingEvent.parkingSessionId == visit.id
    assert entry.parkingEvent.eventType == 'CHECK_IN'
    assert entry.parkingEvent.licensePlateImagePath && entry.parkingEvent.vehicleImagePath && entry.parkingEvent.personImagePath
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map prepared = AcceptanceVisitor.prepareCheckout(visit)
    Map exited = AcceptanceVisitor.settleCheckout(visit,prepared)
    assert exited.parkingSession.status == 'CLOSED'
    assert exited.parkingEvent.parkingSessionId == visit.id
    assert exited.parkingEvent.eventType == 'CHECK_OUT'
    assert exited.parkingEvent.licensePlateImagePath && exited.parkingEvent.vehicleImagePath && exited.parkingEvent.personImagePath
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map card = UseCaseScenarios.expect('partner_admin','GET','/access-control/cards/'+visit.card.cardId)
    assert card.status == 'AVAILABLE'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        AcceptanceVisitor.close(visit)
    } finally {
        NativeContext.finish(state, failure)
    }
}
