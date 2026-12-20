import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceAdmissionLimits
import qa.AcceptanceLot
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import java.time.LocalDate
import java.time.ZoneId

def state = NativeContext.begin('TC_UC15_API_016_ChanKichHoatKhiKhongConO')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalDate effective = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(1)
    Map lot = AcceptanceLot.prepareWithoutPricing(state.fixtures,5,effective)
    Map lane = AcceptanceAdmissionLimits.createSpaceLane(state.fixtures,lot)
    AcceptanceLot.publishPrice(state.fixtures,lot)
    UseCaseScenarios.expect('partner_admin','PATCH',lot.lotPath+'/activate')
    Map first = UseCaseScenarios.vehicle(state.fixtures)
    Map second = UseCaseScenarios.vehicle(state.fixtures)
    String root = '/access-control/subscriptions/me'
    String holdPath = root+'/space-selection/hold'
    Map base = [ticketTypeId:lot.template.ticketTypeId,parkingLotId:lot.lot.id,
        parkingSpaceId:lane.spaceId,periodQuantity:1,physicalCardRequested:false,
        requestedEffectiveFrom:effective.toString()]
    Map held = UseCaseScenarios.expect('customer','POST',holdPath,
        base+[customerVehicleId:first.id,registrationRequestId:Support.nonexistent()])
    state.fixtures.track('registrationSpaceHold',held.holdId,'customer')
    assert held.selectedParkingSpaceId == lane.spaceId
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map secondBody = base+[customerVehicleId:second.id,registrationRequestId:Support.nonexistent()]
    def rejected = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'customer','POST',
        holdPath,secondBody))
    assert rejected.statusCode == 409
    def denied = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'customer','POST',
        root,base+[customerVehicleId:second.id,parkingSpaceHoldId:held.holdId]))
    assert denied.statusCode in [400,409]
    List subscriptions = Support.list('customer',root)
    assert subscriptions.every { it.customerVehicleId != second.id }
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    UseCaseScenarios.expect('customer','DELETE',root+'/space-selection/holds/'+held.holdId,null,204)
    state.fixtures.resources.removeAll { it.type == 'registrationSpaceHold' && it.id == held.holdId }
    Map retry = UseCaseScenarios.expect('customer','POST',holdPath,secondBody)
    state.fixtures.track('registrationSpaceHold',retry.holdId,'customer')
    assert retry.selectedParkingSpaceId == lane.spaceId && retry.holdId != held.holdId
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state,failure)
}
