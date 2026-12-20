import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.AcceptanceFixtures
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import java.time.LocalDate
import java.time.ZoneId

def state = NativeContext.begin('TC_UC15_API_015_ChiKichHoatVeSauThanhToanVaPhanBo')
Throwable failure = null
Map disposable = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map vehicle = UseCaseScenarios.vehicle(state.fixtures)
    LocalDate start = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))
    Map body = AcceptanceFixtures.findRegistrationSpace(vehicle.id,'MONTHLY',start)
    String root = '/access-control/subscriptions'
    Map hold = UseCaseScenarios.expect('customer','POST',root + '/me/space-selection/hold',
        body + [registrationRequestId:Support.nonexistent()])
    state.fixtures.track('registrationSpaceHold',hold.holdId,'customer')
    Map registered = UseCaseScenarios.expect('customer','POST',root + '/me',
        body + [parkingSpaceId:hold.selectedParkingSpaceId,parkingSpaceHoldId:hold.holdId],201)
    state.fixtures.track('subscription',registered.subscriptionId,'customer')
    disposable = [subscription:registered.subscriptionId,vehicle:vehicle.id]
    Map approved = UseCaseScenarios.expect('partner_admin','PATCH',root + '/' + registered.subscriptionId + '/approve')
    assert approved.status == 'PENDING_PAYMENT'
    String invoiceId = UseCaseScenarios.purchaseInvoice(registered.subscriptionId)
    assert UseCaseScenarios.invoice(invoiceId).status == 'UNPAID'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = root + '/me/' + registered.subscriptionId + '/space-selection'
    def premature = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'customer','POST',path + '/confirm'))
    assert premature.statusCode in [400,409]
    assert UseCaseScenarios.ownSubscription(registered.subscriptionId).status == 'PENDING_PAYMENT'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    UseCaseScenarios.QA_INVOICES.add(invoiceId)
    UseCaseScenarios.recordQaCash(invoiceId,'test thanh toan ve thang QA')
    Map paid = UseCaseScenarios.ownSubscription(registered.subscriptionId)
    assert paid.status in ['ACTIVE','PENDING_SPACE']
    String target = hold.selectedParkingSpaceId
    if (paid.status == 'PENDING_SPACE') {
        UseCaseScenarios.expect('customer','PUT',path,[parkingSpaceId:target])
        UseCaseScenarios.expect('customer','POST',path + '/confirm')
    }
    Map active = UseCaseScenarios.ownSubscription(registered.subscriptionId)
    assert active.status == 'ACTIVE' && active.customerVehicleId == vehicle.id
    assert UseCaseScenarios.invoice(invoiceId).status == 'PAID'
    assert LocalAcceptanceDb.subscriptionHasActiveSpace(registered.subscriptionId,target)
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (disposable) {
            Map current = UseCaseScenarios.ownSubscription(disposable.subscription)
            if (current.status == 'ACTIVE') LocalAcceptanceDb.prepareQaSubscriptionExpiry(disposable.subscription,disposable.vehicle)
        }
    } finally {
        NativeContext.finish(state,failure)
    }
}
