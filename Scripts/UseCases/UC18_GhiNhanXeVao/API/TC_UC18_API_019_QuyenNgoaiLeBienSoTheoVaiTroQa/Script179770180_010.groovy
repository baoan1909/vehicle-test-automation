import qa.AcceptanceAdmissionLimits
import qa.AcceptanceWorkforce
import qa.LocalAcceptanceDb
import qa.MultipartApi
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import java.time.Instant

def state = NativeContext.begin('TC_UC18_API_019_QuyenNgoaiLeBienSoTheoVaiTroQa')
Throwable failure = null
List assignments = []
List bindings = []
Map shift = null
Map visit = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map work = AcceptanceWorkforce.openingFixture(state.fixtures,Instant.now().plusSeconds(720),assignments)
    Map deny = work.staff[0]
    Map allow = work.staff[1]
    Instant starts = Instant.now().plusSeconds(12)
    shift = AcceptanceWorkforce.createScheduledShift(state.fixtures,work.lot,work.gate,deny,starts,allow,90)
    long delay = java.time.Duration.between(Instant.now(),starts).toMillis()
    if (delay > 0) Thread.sleep(delay + 500)
    String path = '/operations/shifts/' + shift.shiftId
    Map opened = UseCaseScenarios.expect('partner_admin','PATCH',path + '/open',[openingCash:0,note:'QA ngoại lệ biển số'])
    assert opened.status == 'OPEN'
    AcceptanceWorkforce.applyCheckInRole(state.fixtures,deny,false,bindings)
    AcceptanceWorkforce.applyCheckInRole(state.fixtures,allow,true,bindings)
    Map attempt = AcceptanceAdmissionLimits.request(state.fixtures,work.setup,work.setup.inbound.laneId)
    String unknownPlate = 'QA' + UUID.randomUUID().toString().replace('-','').substring(0,8).toUpperCase(Locale.ROOT)
    String reason = 'QA xác nhận biển số tại cổng'
    Map body = attempt.request + [note:reason]
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String admission = '/parking/parking-sessions/check-in'
    Map invalid = body + [licensePlate:unknownPlate]
    Support.expect(MultipartApi.send(deny.alias,admission,invalid),400)
    Support.expect(MultipartApi.send(deny.alias,admission,invalid+[plateFormatConfirmed:true]),403)
    Support.expect(MultipartApi.send(deny.alias,admission,body+[plateIdentityOverride:true]),403)
    assert AcceptanceAdmissionLimits.openSessions('partner_admin',unknownPlate).isEmpty()
    assert AcceptanceAdmissionLimits.openSessions('partner_admin',body.licensePlate).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map accepted = (Map)Support.expect(MultipartApi.send(allow.alias,admission,
        body+[licensePlate:unknownPlate,plateFormatConfirmed:true,plateIdentityOverride:true]),201)
    visit = [id:accepted.parkingSession.parkingSessionId,lot:work.lot.parkingLotId,
        card:attempt.card,plate:unknownPlate]
    assert accepted.parkingSession.status == 'OPEN' && accepted.parkingEvent.eventType == 'CHECK_IN'
    assert accepted.parkingSession.parkingLotId == work.lot.parkingLotId
    assert accepted.parkingEvent.actorAccountId == allow.accountId && accepted.parkingEvent.eventTime
    assert accepted.parkingEvent.needsReview && accepted.parkingEvent.note == reason
    assert AcceptanceAdmissionLimits.openSessions('partner_admin',unknownPlate).any { it.parkingSessionId == visit.id }
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (visit) LocalAcceptanceDb.closeSyntheticVisit(visit.id,visit.plate,visit.lot,visit.card.cardId)
            if (shift) AcceptanceWorkforce.closeQaShift(state.fixtures,shift.shiftId)
        } finally {
            bindings.each { LocalAcceptanceDb.restoreDisposableRole(it) }
            assignments.each { LocalAcceptanceDb.endTemporaryQaAssignment(it) }
        }
    } finally {
        NativeContext.finish(state,failure)
    }
}
