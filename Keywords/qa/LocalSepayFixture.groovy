package qa

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Local QA caller using the same authenticated notification format as the provider. */
class LocalSepayFixture {
    static Map settings() {
        LocalAcceptanceDb.requireLocal()
        File file = new File(Support.projectDir(),'.local/qa-sepay-fixture.json')
        if (!file.isFile()) throw new PreconditionMissing('Start the simulated SePay receiver before this suite.')
        Map fixture = Support.readJson(file)
        if (Support.api() != fixture.base || URI.create(fixture.base).port != 8082 || fixture.account != '0000000000')
            throw new PreconditionMissing('Select profile local-sepay for the loopback QA receiver.')
        NativeContext.protect(fixture.secret)
        return fixture
    }

    static Map reserve(Fixtures fixtures) {
        settings()
        UseCaseScenarios.requireFees('RESERVATION_PREPAYMENT')
        Map lot = UseCaseData.publicLot()
        Map type = UseCaseData.vehicleType()
        String root = '/public/parking/reservations'
        String query = Support.query([parkingLotId:lot.parkingLotId, vehicleTypeId:type.vehicleTypeId])
        List options = Support.list('anonymous', root + '/options?' + query)
        Map option = (Map)options.find { it.available > 0 && (it.trackingMode == 'CAPACITY' || it.spaces) }
        if (!option) throw new PreconditionMissing('No free QA reservation option.')
        Map body = [parkingLotId:lot.parkingLotId, zoneId:option.zoneId, vehicleTypeId:type.vehicleTypeId,
            parkingSpaceId:option.trackingMode == 'SPACE' ? option.spaces.first().parkingSpaceId : null,
            licensePlate:UseCaseData.plate(),policyAccepted:true]
        Map checkout = (Map)Support.expect(Support.api('anonymous','POST',root,body),201)
        String access = checkout.reservation.accessToken
        NativeContext.protect(access)
        Support.check(checkout.reservation.reservationId && access && checkout.transactionRef, 'Missing checkout identifiers for this QA reservation.')
        return [id:checkout.reservation.reservationId, access:access, guest:true, data:checkout.reservation, payment:checkout]
    }

    static void notifyPaid(Map fixture, String reference, Object amount) {
        String stamp = Long.toString(Instant.now().epochSecond)
        String moment = DateTimeFormatter.ofPattern('yyyy-MM-dd HH:mm:ss')
            .withZone(ZoneId.of('Asia/Ho_Chi_Minh')).format(Instant.now())
        String body = Support.JSON.toJson([id:java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000, Long.MAX_VALUE),
            gateway:'MBBank', transactionDate:moment, accountNumber:fixture.account, code:reference,
            content:reference + ' QA simulation', transferType:'in', transferAmount:amount,
            referenceCode:'QA' + UUID.randomUUID().toString().replace('-','')])
        Mac signer = Mac.getInstance('HmacSHA256')
        signer.init(new SecretKeySpec(fixture.secret.getBytes('UTF-8'),'HmacSHA256'))
        String signature = 'sha256=' + HexFormat.of().formatHex(signer.doFinal((stamp + '.' + body).getBytes('UTF-8')))
        Map response = Support.http('POST', fixture.base + '/public/payments/sepay/webhook',body,
            ['Content-Type':'application/json','X-SePay-Timestamp':stamp,'X-SePay-Signature':signature])
        Support.check(response.status == 200 && Support.parse(response.raw as String).success,
            'The local provider callback was not accepted, HTTP ' + response.status)
    }

    static void release(Map reservation) {
        if (!reservation) return
        Map current = UseCaseScenarios.readReservation(reservation)
        if (current.status == 'HELD') {
            Support.expect(UseCaseScenarios.guestRequest('POST',reservation.id + '/cancel',reservation.access),200)
        } else if (current.status == 'PENDING_PAYMENT') {
            LocalAcceptanceDb.expireReservationHold(reservation.id.toString())
        }
    }
}
