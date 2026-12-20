import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import java.time.Instant

def state = NativeContext.begin('TC_UC17_API_016_GiuChoTamMuoiPhut')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    List loopback = ['localhost', '127.0.0.1']
    assert loopback.contains(URI.create(Support.api()).host)
    UseCaseScenarios.requireFees('RESERVATION_PREPAYMENT')
    Map lot = UseCaseData.publicLot()
    Map vehicleType = UseCaseData.vehicleType()
    String path = '/public/parking/reservations/options?' + Support.query(
        [parkingLotId:lot.parkingLotId, vehicleTypeId:vehicleType.vehicleTypeId])
    List available = Support.list('anonymous', path).findAll { it.available > 0 }
    Map option = available.find { it.trackingMode == 'CAPACITY' || it.spaces }
    if (!option) throw new PreconditionMissing('No available local reservation option for this QA lot.')
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    Map input = [parkingLotId:lot.parkingLotId, zoneId:option.zoneId, vehicleTypeId:vehicleType.vehicleTypeId,
        parkingSpaceId:option.trackingMode == 'SPACE' ? option.spaces.first().parkingSpaceId : null,
        licensePlate:UseCaseData.plate(), policyAccepted:true]
    def create = NativeContext.request(findTestObject('API/Shared/POST'), 'customer', 'POST', '/parking/reservations', input)
    Instant before = Instant.now()
    def creation = WS.sendRequest(create)
    Instant after = Instant.now()
    WS.verifyResponseStatusCode(creation, 201)
    Map created = NativeContext.data(creation)
    assert created.reservationId && created.invoiceId
    WS.verifyElementPropertyValue(creation, 'data.status', 'PENDING_PAYMENT')
    CustomKeywords.'qa.StepTrace.passed'(2)

    CustomKeywords.'qa.StepTrace.start'(3)
    def get = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET',
        '/parking/reservations/' + created.reservationId)
    def reservation = WS.sendRequest(get)
    WS.verifyResponseStatusCode(reservation, 200)
    WS.verifyElementPropertyValue(reservation, 'data.status', 'PENDING_PAYMENT')
    Map pending = NativeContext.data(reservation)
    Instant expires = java.time.OffsetDateTime.parse(pending.paymentHoldExpiresAt.toString()).toInstant()
    assert !expires.isBefore(before.plusSeconds(599))
    assert !expires.isAfter(after.plusSeconds(601))
    assert pending.checkInDeadline == null
    def getInvoice = NativeContext.request(findTestObject('API/Shared/GET'), 'customer', 'GET', '/billing/invoices/' + created.invoiceId)
    def invoice = WS.sendRequest(getInvoice)
    WS.verifyResponseStatusCode(invoice, 200)
    WS.verifyElementPropertyValue(invoice, 'data.status', 'UNPAID')
    CustomKeywords.'qa.StepTrace.passed'(3)
    // The product expires unpaid reservations automatically. The test never records a payment.
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state, failure)
}
