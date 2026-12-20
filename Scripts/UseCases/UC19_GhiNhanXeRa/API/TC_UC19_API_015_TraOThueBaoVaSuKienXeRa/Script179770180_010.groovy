import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseData
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC19_API_015_TraOThueBaoVaSuKienXeRa')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map subscription = UseCaseScenarios.activeOwnedSubscription(true)
    Map visit = UseCaseScenarios.admission(state.fixtures,subscription)
    Map entry = visit.result.parkingSession
    assert entry.status == 'OPEN' && entry.subscriptionId == subscription.id
    assert entry.customerVehicleId == subscription.vehicle.id
    assert LocalAcceptanceDb.checkoutEventCount(visit.id) == 0
    String role = UseCaseData.operatorRole()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    if (entry.parkingSpaceId) {
        Map space = UseCaseScenarios.expect(role,'GET','/parking/spaces/' + entry.parkingSpaceId)
        assert space.status == 'OCCUPIED'
    }
    Map left = UseCaseScenarios.checkout(visit)
    Map event = left.parkingEvent
    assert left.parkingSession.status == 'CLOSED' && left.parkingSession.checkOutTime
    assert event.parkingSessionId == visit.id && event.eventType == 'CHECK_OUT'
    assert event.licensePlateImagePath && event.vehicleImagePath && event.personImagePath
    assert LocalAcceptanceDb.checkoutEventCount(visit.id) == 1
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    if (entry.parkingSpaceId) {
        Map after = UseCaseScenarios.expect(role,'GET','/parking/spaces/' + entry.parkingSpaceId)
        assert after.status in ['AVAILABLE','RESERVED']
    }
    assert UseCaseScenarios.ownSubscription(subscription.id).status == 'ACTIVE'
    List current = Support.list(role,'/parking/parking-sessions?keyword=' + Support.encode(subscription.vehicle.data.licensePlate))
    Map result = current.find { it.parkingSessionId == visit.id }
    assert result && result.status == 'CLOSED'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state,failure)
}
