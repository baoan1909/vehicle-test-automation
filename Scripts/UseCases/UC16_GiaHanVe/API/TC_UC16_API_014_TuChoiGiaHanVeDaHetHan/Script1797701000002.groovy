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

def state = NativeContext.begin('TC_UC16_API_014_TuChoiGiaHanVeDaHetHan')
Throwable failure = null
String ticket = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map car = UseCaseScenarios.vehicle(state.fixtures)
    String lot = UseCaseData.publicLot().parkingLotId
    String typeId = UseCaseData.ticketType('MONTHLY').ticketTypeId
    ticket = UUID.randomUUID().toString()
    LocalAcceptanceDb.expiredForVehicle(car, lot, typeId, ticket)
    String path = '/access-control/subscriptions'
    def current = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path + '/' + ticket))
    WS.verifyResponseStatusCode(current, 200)
    WS.verifyElementPropertyValue(current, 'data.status', 'EXPIRED')
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map payload = [ticketTypeId:typeId, periodQuantity:1, physicalCardRequested:false]
    String renewal = path + '/me/' + ticket + '/renewal'
    def quote = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', renewal + '/quote', payload))
    WS.verifyResponseStatusCode(quote, 409)
    def renew = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', renewal, payload))
    WS.verifyResponseStatusCode(renew, 409)
    def after = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', path + '/' + ticket))
    WS.verifyResponseStatusCode(after, 200)
    WS.verifyElementPropertyValue(after, 'data.status', 'EXPIRED')
    CustomKeywords.'qa.StepTrace.passed'(2)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (ticket != null) LocalAcceptanceDb.removeExpired(ticket)
    } finally {
        NativeContext.finish(state, failure)
    }
}
