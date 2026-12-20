import qa.AcceptanceAdmissionLimits
import qa.AcceptanceLot
import qa.LocalAcceptanceDb
import qa.MultipartApi
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC18_API_018_TuChoiBaiDayVaOChuyenTrangThai')
Throwable failure = null
Map open = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map setup = AcceptanceLot.prepareWithoutPricing(state.fixtures,1)
    AcceptanceLot.publishPrice(state.fixtures,setup)
    Map spaces = AcceptanceAdmissionLimits.createSpaceLane(state.fixtures,setup)
    Map lot = UseCaseScenarios.expect('partner_admin','PATCH',setup.lotPath + '/activate')
    assert lot.status == 'ACTIVE'
    String role = 'partner_admin'
    String path = '/parking/parking-sessions/check-in'
    Map context = AcceptanceAdmissionLimits.request(state.fixtures,setup,setup.inbound.laneId)
    Map admitted = (Map)Support.expect(MultipartApi.send(role,path,context.request),201)
    open = [id:admitted.parkingSession.parkingSessionId,card:context.card,plate:context.request.licensePlate,
        lot:setup.lot.id,role:role]
    assert admitted.parkingSession.status == 'OPEN' && admitted.parkingSession.zoneId == setup.zone.zoneId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map second = AcceptanceAdmissionLimits.request(state.fixtures,setup,setup.inbound.laneId)
    Map rejected = MultipartApi.send(role,path,second.request)
    Support.expect(rejected,409)
    assert rejected.body.message.contains('No visitor capacity')
    assert AcceptanceAdmissionLimits.openSessions(role,second.request.licensePlate).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map trial = AcceptanceAdmissionLimits.request(state.fixtures,setup,spaces.laneId)
    Map hold = UseCaseScenarios.expect(role,'POST',path + '/space-holds',
        trial.request + [requestId:Support.nonexistent(),parkingSpaceId:spaces.spaceId],201)
    state.fixtures.track('spaceHold',hold.holdId,role)
    assert hold.parkingSpaceId == spaces.spaceId
    LocalAcceptanceDb.setDisposableQaSpaceMaintenance(setup.lot.id,spaces.spaceId)
    Map stale = MultipartApi.send(role,path,trial.request + [spaceHoldId:hold.holdId])
    Support.expect(stale,409)
    assert stale.body.message.contains('space') || stale.body.message.contains('hold')
    assert AcceptanceAdmissionLimits.openSessions(role,trial.request.licensePlate).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (open) LocalAcceptanceDb.closeSyntheticVisit(open.id,open.plate,open.lot,open.card.cardId)
    } finally {
        NativeContext.finish(state,failure)
    }
}
