import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery

def nativeState = NativeContext.begin('TC_UC26_API_017_DanhMucNgungHoacSaiDoiTuong')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'Support fixtures require a loopback API.')
    String categoryPath = '/operations/support-ticket-categories'
    String ticketPath = '/operations/support-tickets'
    String marker = Support.unique()
    String minePath = ticketPath + '/mine?keyword=' + marker
    def readMine = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', minePath, null, null, [:])
    def before = WS.sendRequest(readMine)
    WS.verifyResponseStatusCode(before, 200)
    assert NativeContext.data(before) == []
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map customerCategory = ['code':marker+'C', 'name':'QA '+marker+' customer', 'priority':'NORMAL', 'audienceType':'CUSTOMER', 'featureCode':'ACCOUNT_ACCESS', 'permissionMatchMode':'ANY', 'displayOrder':0, 'requiredPermissionCodes':[]]
    def createCustomer = NativeContext.request(findTestObject('API/Shared/POST'), 'system_admin', 'POST', categoryPath, customerCategory, null, [:])
    def createdCustomer = WS.sendRequest(createCustomer)
    WS.verifyResponseStatusCode(createdCustomer, 201)
    String customerCategoryId = NativeContext.data(createdCustomer).categoryId
    assert customerCategoryId
    fixtures.track('supportCategory', customerCategoryId, 'system_admin')
    def disableCustomer = NativeContext.request(findTestObject('API/Shared/DELETE'), 'system_admin', 'DELETE', categoryPath + '/' + customerCategoryId, null, null, [:])
    def disabled = WS.sendRequest(disableCustomer)
    WS.verifyResponseStatusCode(disabled, 200)
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    Map customerTicket = ['categoryId':customerCategoryId, 'title':'QA '+marker, 'content':'Synthetic test of disabled category.']
    def sendInactive = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', ticketPath, customerTicket, null, [:])
    def inactive = WS.sendRequest(sendInactive)
    if (inactive.statusCode == 201) {
        fixtures.track('last:ticket', NativeContext.data(inactive).supportTicketId, 'customer')
    }
    WS.verifyResponseStatusCode(inactive, 409)
    WS.verifyElementPropertyValue(inactive, 'success', false)
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    Map internalCategory = ['code':marker+'I', 'name':'QA '+marker+' internal', 'priority':'NORMAL', 'audienceType':'INTERNAL', 'featureCode':'ACCOUNT_ACCESS', 'permissionMatchMode':'ANY', 'displayOrder':0, 'requiredPermissionCodes':[]]
    def createInternal = NativeContext.request(findTestObject('API/Shared/POST'), 'system_admin', 'POST', categoryPath, internalCategory, null, [:])
    def createdInternal = WS.sendRequest(createInternal)
    WS.verifyResponseStatusCode(createdInternal, 201)
    String internalCategoryId = NativeContext.data(createdInternal).categoryId
    assert internalCategoryId
    fixtures.track('supportCategory', internalCategoryId, 'system_admin')
    CustomKeywords.'qa.StepTrace.passed'(4)

    CustomKeywords.'qa.StepTrace.start'(5)
    Map internalTicket = ['categoryId':internalCategoryId, 'title':'QA '+marker, 'content':'Synthetic test of internal-category audience.']
    def sendInternal = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', ticketPath, internalTicket, null, [:])
    def restricted = WS.sendRequest(sendInternal)
    if (restricted.statusCode == 201) {
        fixtures.track('last:ticket', NativeContext.data(restricted).supportTicketId, 'customer')
    }
    WS.verifyResponseStatusCode(restricted, 403)
    WS.verifyElementPropertyValue(restricted, 'success', false)
    CustomKeywords.'qa.StepTrace.passed'(5)

    CustomKeywords.'qa.StepTrace.start'(6)
    def after = WS.sendRequest(readMine)
    WS.verifyResponseStatusCode(after, 200)
    assert NativeContext.data(after) == [] : 'Denied requests must not create a ticket.'
    CustomKeywords.'qa.StepTrace.passed'(6)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
