import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceCustomerData
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def state = NativeContext.begin('TC_UC20_API_018_LichSuHaiKhachQaTachPhamVi')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map first = UseCaseScenarios.activeOwnedSubscription(true)
    Map fixture = AcceptanceCustomerData.require()
    String other = AcceptanceCustomerData.APPROVED
    Map otherTicket = UseCaseScenarios.expect(other, 'GET', '/access-control/subscriptions/' + fixture.subscriptionId)
    Map otherVehicle = UseCaseScenarios.expect(other, 'GET', '/people/customer-vehicles/' + fixture.vehicleId)
    Map second = [id:fixture.subscriptionId, data:otherTicket, vehicle:[data:otherVehicle]]
    assert first.id != second.id && otherTicket.customerVehicleId == fixture.vehicleId
    assert first.data.status == 'ACTIVE' && otherTicket.status == 'ACTIVE'
    assert first.vehicle.data.licensePlate != otherVehicle.licensePlate
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map one = UseCaseScenarios.admission(state.fixtures, first)
    Map two = UseCaseScenarios.admission(state.fixtures, second, other)
    UseCaseScenarios.checkout(one)
    UseCaseScenarios.checkout(two)
    assert one.id && two.id && one.id != two.id
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    String path = '/parking/parking-sessions/me?keyword='
    String firstPlate = Support.encode(first.vehicle.data.licensePlate.toString())
    String secondPlate = Support.encode(otherVehicle.licensePlate.toString())
    def firstOwn = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path + firstPlate))
    def secondOwn = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), other, 'GET', path + secondPlate))
    WS.verifyResponseStatusCode(firstOwn, 200)
    WS.verifyResponseStatusCode(secondOwn, 200)
    assert NativeContext.data(firstOwn).any { it.parkingSessionId == one.id && it.status == 'CLOSED' }
    assert NativeContext.data(secondOwn).any { it.parkingSessionId == two.id && it.status == 'CLOSED' }
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    def firstCross = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path + secondPlate))
    def secondCross = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), other, 'GET', path + firstPlate))
    WS.verifyResponseStatusCode(firstCross, 200)
    WS.verifyResponseStatusCode(secondCross, 200)
    assert NativeContext.data(firstCross) == []
    assert NativeContext.data(secondCross) == []
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state,failure)
}
