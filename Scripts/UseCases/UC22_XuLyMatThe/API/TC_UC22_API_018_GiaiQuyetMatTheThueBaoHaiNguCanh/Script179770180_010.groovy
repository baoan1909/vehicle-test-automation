import qa.AcceptanceLostSubscription
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC22_API_018_GiaiQuyetMatTheThueBaoHaiNguCanh')
Throwable failure = null
Map created = [:]
List reports = []
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    AcceptanceLostSubscription.prepare(state.fixtures,created)
    assert created.subscription.status == 'ACTIVE' && created.subscription.cardId == created.card.cardId
    Map visit = AcceptanceLostSubscription.admit(state.fixtures,created)
    created.visit = visit.parkingSession
    assert created.visit.status == 'OPEN' && created.visit.cardId == created.card.cardId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map inside = AcceptanceLostSubscription.report([parkingSessionId:created.visit.parkingSessionId],
        'QA thuê bao trong bãi',reports)
    assert inside.lostCardReport.context == 'REGISTERED_IN_PARKING'
    assert inside.parkingSession.status == 'LOST_CARD'
    Map middle = AcceptanceLostSubscription.resolve(state.fixtures,created,inside)
    assert middle.parkingSession.status == 'CLOSED' && middle.subscription.status == 'ACTIVE'
    assert middle.subscription.cardId != created.card.cardId
    Map prior = UseCaseScenarios.expect('partner_admin','GET','/access-control/cards/' + created.card.cardId)
    assert prior.status == 'LOST'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map outside = AcceptanceLostSubscription.report([subscriptionId:created.subscription.subscriptionId],
        'QA thuê bao ngoài bãi',reports)
    assert outside.lostCardReport.context == 'REGISTERED_OUTSIDE' && outside.parkingSession == null
    Map finalState = AcceptanceLostSubscription.resolve(state.fixtures,created,outside)
    assert finalState.subscription.cardId != middle.subscription.cardId
    assert finalState.subscription.status == 'ACTIVE' && finalState.parkingSession == null
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        AcceptanceLostSubscription.cleanup(state.fixtures,created,reports)
    } finally {
        NativeContext.finish(state,failure)
    }
}
