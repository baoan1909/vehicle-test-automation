package qa

/** Admission and checkout of a card created solely for the current local QA case. */
class AcceptanceVisitor {
    static Map read(Map context) {
        List rows = Support.list(context.role, '/parking/parking-sessions?keyword=' + Support.encode(context.plate))
        return (Map)rows.find { it.parkingSessionId == context.id }
    }

    static Map start(Fixtures fixtures, Map reservation = [:]) {
        LocalAcceptanceDb.requireLocal()
        def lot = reservation.parkingLotId ?: UseCaseData.publicLot().parkingLotId
        Map type = LastUseCaseData.cardType('VISITOR')
        Map card = UseCaseScenarios.expect('partner_admin', 'POST', '/access-control/cards',
            [cardTypeId:type.cardTypeId, parkingLotId:lot], 201)
        fixtures.track('qaVisitorCard', card.cardId, 'partner_admin')
        String role = UseCaseData.operatorRole()
        String plate = reservation.licensePlate ?: UseCaseData.plate()
        Map req = [cardUid:card.uid, laneId:UseCaseData.lane('IN',lot.toString()).laneId,
            vehicleTypeId:reservation.vehicleTypeId ?: UseCaseData.vehicleType().vehicleTypeId, licensePlate:plate]
        if (reservation.qrPayload) req.reservationQrPayload = reservation.qrPayload
        String path = '/parking/parking-sessions/check-in'
        Map preview = UseCaseScenarios.expect(role,'POST',path + '/preview',req)
        if (preview.trackingMode == 'SPACE') {
            Map hold = UseCaseScenarios.expect(role,'POST',path + '/space-holds',req + [requestId:Support.nonexistent()],201)
            req.spaceHoldId = hold.holdId
            fixtures.track('spaceHold',hold.holdId,role)
        }
        Map result = (Map)Support.expect(MultipartApi.send(role,path,req + [note:'QA open visitor fixture']),201)
        if (req.spaceHoldId) fixtures.resources.removeAll { it.type == 'spaceHold' && it.id == req.spaceHoldId }
        String id = result.parkingSession.parkingSessionId
        return [id:id, lot:lot, card:card, role:role, plate:plate, result:result]
    }

    static Map exitRequest(Map context) {
        return [laneId:UseCaseData.lane('OUT',context.lot.toString()).laneId, cardUid:context.card.uid,
            licensePlate:context.plate, note:'QA exit visitor fixture']
    }

    static Map prepareCheckout(Map context) {
        return (Map)Support.expect(MultipartApi.send(context.role,
            '/parking/parking-sessions/check-out/prepare',exitRequest(context)),201)
    }

    static Map settleCheckout(Map context, Map prepared) {
        if (prepared.parkingSession?.status == 'CLOSED') return prepared
        if (prepared.invoice?.invoiceId && prepared.invoice.status == 'UNPAID') {
            String id = prepared.invoice.invoiceId
            UseCaseScenarios.QA_INVOICES.add(id)
            UseCaseScenarios.recordQaCash(id,'checkout of local QA visitor')
            return UseCaseScenarios.expect(context.role,'GET','/parking/parking-sessions/check-out/by-invoice?invoiceId='+id)
        }
        if (prepared.invoice?.invoiceId) {
            return UseCaseScenarios.expect(context.role,'GET','/parking/parking-sessions/check-out/by-invoice?invoiceId='+prepared.invoice.invoiceId)
        }
        return (Map)Support.expect(MultipartApi.send(context.role,'/parking/parking-sessions/check-out',exitRequest(context)),200)
    }

    static void close(Map context) {
        if (context && read(context)?.status == 'OPEN') settleCheckout(context,prepareCheckout(context))
    }
}
