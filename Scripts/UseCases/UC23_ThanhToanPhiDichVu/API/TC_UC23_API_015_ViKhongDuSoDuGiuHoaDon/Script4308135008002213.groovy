import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.LastUseCaseScenarios
import qa.FrontendRecovery
import qa.PreconditionMissing
import java.time.LocalDate
import java.util.UUID

def nativeState = NativeContext.begin('TC_UC23_API_015_ViKhongDuSoDuGiuHoaDon')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    if (!(URI.create(Support.api()).host in ['localhost', '127.0.0.1'])) {
        throw new PreconditionMissing('Run the synthetic invoice fixture on a local API.')
    }
    CustomKeywords.'qa.StepTrace.start'(1)
    String walletPath = '/billing/wallets/me'
    Map wallet = UseCaseScenarios.expect('customer', 'GET', walletPath)
    BigDecimal amount = 10000
    if (wallet.status != 'ACTIVE' || wallet.availableBalance == null ||
        new BigDecimal(wallet.availableBalance.toString()) >= amount) {
        throw new PreconditionMissing('Use an active QA wallet with less than 10000 VND available.')
    }
    Map invoice = LastUseCaseScenarios.invoice(fixtures, amount)
    assert invoice.status == 'UNPAID'
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/billing/wallets/me/payments'
    Map body = [invoiceId:invoice.invoiceId, idempotencyKey:UUID.randomUUID().toString()]
    def request = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', path, body)
    def response = WS.sendRequest(request)
    WS.verifyResponseStatusCode(response, 400)
    WS.verifyElementPropertyValue(response, 'success', false)
    Map error = Support.parse(response.responseBodyContent)
    assert error.message == 'Insufficient wallet balance'
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    Map latestWallet = UseCaseScenarios.expect('customer', 'GET', walletPath)
    Map latestInvoice = UseCaseScenarios.invoice(invoice.invoiceId.toString())
    assert new BigDecimal(latestWallet.availableBalance.toString()) == new BigDecimal(wallet.availableBalance.toString())
    assert latestInvoice.status == 'UNPAID'
    List payments = Support.list('partner_admin', '/billing/payments?invoiceId=' + invoice.invoiceId)
    assert !payments.any { it.invoiceId == invoice.invoiceId && it.status == 'SUCCESS' }
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
