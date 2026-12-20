import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceCustomerData
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC28_API_018_XacNhanVaChanLapDeXuatHoTro')
Throwable failure = null
Map data = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    String owner = AcceptanceCustomerData.APPROVED
    Map customer = AcceptanceCustomerData.require(owner)
    Map chat = UseCaseScenarios.expect(owner,'GET','/operations/support-tickets/assistant-conversation')
    Map category = Support.list('anonymous','/public/support/categories').find { it.categoryId }
    assert chat.conversationId && category.categoryId
    data = LocalAcceptanceDb.createSupportActionFixture(customer.accountId,chat.conversationId,category.categoryId)
    String root = '/ai/tool-calls/'
    Map waiting = UseCaseScenarios.expect(owner,'GET',root + data.confirm)
    assert waiting.status == 'AWAITING_CONFIRMATION'
    assert LocalAcceptanceDb.supportActionTickets(data).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String action = root + data.confirm + '/confirm'
    def stranger = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'customer','POST',action))
    WS.verifyResponseStatusCode(stranger,403)
    assert UseCaseScenarios.expect(owner,'GET',root + data.confirm).status == 'AWAITING_CONFIRMATION'
    assert LocalAcceptanceDb.supportActionTickets(data).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    Map confirmed = UseCaseScenarios.expect(owner,'POST',action)
    assert confirmed.status == 'SUCCEEDED'
    List tickets = LocalAcceptanceDb.supportActionTickets(data)
    assert tickets.size() == 1
    assert tickets[0].requester == customer.accountId && tickets[0].title == data.title
    assert tickets[0].content == data.content && tickets[0].category == category.categoryId
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    Map repeated = UseCaseScenarios.expect(owner,'POST',action)
    assert repeated.toolCallId == confirmed.toolCallId && repeated.status == 'SUCCEEDED'
    assert LocalAcceptanceDb.supportActionTickets(data) == tickets
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    assert UseCaseScenarios.expect(owner,'POST',root + data.denied + '/deny').status == 'DENIED'
    def denied = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),owner,'POST',root + data.denied + '/confirm'))
    WS.verifyResponseStatusCode(denied,400)
    assert LocalAcceptanceDb.supportActionTickets(data) == tickets
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    Map expired = UseCaseScenarios.expect(owner,'POST',root + data.expired + '/confirm')
    assert expired.status == 'EXPIRED' && expired.failureCode == 'CONFIRMATION_EXPIRED'
    def again = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),owner,'POST',root + data.expired + '/confirm'))
    WS.verifyResponseStatusCode(again,400)
    assert LocalAcceptanceDb.supportActionTickets(data) == tickets
    CustomKeywords.'qa.StepTrace.passed'(6)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (data) LocalAcceptanceDb.removeSupportActionFixture(data)
    } finally {
        NativeContext.finish(state,failure)
    }
}
