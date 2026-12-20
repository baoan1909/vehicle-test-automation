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
import qa.UseCaseData

def state = NativeContext.begin('TC_UC13_API_020_ChanDoiBienSoKhiCoPhienMo')
Throwable failure = null
String session = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map car = UseCaseScenarios.vehicle(state.fixtures)
    String lot = UseCaseData.publicLot().parkingLotId
    session = UUID.randomUUID().toString()
    LocalAcceptanceDb.openForVehicle(car, lot, session)
    String path = '/people/customer-vehicles/' + car.id
    String plate = UseCaseData.plate()
    assert plate != car.data.licensePlate
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map body = [vehicleTypeId:car.data.vehicleTypeId, licensePlate:plate, brand:car.data.brand,
        color:car.data.color, isDefault:false]
    def changed = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PUT'), 'customer', 'PUT', path, body))
    WS.verifyResponseStatusCode(changed, 409)
    assert Support.parse(changed.responseBodyContent).message == 'License plate cannot be changed while the vehicle has an open parking session'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def after = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path))
    WS.verifyResponseStatusCode(after, 200)
    WS.verifyElementPropertyValue(after, 'data.licensePlate', car.data.licensePlate)
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (session != null) LocalAcceptanceDb.removeSession(session)
    } finally {
        NativeContext.finish(state, failure)
    }
}
