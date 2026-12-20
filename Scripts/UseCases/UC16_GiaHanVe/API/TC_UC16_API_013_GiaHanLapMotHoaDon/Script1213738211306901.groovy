import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import java.time.LocalDate
import java.util.UUID

def nativeState = NativeContext.begin('TC_UC16_API_013_GiaHanLapMotHoaDon')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    if (!(URI.create(Support.api()).host in ['localhost', '127.0.0.1'])) {
        throw new PreconditionMissing('Run the synthetic renewal fixture on a local API.')
    }
    CustomKeywords.'qa.StepTrace.start'(1)
    UseCaseScenarios.requireFees('SUBSCRIPTION_RENEWAL')
    Map fixture = UseCaseScenarios.activeOwnedSubscription(true)
    Map active = fixture.data
    Map monthly = (Map)Support.list('anonymous','/public/pricing/ticket-types?parkingLotId='+active.parkingLotId)
        .find { it.code == 'MONTHLY' }
    if (!monthly?.ticketTypeId) {
        throw new PreconditionMissing('The reusable local QA ticket has no monthly renewal type in its lot.')
    }
    String ticketTypeId = monthly.ticketTypeId.toString()
    UseCaseScenarios.requireRenewalPrice(active, ticketTypeId)
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/access-control/subscriptions/me/' + fixture.id + '/renewal'
    Map draft = [ticketTypeId:ticketTypeId, periodQuantity:1, physicalCardRequested:false]
    Map headers = ['Idempotency-Key':UUID.randomUUID().toString()]
    def request = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', path, draft, null, headers)
    def response = WS.sendRequest(request)
    Map original = (Map) NativeContext.data(response)
    String invoiceId = original?.invoice?.invoiceId?.toString()
    if (invoiceId) {
        fixtures.track('renewalInvoice', invoiceId, 'partner_admin')
    }
    WS.verifyResponseStatusCode(response, 201)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert original?.renewal?.renewalId && invoiceId
    assert original.renewal.subscriptionId == fixture.id
    assert original.renewal.invoiceId == invoiceId
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    (1..5).each {
        def replay = WS.sendRequest(request)
        Map repeated = (Map) NativeContext.data(replay)
        if (repeated?.invoice?.invoiceId && repeated.invoice.invoiceId != invoiceId) {
            fixtures.track('renewalInvoice', repeated.invoice.invoiceId, 'partner_admin')
        }
        WS.verifyResponseStatusCode(replay, 201)
        assert repeated?.renewal?.renewalId == original.renewal.renewalId
        assert repeated?.invoice?.invoiceId == invoiceId
    }
    CustomKeywords.'qa.StepTrace.passed'(3)

    CustomKeywords.'qa.StepTrace.start'(4)
    Map detail = UseCaseScenarios.invoice(invoiceId)
    Map savedInvoice = detail.invoice instanceof Map ? (Map) detail.invoice : detail
    Map savedTicket = UseCaseScenarios.ownSubscription(fixture.id.toString())
    assert savedInvoice.status == 'UNPAID'
    assert savedTicket.effectiveTo == active.effectiveTo
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
