import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceWorkforce
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import java.time.Instant

def state = NativeContext.begin('TC_UC10_API_015_MoCaDungGioVaChanCaMoTrung')
Throwable failure = null
Map first = null
List temporaryAssignments = []
String root = '/operations/shifts'
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map fixture = AcceptanceWorkforce.openingFixture(state.fixtures,Instant.now().plusSeconds(720),temporaryAssignments)
    Map firstStaff = fixture.staff[0]
    Map nextStaff = fixture.staff[1]
    Instant starts = Instant.now().plusSeconds(20)
    first = AcceptanceWorkforce.createScheduledShift(state.fixtures,fixture.lot,fixture.gate,firstStaff,starts)
    Map second = AcceptanceWorkforce.createScheduledShift(state.fixtures,fixture.lot,fixture.gate,nextStaff,starts)
    assert first.status == 'SCHEDULED' && second.status == 'SCHEDULED'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map body = [openingCash:0,note:'QA open shift']
    def wrong = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),fixture.outside.alias,'PATCH',
        root + '/' + first.shiftId + '/open',body))
    WS.verifyResponseStatusCode(wrong,403)
    assert UseCaseScenarios.expect('partner_admin','GET',root + '/' + first.shiftId).status == 'SCHEDULED'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    long wait = java.time.Duration.between(Instant.now(),starts).toMillis()
    if (wait > 0) Thread.sleep(wait + 500)
    Map opened = UseCaseScenarios.expect(firstStaff.alias,'PATCH',root + '/' + first.shiftId + '/open',body)
    assert opened.status == 'OPEN' && opened.openedBy == firstStaff.accountId && opened.openedAt
    assert opened.parkingLotId == fixture.lot.parkingLotId
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    def concurrent = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),nextStaff.alias,'PATCH',
        root + '/' + second.shiftId + '/open',body))
    WS.verifyResponseStatusCode(concurrent,409)
    assert Support.parse(concurrent.responseBodyContent).message.contains('already has an open shift')
    assert UseCaseScenarios.expect('partner_admin','GET',root + '/' + second.shiftId).status == 'SCHEDULED'
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (first) AcceptanceWorkforce.closeQaShift(state.fixtures,first.shiftId)
        } finally {
            temporaryAssignments.each { LocalAcceptanceDb.endTemporaryQaAssignment(it) }
        }
    } finally {
        NativeContext.finish(state,failure)
    }
}
