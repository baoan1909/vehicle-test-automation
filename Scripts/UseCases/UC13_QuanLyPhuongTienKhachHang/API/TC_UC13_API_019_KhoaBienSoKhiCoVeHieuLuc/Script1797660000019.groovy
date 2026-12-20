import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceFixtures
import qa.NativeContext
import qa.Support
import qa.UseCaseData
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC13_API_019_KhoaBienSoKhiCoVeHieuLuc')
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map active = AcceptanceFixtures.getOrCreateFreePhysicalCardBase()
    assert active.subscriptionId && active.customerVehicleId
    CustomKeywords.'qa.StepTrace.passed'(1)

    String path = '/people/customer-vehicles/' + active.customerVehicleId
    CustomKeywords.'qa.StepTrace.start'(2)
    def read = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path, null, null, [:])
    def before = WS.sendRequest(read)
    WS.verifyResponseStatusCode(before, 200)
    Map car = NativeContext.data(before)
    assert car.licensePlate && car.brand?.startsWith('QA Automation ')
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    String newPlate = UseCaseData.plate()
    assert newPlate != car.licensePlate
    Map payload = [vehicleTypeId:car.vehicleTypeId, licensePlate:newPlate, brand:car.brand,
                   color:car.color, isDefault:car.isDefault]
    def update = NativeContext.request(findTestObject('API/Shared/PUT'), 'customer', 'PUT', path, payload, null, [:])
    def refused = WS.sendRequest(update)
    WS.verifyResponseStatusCode(refused, 409)
    assert Support.parse(refused.responseBodyContent).message?.contains('active subscription')
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    def after = WS.sendRequest(read)
    WS.verifyResponseStatusCode(after, 200)
    WS.verifyElementPropertyValue(after, 'data.licensePlate', car.licensePlate)
    def subscription = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET',
        '/access-control/subscriptions/' + active.subscriptionId, null, null, [:])
    def stillActive = WS.sendRequest(subscription)
    WS.verifyResponseStatusCode(stillActive, 200)
    WS.verifyElementPropertyValue(stillActive, 'data.status', 'ACTIVE')
    WS.verifyElementPropertyValue(stillActive, 'data.customerVehicleId', active.customerVehicleId)
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
