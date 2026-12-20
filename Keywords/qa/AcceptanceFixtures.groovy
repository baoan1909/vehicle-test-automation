package qa

import java.time.LocalDate
import java.time.ZoneId

/** Read and select a compatible published lot for the account's disposable vehicle. */
class AcceptanceFixtures {
    static List<Map> operationalLots() {
        Set publicIds = Support.list('anonymous','/public/parking-lots').collect { it.parkingLotId } as Set
        Set partnerIds = Support.list('partner_admin','/parking/parking-lots').collect { it.parkingLotId } as Set
        Support.list('parking_manager','/parking/parking-lots').findAll {
            it.status == 'ACTIVE' && publicIds.contains(it.parkingLotId) && partnerIds.contains(it.parkingLotId)
        }.sort { it.parkingLotId }
    }

    static Map renewalQuoteTicket() {
        Set managedLots = operationalLots().collect { it.parkingLotId } as Set
        LocalDate today = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))
        List<Map> candidates = Support.list('customer','/access-control/subscriptions/me')
                .findAll { it.status == 'ACTIVE' && it.subscriptionId && it.effectiveTo &&
                        it.ticketTypeId && managedLots.contains(it.parkingLotId) }
                .sort { it.effectiveTo }
        for (Map ticket in candidates) {
            if (LocalDate.parse(ticket.effectiveTo.toString()).isBefore(today)) continue
            try {
                UseCaseScenarios.requireRenewalPrice(ticket, ticket.ticketTypeId.toString())
                return [id:ticket.subscriptionId, data:ticket]
            } catch (PreconditionMissing absentPrice) {
                // Another owned, active ticket can have a published price at its renewal date.
            }
        }
        Map disposable = UseCaseScenarios.activeOwnedSubscription(true)
        UseCaseScenarios.requireRenewalPrice(disposable.data, disposable.data.ticketTypeId.toString())
        disposable
    }

    static boolean selectable(Map preview, String spaceId = null) {
        List spaces = (preview.zones ?: []).collectMany { it.spaces ?: [] }
        spaces.any { space -> space.selectable == true && (!spaceId || space.parkingSpaceId == spaceId) }
    }

    static Map findRegistrationSpace(String customerVehicleId, String ticketCode = 'MONTHLY',
            LocalDate start = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(1)) {
        for (Map lot in operationalLots()) {
            Map ticketType = Support.list('anonymous','/public/pricing/ticket-types?parkingLotId=' + lot.parkingLotId)
                    .find { it.code == ticketCode } as Map
            if (!ticketType) continue
            Map body = [customerVehicleId:customerVehicleId, ticketTypeId:ticketType.ticketTypeId,
                parkingLotId:lot.parkingLotId, periodQuantity:1, requestedEffectiveFrom:start.toString(),
                physicalCardRequested:false]
            Map response = Support.api('customer','POST','/access-control/subscriptions/me/space-selection/preview',body)
            String message = response.body?.message?.toString() ?: ''
            if (response.status == 409 && message.toLowerCase(Locale.ROOT).contains('price')) continue
            Map preview = Support.expect(response,200,'Preview an owned QA registration at the prepared lot') as Map
            if (preview.spaceSelectionRequired == true && selectable(preview)) return body
        }
        throw new PreconditionMissing('None of the prepared parking lots has a published '+ticketCode+' ticket and selectable space for '+start+'.')
    }

    /** Prepare a reusable local fixture without changing manually prepared vehicles or allocations. */
    static Map createActiveFreeSubscription(Fixtures fixtures) {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'QA fixture setup uses loopback only.')
        Map car = UseCaseScenarios.vehicle(fixtures)
        LocalDate today = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))
        Map body = findRegistrationSpace(car.id.toString(),'FREE',today)
        body.registrationRequestId = UUID.randomUUID().toString()
        String root = '/access-control/subscriptions'
        Map hold = UseCaseScenarios.expect('customer','POST',root+'/me/space-selection/hold',body)
        Support.check(hold.holdId && hold.selectedParkingSpaceId,'FREE QA subscription needs an owned temporary space hold.')
        fixtures.track('registrationSpaceHold',hold.holdId,'customer')
        body.parkingSpaceId = hold.selectedParkingSpaceId
        body.parkingSpaceHoldId = hold.holdId
        Map created = UseCaseScenarios.expect('customer','POST',root+'/me',body,201)
        Support.check(created.subscriptionId,'QA registration must expose its ID.')
        fixtures.track('subscription',created.subscriptionId,'customer')
        Map approved = UseCaseScenarios.expect('partner_admin','PATCH',root+'/'+created.subscriptionId+'/approve')
        Support.check(approved.status != 'PENDING_PAYMENT','A FREE QA fixture unexpectedly requires purchase payment.')
        Map activated = UseCaseScenarios.activateSelection(created.subscriptionId.toString())
        Support.check(activated.status=='ACTIVE','The QA subscription must activate before its dependent scenario.')
        [subscriptionId:created.subscriptionId, customerVehicleId:car.id, parkingLotId:body.parkingLotId]
    }

    static Map getOrCreateFreePhysicalCardBase() {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'], 'QA fixture setup uses loopback only.')
        File checkpoint = new File(Support.projectDir(),'.local/qa-physical-card-base.json')
        Map state = checkpoint.isFile() ? Support.readJson(checkpoint) : [:]
        if (!state.subscriptionId) return createFreePhysicalCardBase()

        Support.check(state.ownership=='QA_ONLY' && state.customerVehicleId,
            'The stored subscription and vehicle must be dedicated QA fixtures.')
        String path = '/access-control/subscriptions/' + state.subscriptionId
        Map current = Support.api('customer','GET',path)
        if (current.status==404) return createFreePhysicalCardBase()

        Map subscription = (Map)Support.expect(current,200,'Read the saved QA subscription.')
        Map vehicle = (Map)Support.expect(
            Support.api('customer','GET','/people/customer-vehicles/'+state.customerVehicleId),200,'Read the saved QA vehicle.')
        Support.check(subscription.customerVehicleId?.toString()==state.customerVehicleId?.toString() &&
            vehicle.brand?.startsWith('QA Automation UC11-UC20'),'The saved subscription must reference the dedicated QA vehicle.')
        if (subscription.status in ['EXPIRED','CANCELLED','REJECTED','TERMINATED'] ||
            (subscription.status=='ACTIVE' && subscription.effectiveTo &&
                LocalDate.parse(subscription.effectiveTo.toString()).isBefore(LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))))) {
            return createFreePhysicalCardBase()
        }
        Support.check(subscription.status=='ACTIVE','The saved QA subscription must be ACTIVE.')
        state
    }

    static Map createFreePhysicalCardBase() {
        Fixtures fixtures = new Fixtures()
        try {
            Map state = createActiveFreeSubscription(fixtures) + [ownership:'QA_ONLY',
                createdAt:java.time.Instant.now().toString(),
                purpose:'Reusable QA physical card on the prepared SPACE lot.']
            UseCaseScenarios.savePrivate('qa-physical-card-base',state)
            fixtures.resources.clear()
            return state
        } finally {
            fixtures.close()
            Support.check(fixtures.cleanupFailures.isEmpty(),'QA fixture cleanup failed: '+fixtures.cleanupFailures.join('; '))
        }
    }

    static Map ensureIssuedPhysicalCard() {
        File project=Support.projectDir()
        File checkpoint = new File(project,'.local/qa-physical-card-base.json')
        Map state = getOrCreateFreePhysicalCardBase()
        String id=state.subscriptionId
        Map vehicle=(Map)Support.expect(Support.api('customer','GET','/people/customer-vehicles/'+state.customerVehicleId),200)
        Support.check(vehicle.brand?.toString()?.startsWith('QA Automation UC11-UC20'),'Physical-card setup requires the owned QA subscription vehicle.')
        Map sub=(Map)Support.expect(Support.api('customer','GET','/access-control/subscriptions/'+id),200)
        Support.check(sub.status=='ACTIVE','Reusable QA subscription must be ACTIVE.')
        if(sub.physicalCardStatus=='NOT_REQUESTED' || !sub.physicalCardStatus){
         Map invoice=(Map)Support.expect(Support.api('customer','POST','/access-control/subscriptions/me/'+id+'/physical-card-request'),201,'Request physical card for QA subscription')
         state.qaPhysicalCardInvoiceId=invoice.invoiceId ?: invoice.invoice?.invoiceId
         checkpoint.setText(Support.JSON.toJson(state),'UTF-8')
        }
        sub=(Map)Support.expect(Support.api('customer','GET','/access-control/subscriptions/'+id),200)
        List invoices=Support.list('partner_admin','/billing/invoices?subscriptionId='+id)
        Map deposit=(Map)invoices.find { it.purpose=='SUBSCRIPTION_CARD_DEPOSIT' && it.status=='UNPAID' }
        if(deposit){
         UseCaseScenarios.QA_INVOICES.add(deposit.invoiceId.toString())
         UseCaseScenarios.recordQaCash(deposit.invoiceId.toString(),'physical card prerequisite - local synthetic cash only')
        }
        sub=(Map)Support.expect(Support.api('customer','GET','/access-control/subscriptions/'+id),200)
        if(sub.physicalCardStatus=='WAITING_INVENTORY'){
         Map cardType=LastUseCaseData.cardType('REGISTERED')
         Map card=(Map)Support.expect(Support.api('partner_admin','POST','/access-control/cards',[cardTypeId:cardType.cardTypeId,parkingLotId:sub.parkingLotId]),201,'Create dedicated registered card inventory')
         state.createdCardId=card.cardId
        }
        if(sub.physicalCardStatus!='ASSIGNED') Support.expect(Support.api('partner_admin','PATCH','/access-control/subscriptions/'+id+'/assign-card'),200,'Assign paid physical card')
        sub=(Map)Support.expect(Support.api('customer','GET','/access-control/subscriptions/'+id),200)
        Support.check(sub.physicalCardStatus=='ASSIGNED' && sub.cardId,'QA subscription must have an assigned physical card.')
        Map receipt = verifiedPhysicalCardDeposit(id, sub.parkingLotId, state.qaPhysicalCardInvoiceId)
        state.qaPhysicalCardInvoiceId=receipt.invoiceId
        state.qaLostCardSubscriptionId=id;state.qaPhysicalCardId=sub.cardId
        checkpoint.setText(Support.JSON.toJson(state),'UTF-8')
        Map config=Support.config();config.qaLostCardSubscriptionId=id
        new File(project,'.local/config.json').setText(Support.JSON.toJson(config),'UTF-8')
        state
    }

    private static Map verifiedPhysicalCardDeposit(String subscriptionId, Object parkingLotId, Object invoiceId) {
        List invoices = Support.list('partner_admin','/billing/invoices?subscriptionId='+subscriptionId)
        Map deposit = (Map)invoices.find {
            it.purpose=='SUBSCRIPTION_CARD_DEPOSIT' && it.status=='PAID' &&
                (!invoiceId || it.invoiceId?.toString()==invoiceId.toString())
        }
        Support.check(deposit?.invoiceId,'The issued QA card must have a paid deposit invoice.')
        Map receipt = (Map)Support.expect(
            Support.api('partner_admin','GET','/billing/invoices/'+deposit.invoiceId),200,'Read the QA deposit.')
        Support.check(receipt.status=='PAID' && receipt.subscriptionId?.toString()==subscriptionId &&
            receipt.parkingLotId?.toString()==parkingLotId?.toString() && receipt.paidAt,
            'The paid deposit must reference the same QA subscription and lot.')
        List payments = (receipt.payments ?: []).findAll {
            it.status=='SUCCESS' && it.paymentMethod=='CASH' && it.invoiceId?.toString()==deposit.invoiceId.toString()
        }
        BigDecimal paid = payments.sum(0G) { new BigDecimal(it.amount.toString()) }
        Support.check(payments.size()==1 && paid>0 && paid.compareTo(new BigDecimal(receipt.finalAmount.toString()))==0,
            'The QA deposit must have one successful cash payment matching the invoice total.')
        receipt
    }


    static Map ticketAvailabilityPair(Fixtures fixtures) {
        List lots = Support.list('anonymous', '/public/parking-lots')
        Map catalog = [:]
        for (Map lot : lots) {
            if (lot.parkingLotId) {
                catalog[lot.parkingLotId] = Support.list('anonymous',
                    '/public/pricing/ticket-types?parkingLotId=' + lot.parkingLotId)
            }
        }
        Map pair = [:]
        for (Map.Entry origin : catalog.entrySet()) {
            for (Map.Entry target : catalog.entrySet()) {
                if (origin.key != target.key && !pair) {
                    def otherType = origin.value.find { ticket ->
                        ticket.code in ['MONTHLY','QUARTERLY','YEARLY','FREE'] &&
                            !target.value.any { offered -> offered.ticketTypeId == ticket.ticketTypeId }
                    }
                    if (otherType) pair = [ticket:otherType, target:target.key]
                }
            }
        }
        if (!pair) {
            assert URI.create(Support.api()).host in ['localhost','127.0.0.1']
            List managed = AcceptanceFixtures.operationalLots()
            if (managed.size() < 2) throw new PreconditionMissing('Cần hai bãi local đã kích hoạt thuộc đối tác QA.')
            String origin = managed[0].parkingLotId
            String target = managed[1].parkingLotId
            def yearly = catalog[origin]?.find { ticket -> ticket.code == 'YEARLY' &&
                catalog[target]?.any { shared -> shared.ticketTypeId == ticket.ticketTypeId } }
            if (!yearly) throw new PreconditionMissing('Hai bãi QA cần có loại vé năm để tạo danh mục chênh lệch.')
            String availability = '/catalog/parking-lots/' + target + '/availability'
            Map before = UseCaseScenarios.expect('partner_admin', 'GET', availability)
            assert !(before.excludedTicketTypeIds ?: []).contains(yearly.ticketTypeId)
            fixtures.resources << [type:'restoreTicketAvailability', id:yearly.ticketTypeId,
                lotId:target, role:'partner_admin']
            Map configured = UseCaseScenarios.expect('partner_admin', 'PUT',
                availability + '/ticket-types/' + yearly.ticketTypeId, [enabled:false])
            assert configured.excludedTicketTypeIds.contains(yearly.ticketTypeId)
            pair = [ticket:yearly, target:target]
        }
        return pair
    }
}
