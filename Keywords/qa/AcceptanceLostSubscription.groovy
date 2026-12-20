package qa

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AcceptanceLostSubscription {
    private static final String ROOT = '/access-control/subscriptions'
    private static final String REPORTS = '/access-control/lost-card-reports'

    static Map card(Fixtures fixtures, String lotId) {
        Map type = LastUseCaseData.cardType('REGISTERED')
        Map result = UseCaseScenarios.expect('partner_admin','POST','/access-control/cards',
            [cardTypeId:type.cardTypeId,parkingLotId:lotId],201)
        fixtures.track('qaVisitorCard',result.cardId,'partner_admin')
        return result
    }

    static void prepare(Fixtures fixtures,Map context) {
        LocalDate effective = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh'))
        Map lot = AcceptanceLot.prepareWithoutPricing(fixtures,5,effective)
        Map spaces = AcceptanceAdmissionLimits.createSpaceLane(fixtures,lot)
        AcceptanceLot.publishPrice(fixtures,lot,15000)
        UseCaseScenarios.expect('partner_admin','PATCH',lot.lotPath+'/activate')
        Map vehicle = UseCaseScenarios.vehicle(fixtures)
        Map body = [customerVehicleId:vehicle.id,ticketTypeId:lot.template.ticketTypeId,parkingLotId:lot.lot.id,
            periodQuantity:1,requestedEffectiveFrom:effective.toString(),
            physicalCardRequested:false,registrationRequestId:Support.nonexistent()]
        Map hold = UseCaseScenarios.expect('customer','POST',ROOT+'/me/space-selection/hold',
            body+[parkingSpaceId:spaces.spaceId])
        fixtures.track('registrationSpaceHold',hold.holdId,'customer')
        Map created = UseCaseScenarios.expect('customer','POST',ROOT+'/me',
            body + [parkingSpaceId:hold.selectedParkingSpaceId,parkingSpaceHoldId:hold.holdId],201)
        String id = created.subscriptionId
        context.putAll([lot:lot.lot.id,lane:spaces.laneId,operationalVehicleType:lot.template.vehicleTypeId,vehicle:vehicle,subscription:created,cards:[]])
        fixtures.track('subscription',id,'customer')
        Map approved = UseCaseScenarios.expect('partner_admin','PATCH',ROOT+'/'+id+'/approve')
        if (approved.status == 'PENDING_PAYMENT') pay(UseCaseScenarios.purchaseInvoice(id))
        if (UseCaseScenarios.ownSubscription(id).status == 'PENDING_SPACE') {
            UseCaseScenarios.expect('customer','PUT',ROOT+'/me/'+id+'/space-selection',[parkingSpaceId:spaces.spaceId])
            UseCaseScenarios.expect('customer','POST',ROOT+'/me/'+id+'/space-selection/confirm')
        }
        Map original = card(fixtures,lot.lot.id)
        context.card = original
        context.cards.add(original.cardId)
        Map deposit = UseCaseScenarios.expect('customer','POST',ROOT+'/me/'+id+'/physical-card-request',null,201)
        Map bill = deposit.invoice instanceof Map ? deposit.invoice : deposit
        if (bill.invoiceId && bill.status == 'UNPAID') pay(bill.invoiceId)
        Map subscription = UseCaseScenarios.expect('partner_admin','PATCH',ROOT+'/'+id+'/assign-card')
        Support.check(subscription.cardId == original.cardId,'Expected the only registered inventory card from the isolated lot.')
        context.subscription = subscription
    }

    static Map admit(Fixtures fixtures,Map context) {
        String role = 'partner_admin'
        String path = '/parking/parking-sessions/check-in'
        Map request = [cardUid:context.card.uid,laneId:context.lane,
            vehicleTypeId:context.operationalVehicleType,licensePlate:context.vehicle.data.licensePlate]
        Map hold = UseCaseScenarios.expect(role,'POST',path+'/space-holds',request+[requestId:Support.nonexistent()],201)
        fixtures.track('spaceHold',hold.holdId,role)
        Map entered = (Map)Support.expect(MultipartApi.send(role,path,request+[spaceHoldId:hold.holdId]),201)
        fixtures.resources.removeAll { it.type == 'spaceHold' && it.id == hold.holdId }
        return entered
    }

    static Map report(Map reference, String note, List cases) {
        Map result = UseCaseScenarios.expect('partner_admin','POST',REPORTS,reference + [
            timeOfLost:Instant.now().toString(),reporterName:'QA Tester',reporterPhone:'0900000101',
            identifyCard:'012345678901',note:note],201)
        cases.add(result.lostCardReport.lostCardReportId)
        return result
    }

    static Map resolve(Fixtures fixtures, Map context, Map report) {
        if (report.invoice.status == 'UNPAID') pay(report.invoice.invoiceId)
        Map next = card(fixtures,context.lot)
        context.cards.add(next.cardId)
        Map resolved = UseCaseScenarios.expect('partner_admin','PATCH',
            REPORTS+'/'+report.lostCardReport.lostCardReportId+'/resolve',[newCardId:next.cardId])
        Map saved = resolved.lostCardReport
        Support.check(saved.status == 'RESOLVED' && saved.resolvedAt && saved.resolvedBy,
            'Lost-card decision must persist the operator and resolution time.')
        Support.check(resolved.subscription.cardId == next.cardId,'The subscription must use the replacement card.')
        Map stored = UseCaseScenarios.expect('partner_admin','GET','/access-control/cards/'+next.cardId)
        Support.check(stored.status == 'ASSIGNED','The replacement card must be assigned.')
        return resolved
    }

    private static void pay(String id) {
        UseCaseScenarios.QA_INVOICES.add(id)
        UseCaseScenarios.recordQaCash(id,'isolated QA subscription lost-card test')
    }

    static void cleanup(Fixtures fixtures, Map context, List reports) {
        if (!context.subscription) return
        reports.reverseEach { String id ->
            Map report = UseCaseScenarios.expect('partner_admin','GET',REPORTS+'/'+id)
            if (report.lostCardReport.status != 'OPEN') return
            if (report.invoice.status == 'UNPAID') {
                UseCaseScenarios.expect('partner_admin','PATCH',REPORTS+'/'+id+'/cancel',[cancelReason:'QA cleanup'])
            } else if (report.invoice.status == 'PAID') {
                resolve(fixtures,context,report)
            }
        }
        if (context.visit) LocalAcceptanceDb.closeSyntheticVisit(context.visit.parkingSessionId,
            context.visit.licensePlateInNormalized,context.lot,context.card.cardId)
        String id = context.subscription.subscriptionId
        if (UseCaseScenarios.ownSubscription(id).status == 'ACTIVE') {
            LocalAcceptanceDb.prepareQaSubscriptionExpiry(id,context.vehicle.id)
            UseCaseScenarios.expect('partner_admin','PATCH',ROOT+'/'+id+'/expire')
        }
        context.cards.reverseEach { String cardId ->
            UseCaseScenarios.expect('partner_admin','DELETE','/access-control/cards/'+cardId)
        }
    }
}
