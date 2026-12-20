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
import qa.LocalAcceptanceDb
import qa.AcceptanceWorkforce
import qa.UseCaseData

def state = NativeContext.begin('TC_UC10_API_014_PhanCaTrungGioVaMoSom')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    def start = java.time.ZonedDateTime.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(4).withHour(9).withMinute(0).withSecond(0).withNano(0).toInstant()
    Map staff = AcceptanceWorkforce.findAssignment(start, start.plusSeconds(9000))
    Map employee = staff.employee
    Map lot = staff.lot
    Map lane = UseCaseData.lane('IN',lot.parkingLotId)
    String root = '/operations/shifts'
    Map input = [parkingLotId:lot.parkingLotId,name:'QA open shift ' + Support.unique(),
        startTime:start.toString(),endTime:start.plusSeconds(7200).toString(),note:'QA disposable shift']
    Map first = UseCaseScenarios.expect('partner_admin','POST',root,input,201)
    state.fixtures.track('shift',first.shiftId)
    Map second = UseCaseScenarios.expect('partner_admin','POST',root,input + [name:'QA overlap ' + Support.unique(),
        startTime:start.plusSeconds(1800).toString(),endTime:start.plusSeconds(9000).toString()],201)
    state.fixtures.track('shift',second.shiftId)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String firstPath = root + '/' + first.shiftId + '/assignments'
    Map requested = [employeeId:employee.employeeId,gateId:lane.gateId]
    def assigned = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'partner_admin','POST',firstPath,requested))
    WS.verifyResponseStatusCode(assigned,201)
    Map entry = NativeContext.data(assigned)
    assert entry.employeeId == employee.employeeId && entry.shiftId == first.shiftId && entry.gateId == lane.gateId
    assert first.parkingLotId == lot.parkingLotId
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    String secondPath = root + '/' + second.shiftId + '/assignments'
    def overlap = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'partner_admin','POST',secondPath,requested))
    WS.verifyResponseStatusCode(overlap,409)
    List saved = Support.list('partner_admin',secondPath)
    assert !saved.any { it.employeeId == employee.employeeId }
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    String firstShift = root + '/' + first.shiftId
    Map scheduled = UseCaseScenarios.expect('partner_admin','PATCH',firstShift + '/approve',[acknowledgeStaffShortage:true])
    assert scheduled.status == 'SCHEDULED'
    def early = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PATCH'),'partner_admin','PATCH',firstShift + '/open',
        [openingCash:0,note:'QA early attempt']))
    WS.verifyResponseStatusCode(early,409)
    Map persisted = UseCaseScenarios.expect('partner_admin','GET',firstShift)
    assert persisted.status == 'SCHEDULED'
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state, failure)
}
