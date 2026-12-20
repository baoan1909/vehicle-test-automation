package qa
import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant

/** Stateful UC11–UC20 tests. Every changed resource is a QA-created fixture. */
class UseCaseScenarios {
    static final Map<String,Map> OPEN_SESSIONS=[:]
    static final Map<String,Map> RESERVATIONS=[:]
    static final Set<String> QA_INVOICES=[] as Set
    static File privateFile(String name) { new File(Support.projectDir(),'.local/'+name+'.json') }
    static void savePrivate(String name,Map values) {
        File file=privateFile(name);file.parentFile.mkdirs();file.setText(Support.JSON.toJson(values),'UTF-8')
    }
    static Map readPrivate(String name) {
        File file=privateFile(name);file.exists() ? Support.readJson(file) : [:]
    }

    static Map expect(String role,String method,String path,Object body=null,int status=200) {
        (Map)Support.expect(Support.api(role,method,path,body),status)
    }
    static Map vehicle(Fixtures f,String role='customer',String customerId=null) {
        Map body=[vehicleTypeId:UseCaseData.canonicalVehicleType().vehicleTypeId,licensePlate:UseCaseData.plate(),
            brand:'QA Automation UC11-UC20 '+f.runId,color:'QA Blue',isDefault:false]
        if(customerId) body.customerId=customerId
        Map value=expect(role,'POST','/people/customer-vehicles/me',body,201)
        Support.check(value.customerVehicleId && value.status=='ACTIVE','QA vehicle must be created ACTIVE with an ID.')
        f.track('vehicle',value.customerVehicleId,role)
        [id:value.customerVehicleId,data:value,payload:body,role:role]
    }
    static Map subscription(Fixtures f,Map options=[:]) {
        Map car=vehicle(f)
        Map body=[customerVehicleId:car.id,ticketTypeId:UseCaseData.ticketType((options.ticketCode ?: 'MONTHLY').toString()).ticketTypeId,
            parkingLotId:UseCaseData.publicLot().parkingLotId,periodQuantity:1,
            requestedEffectiveFrom:LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).plusDays(options.today ? 0 : 1).toString(),
            physicalCardRequested:options.physicalCard==true]
        Map value=expect('customer','POST','/access-control/subscriptions/me',body,201)
        Support.check(value.subscriptionId && value.status=='PENDING','A new request must await approval, with no active access.')
        f.track('subscription',value.subscriptionId,'customer')
        [id:value.subscriptionId,data:value,payload:body,vehicle:car]
    }
    static Map ownSubscription(String id) { expect('customer','GET','/access-control/subscriptions/'+id) }
    static Map invoice(String id) { expect('partner_admin','GET','/billing/invoices/'+id) }

    static void requireFees(String transactionType) {
        Map response=Support.api('system_admin','POST','/billing/admin/platform-fees/preview',[
            transactionType:transactionType,effectiveAt:Instant.now().toString(),grossAmount:10000,customerPaidAmount:10000])
        if(response.status==409 && response.body?.message?.toString()?.contains('No effective platform fee configuration'))
            throw new PreconditionMissing('ENV-UC11-20-FEE: local platform fee configuration has no effective version; required for '+transactionType+'. No external payment was sent.')
        Map preview=(Map)Support.expect(response,200,'Check required platform fee configuration')
        if(preview.configurationFound==false)
            throw new PreconditionMissing('ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for '+transactionType+'. No payment was attempted.')
    }
    static void requireRenewalPrice(Map subscription,String ticketTypeId) {
        LocalDate next=LocalDate.parse(subscription.effectiveTo.toString()).plusDays(1)
        String query='?parkingLotId='+subscription.parkingLotId
        List plans=Support.list('anonymous','/public/pricing/price-plans'+query+'&appliesTo=CUSTOMER&effectiveDate='+next)
        Set planIds=plans.collect { it.pricePlanId } as Set
        List rules=Support.list('anonymous','/public/pricing/price-rules'+query+'&ticketTypeId='+ticketTypeId)
        if(!rules.any { planIds.contains(it.pricePlanId) && it.isActive==true })
            throw new PreconditionMissing('ENV-UC11-20-PRICE: no published subscription price applies on the renewal start date '+next+'. Existing plans expire before this QA ticket renews.')
    }

    static void recordQaCash(String invoiceId,String marker) {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],'QA payment records are restricted to loopback APIs.')
        Support.check(QA_INVOICES.contains(invoiceId),'Refusing to record payment against an invoice not created by this QA run.')
        Map detail=invoice(invoiceId)
        Map value=detail.invoice instanceof Map ? (Map)detail.invoice : detail
        Object amount=value.finalAmount
        Support.check(amount!=null && new BigDecimal(amount.toString()).signum()>0,'QA invoice must have a positive finalAmount.')
        expect('partner_admin','POST','/billing/invoices/'+invoiceId+'/payments',[
            paymentMethod:'CASH',amount:amount,transactionRef:Support.unique(),
            note:'QA AUTOMATION LOCAL ONLY - synthetic cash record, no bank transfer - '+marker],201)
    }
    static String purchaseInvoice(String subscriptionId) {
        Map row=(Map)Support.list('partner_admin','/billing/invoices?subscriptionId='+subscriptionId+'&status=UNPAID').find { it.purpose=='SUBSCRIPTION_PURCHASE' || it.purpose=='SUBSCRIPTION' }
        if(!row) row=(Map)Support.list('partner_admin','/billing/invoices?subscriptionId='+subscriptionId+'&status=UNPAID').find()
        if(!row) throw new PreconditionMissing('No unpaid invoice was returned for the QA subscription approval.')
        row.invoiceId
    }
    static Map activateSelection(String id) {
        Map current=ownSubscription(id)
        if(current.status=='PENDING_SPACE') {
            Map selection=expect('customer','GET','/access-control/subscriptions/me/'+id+'/space-selection')
            Map space=(Map)((List)(selection.spaces ?: [])).find { it.selectable==true }
            if(!space) throw new PreconditionMissing('No selectable space for the dedicated QA subscription.')
            expect('customer','PUT','/access-control/subscriptions/me/'+id+'/space-selection',[parkingSpaceId:space.parkingSpaceId])
            expect('customer','POST','/access-control/subscriptions/me/'+id+'/space-selection/confirm')
            current=ownSubscription(id)
        }
        Support.check(current.status=='ACTIVE','Paid QA subscription must become ACTIVE after space confirmation.')
        current
    }
    static Map activeOwnedSubscription(boolean recoverMissing = false) {
        File checkpoint=new File(Support.projectDir(),'.local/fixtures-uc11-uc20.json')
        Map state=checkpoint.exists() ? Support.readJson(checkpoint) : [:]
        if(state.subscriptionId) {
            Map read=Support.api('customer','GET','/access-control/subscriptions/'+state.subscriptionId)
            if (read.status == 404 && recoverMissing && state.ownership == 'QA_ONLY') {
                Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],
                    'Replacement of a missing QA fixture is allowed on loopback only.')
            } else {
                return resumeOwnedQaSubscription(state, read)
            }
        }
        return createOwnedQaSubscription(checkpoint)
    }

    private static Map resumeOwnedQaSubscription(Map state, Map read) {
        Support.check(read.status==200,'Saved QA subscription is no longer readable by the configured customer; review the private fixture checkpoint.')
        Map car=expect('customer','GET','/people/customer-vehicles/'+state.customerVehicleId)
        Support.check(car.brand?.toString()?.startsWith('QA Automation UC11-UC20 '),'Saved vehicle is not a dedicated QA fixture.')
        Map current=(Map)read.body.data
        if(current.status=='PENDING') {
            expect('partner_admin','PATCH','/access-control/subscriptions/'+state.subscriptionId+'/approve')
            current=ownSubscription(state.subscriptionId.toString())
        }
        if(current.status=='PENDING_PAYMENT') {
            requireFees('SUBSCRIPTION_PURCHASE')
            String invoiceId=purchaseInvoice(state.subscriptionId.toString());QA_INVOICES.add(invoiceId)
            recordQaCash(invoiceId,'reusable QA subscription')
        }
        current=activateSelection(state.subscriptionId.toString())
        return [id:state.subscriptionId,data:current,vehicle:[id:state.customerVehicleId,data:car,payload:[licensePlate:car.licensePlate,vehicleTypeId:car.vehicleTypeId]]]
    }

    private static Map createOwnedQaSubscription(File checkpoint) {
        Fixtures setup=new Fixtures()
        try {
            Map created=subscription(setup,[today:true,ticketCode:'FREE'])
            Map state=[ownership:'QA_ONLY',createdAt:Instant.now().toString(),subscriptionId:created.id,
                customerVehicleId:created.vehicle.id,parkingLotId:created.payload.parkingLotId,
                purpose:'One reusable FREE local QA subscription for quote, QR admission and history tests; no purchase payment is sent.']
            checkpoint.parentFile.mkdirs()
            checkpoint.setText(Support.JSON.toJson(state),'UTF-8')
            // Reuse this deliberately isolated dataset across cases.
            setup.resources.clear()
            return activeOwnedSubscription()
        } finally { setup.close() }
    }
    static String qr(String id, String customerRole='customer') {
        Map value=expect(customerRole,'POST','/access-control/subscriptions/me/'+id+'/qr')
        String payload=(value.qrPayload ?: value.payload)?.toString()
        Support.check(payload,'QR issue must return a payload.')
        payload
    }
    static Map admission(Fixtures f, Map providedSubscription=null, String customerRole='customer') {
        Map sub=providedSubscription ?: activeOwnedSubscription()
        String payload=qr(sub.id.toString(), customerRole)
        Map body=[subscriptionQrPayload:payload,laneId:UseCaseData.lane('IN',sub.data.parkingLotId.toString()).laneId,
            vehicleTypeId:sub.vehicle.data.vehicleTypeId,licensePlate:sub.vehicle.data.licensePlate]
        Map preview=expect(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/check-in/preview',body)
        Map request=new LinkedHashMap(body)
        String holdId
        if(preview.trackingMode=='SPACE') {
            Map response=Support.api(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/check-in/space-holds',body+[requestId:Support.nonexistent()])
            if(response.status==409 && response.body?.message?.toString()?.contains('Allocated parking space is no longer eligible'))
                throw new PreconditionMissing('BUG-UC18-HOLD: valid allocated QA space is rejected by check-in hold. See the dedicated hold test; dependent check-in/check-out/history scenario cannot proceed.')
            Map hold=(Map)Support.expect(response,201,'Prepare a QA admission hold')
            Support.check(hold.holdId,'SPACE check-in must return a hold ID.')
            holdId=hold.holdId.toString();request.spaceHoldId=holdId
            f.track('spaceHold',holdId,UseCaseData.operatorRole())
        }
        Map result=(Map)Support.expect(MultipartApi.send(UseCaseData.operatorRole(),'/parking/parking-sessions/check-in',request+[note:'QA AUTOMATION UC11-UC20']),201)
        String id=(result.parkingSessionId ?: result.parkingSession?.parkingSessionId)?.toString()
        Support.check(id,'Check-in response must include a parking session ID.')
        Map context=[id:id,subscription:sub,qr:payload,request:request,preview:preview,result:result]
        OPEN_SESSIONS[id]=context
        savePrivate('qa-open-sessions',OPEN_SESSIONS)
        f.resources.removeAll { it.type=='spaceHold' && it.id==holdId }
        f.track('parkingSession',id,UseCaseData.operatorRole())
        context
    }
    static Map checkout(Map context,String plate=null) {
        Map request=[laneId:UseCaseData.lane('OUT',context.subscription.data.parkingLotId.toString()).laneId,subscriptionQrPayload:context.qr,
            licensePlate:plate ?: context.subscription.vehicle.data.licensePlate,note:'QA AUTOMATION UC11-UC20 CHECKOUT']
        Map response=MultipartApi.send(UseCaseData.operatorRole(),'/parking/parking-sessions/check-out',request)
        (Map)Support.expect(response,200,'Complete isolated QA subscription session')
    }
    static void cleanupSession(String id) {
        Map context=OPEN_SESSIONS[id] ?: (Map)readPrivate('qa-open-sessions')[id]
        if(!context) throw new IllegalStateException('No private QA session cleanup context for '+id)
        List rows=Support.list(UseCaseData.operatorRole(),'/parking/parking-sessions?keyword='+Support.encode(context.subscription.vehicle.data.licensePlate))
        Map row=(Map)rows.find { it.parkingSessionId==id }
        if(row?.status=='OPEN') checkout(context)
        List verified=Support.list(UseCaseData.operatorRole(),'/parking/parking-sessions?keyword='+Support.encode(context.subscription.vehicle.data.licensePlate))
        Support.check(verified.find { it.parkingSessionId==id }?.status=='CLOSED','QA parking session must be CLOSED after cleanup.')
        OPEN_SESSIONS.remove(id)
        Map checkpoint=readPrivate('qa-open-sessions');checkpoint.remove(id);savePrivate('qa-open-sessions',checkpoint)
    }
    static Map guestRequest(String method,String id,String access,Object body=null) {
        Map headers=['Accept':'application/json','X-Reservation-Access':access]
        if(body!=null) headers['Content-Type']='application/json'
        Map response=Support.http(method,Support.api()+'/public/parking/reservations/'+id,body==null ? null : Support.JSON.toJson(body),headers)
        [status:response.status,body:Support.parse(response.raw.toString()),headers:response.headers,path:'/public/parking/reservations/'+id]
    }
    static Map reservation(Fixtures f,boolean guest=false) {
        requireFees('RESERVATION_PREPAYMENT')
        Map lot=UseCaseData.publicLot();Map type=UseCaseData.vehicleType()
        List options=Support.list('anonymous','/public/parking/reservations/options?'+Support.query([parkingLotId:lot.parkingLotId,vehicleTypeId:type.vehicleTypeId]))
        Map option=(Map)options.find { ((Number)it.available).longValue()>0 && (it.trackingMode=='CAPACITY' || it.spaces) }
        if(!option) throw new PreconditionMissing('No reservation option has available capacity for the QA vehicle.')
        Map body=[parkingLotId:lot.parkingLotId,zoneId:option.zoneId,vehicleTypeId:type.vehicleTypeId,
            parkingSpaceId:option.trackingMode=='SPACE' ? option.spaces.first().parkingSpaceId : null,
            licensePlate:UseCaseData.plate(),policyAccepted:true]
        Map creation=Support.api(guest ? 'anonymous':'customer','POST',guest ? '/public/parking/reservations':'/parking/reservations',body)
        if(creation.status==409 && creation.body?.message?.toString()?.contains('SePay integration is disabled'))
            throw new PreconditionMissing('ENV-UC11-20-SEPAY: guest reservation requires an enabled local SePay integration.')
        Map value=(Map)Support.expect(creation,201)
        Support.check(value.reservationId && value.invoiceId && value.status=='PENDING_PAYMENT','Reservation must wait for payment and expose invoice ID.')
        String id=value.reservationId.toString()
        QA_INVOICES.add(value.invoiceId.toString())
        RESERVATIONS[id]=[id:id,guest:guest,access:value.accessToken,payload:body,data:value]
        savePrivate('qa-reservations',RESERVATIONS)
        f.track('reservation',id,guest ? 'anonymous':'customer')
        RESERVATIONS[id]
    }
    static Map readReservation(Map context) {
        context.guest ? (Map)Support.expect(guestRequest('GET',context.id.toString(),context.access.toString()),200) :
            expect('customer','GET','/parking/reservations/'+context.id)
    }
    static void cleanupReservation(String id) {
        Map context=RESERVATIONS[id] ?: (Map)readPrivate('qa-reservations')[id]
        if(!context) throw new IllegalStateException('No private QA reservation context.')
        Map value=readReservation(context)
        if(value.status=='PENDING_PAYMENT') {
            recordQaCash(value.invoiceId.toString(),'cancel unused QA reservation during cleanup')
            value=readReservation(context)
        }
        if(value.status=='HELD') {
            if(context.guest) Support.expect(guestRequest('POST',id+'/cancel',context.access.toString()),200)
            else expect('customer','POST','/parking/reservations/'+id+'/cancel')
        }
        Support.check(readReservation(context).status in ['CANCELLED','EXPIRED'],'QA reservation must release its space after cleanup.')
        RESERVATIONS.remove(id)
        Map checkpoint=readPrivate('qa-reservations');checkpoint.remove(id);savePrivate('qa-reservations',checkpoint)
    }

    static void run(Map spec,Fixtures f) {
        switch(spec.workflow.toString()) {
            case 'customerScope':
                Set global=Support.list('system_admin','/people/customers').collect { it.customerId } as Set
                ['partner_admin','parking_manager','employee'].each { role ->
                    List visible=Support.list(role,'/people/customers')
                    Support.check(visible.every { global.contains(it.customerId) },'Scoped customer list contains an unknown profile.')
                };break
            case 'customerProvidedAccountLifecycle':
                Map before=(Map)Support.list('system_admin','/people/customers').find { it.accountEmail==Support.account('customer').username }
                if(!before || before.approvalStatus!='APPROVED') throw new PreconditionMissing('The supplied customer test account must have an APPROVED profile for this reversible lifecycle test.')
                String path='/people/customers/'+before.customerId
                Map profile=[:]
                ['fullName','dateOfBirth','gender','phoneNumber','identifyCard','status'].each { key -> profile[key]=before.userProfile[key] }
                Map original=[userProfile:profile,customer:[customerType:before.customerType]]
                savePrivate('qa-customer-restore',[path:path,body:original,status:before.status])
                try {
                    expect('system_admin','PUT',path,[userProfile:profile+[fullName:'QA Automation Customer'],customer:[customerType:before.customerType]])
                    Support.check(expect('system_admin','GET',path).userProfile.fullName=='QA Automation Customer','Customer profile update must persist.')
                    Support.check(expect('system_admin','PATCH',path+'/inactivate').status=='INACTIVE','Inactivation must persist.')
                    Support.check(expect('system_admin','PATCH',path+'/activate').status=='ACTIVE','Approved customer must be reactivated.')
                } finally {
                    expect('system_admin','PUT',path,original)
                    expect('system_admin','PATCH',path+(before.status=='ACTIVE' ? '/activate':'/inactivate'))
                    Map restored=expect('system_admin','GET',path)
                    Support.check(restored.userProfile.fullName==profile.fullName && restored.status==before.status,'Provided customer profile must be restored exactly.')
                    savePrivate('qa-customer-restore',[:])
                }
                break
            case 'publicDirectory':
                List rows=Support.list('anonymous','/public/parking-lots/directory')
                Support.check(rows.every { it.status=='ACTIVE' && it.parkingLotId && it.name && it.latitude!=null && it.longitude!=null },'Public directory must contain usable published lots only.')
                rows.each { row -> ['createdBy','updatedBy','organizationId'].each { key -> Support.check(!row.containsKey(key),'Public directory leaks internal field '+key) } }
                break
            case 'vehicleLifecycle':
                Map v=vehicle(f);String path='/people/customer-vehicles/'+v.id
                Map updated=expect('customer','PUT',path,v.payload+[color:'QA White'])
                Support.check(updated.color=='QA White','Vehicle update must persist the requested color.')
                Support.check(expect('customer','GET',path).color=='QA White','Read after update must match.')
                Support.check(expect('customer','PATCH',path+'/inactivate').status=='INACTIVE','Inactivate must persist.')
                Support.expect(Support.api('customer','PATCH',path+'/mark-default'),400,'Inactive vehicle cannot be default')
                expect('customer','PATCH',path+'/activate')
                Support.check(expect('customer','PATCH',path+'/mark-default').isDefault==true,'Mark default must persist.')
                Support.check(expect('customer','PATCH',path+'/unmark-default').isDefault==false,'Unmark default must persist.')
                expect('customer','DELETE',path)
                Support.check(expect('customer','GET',path).status=='INACTIVE','Delete is a soft inactivation.')
                break
            case 'vehicleDuplicate':
                Map v=vehicle(f)
                Support.expect(Support.api('customer','POST','/people/customer-vehicles/me',v.payload),409,'Duplicate plate must be rejected')
                break
            case 'vehicleDefaultUniqueness':
                List original=Support.list('customer','/people/customer-vehicles/me')
                Map originalDefault=(Map)original.find { it.isDefault==true }
                try {
                    Map first=vehicle(f);Map second=vehicle(f)
                    expect('customer','PATCH','/people/customer-vehicles/'+first.id+'/mark-default')
                    expect('customer','PATCH','/people/customer-vehicles/'+second.id+'/mark-default')
                    List current=Support.list('customer','/people/customer-vehicles/me')
                    Support.check(current.count { it.isDefault==true }==1 && current.find { it.customerVehicleId==second.id }.isDefault==true,'Only the selected vehicle may remain default.')
                } finally { if(originalDefault) expect('customer','PATCH','/people/customer-vehicles/'+originalDefault.customerVehicleId+'/mark-default') }
                break
            case 'subscriptionCreateCancel':
                Map s=subscription(f);String path='/access-control/subscriptions/'+s.id
                Map read=ownSubscription(s.id.toString())
                Support.check(read.customerVehicleId==s.vehicle.id && read.status=='PENDING','Own request must be readable and pending.')
                Support.check(expect('customer','PATCH',path+'/cancel').status=='CANCELLED','Unapproved request must be cancellable.')
                break
            case 'subscriptionOverlap':
                Map s=subscription(f)
                Support.expect(Support.api('customer','POST','/access-control/subscriptions/me',s.payload),409,'Overlapping pending subscription must be rejected')
                break
            case 'subscriptionIdempotency':
                Map s=subscription(f)
                // Ordinary POST is not a retry token: an overlap must still be rejected.
                Support.expect(Support.api('customer','POST','/access-control/subscriptions/me',s.payload),409,'A duplicate request cannot create a second subscription')
                Support.check(Support.list('customer','/access-control/subscriptions/me').count { it.subscriptionId==s.id }==1,'Exactly one original request remains.')
                break
            case 'subscriptionApprovePaymentGate':
                Map s=subscription(f,[physicalCard:true])
                Map approved=expect('partner_admin','PATCH','/access-control/subscriptions/'+s.id+'/approve')
                Support.check(approved.status=='PENDING_PAYMENT','A paid product must await payment after approval.')
                Support.expect(Support.api('partner_admin','PATCH','/access-control/subscriptions/'+s.id+'/assign-card'),409,'Unpaid request must not receive a usable card')
                Support.expect(Support.api('customer','POST','/access-control/subscriptions/me/'+s.id+'/qr'),409,'Unpaid request must not produce a usable QR')
                break
            case 'subscriptionReject':
                Map s=subscription(f);String path='/access-control/subscriptions/'+s.id
                Support.expect(Support.api('partner_admin','PATCH',path+'/reject',[reason:' ']),400,'Reject requires a reason')
                Support.check(ownSubscription(s.id.toString()).status=='PENDING','Invalid rejection must leave request pending.')
                Support.check(expect('partner_admin','PATCH',path+'/reject',[reason:'QA isolated rejection']).status=='REJECTED','Reasoned rejection must persist.')
                Support.expect(Support.api('partner_admin','PATCH',path+'/approve'),409,'A rejected request cannot be approved again')
                break
            case 'subscriptionApproveTwice':
                Map s=subscription(f);String path='/access-control/subscriptions/'+s.id
                expect('partner_admin','PATCH',path+'/approve')
                Support.expect(Support.api('partner_admin','PATCH',path+'/approve'),409,'Second approval must not create another invoice')
                Support.check(Support.list('partner_admin','/billing/invoices?subscriptionId='+s.id+'&status=UNPAID').size()==1,'Only one purchase invoice must exist.')
                break
            case 'renewalQuote':
                Map s=activeOwnedSubscription();Map before=ownSubscription(s.id.toString())
                requireRenewalPrice(before,s.data.ticketTypeId.toString())
                Map quote=expect('customer','POST','/access-control/subscriptions/me/'+s.id+'/renewal/quote',[ticketTypeId:s.data.ticketTypeId,periodQuantity:1,physicalCardRequested:false])
                Support.check(quote.finalAmount!=null || quote.price!=null || quote.totalAmount!=null,'Renewal quote must contain the charge.')
                Support.check(ownSubscription(s.id.toString()).effectiveTo==before.effectiveTo,'A quote must not extend the ticket.')
                break
            case 'renewalUnpaidGate':
                requireFees('SUBSCRIPTION_RENEWAL')
                Map s=activeOwnedSubscription();Map before=ownSubscription(s.id.toString())
                Map request=[ticketTypeId:UseCaseData.ticketType('MONTHLY').ticketTypeId,periodQuantity:1,physicalCardRequested:false]
                requireRenewalPrice(before,request.ticketTypeId.toString())
                Map renewed=expect('customer','POST','/access-control/subscriptions/me/'+s.id+'/renewal',request,201)
                String invoiceId=(renewed.invoiceId ?: renewed.invoice?.invoiceId)?.toString()
                Support.check(invoiceId,'Renewal must expose its invoice ID.')
                QA_INVOICES.add(invoiceId)
                try {
                    Support.check(ownSubscription(s.id.toString()).effectiveTo==before.effectiveTo,'An unpaid renewal must not extend validity.')
                    Support.expect(Support.api('customer','POST','/access-control/subscriptions/me/'+s.id+'/renewal',request),409,'Second unpaid renewal must be rejected')
                } finally { recordQaCash(invoiceId,'complete isolated QA renewal') }
                Map after=ownSubscription(s.id.toString())
                Support.check(LocalDate.parse(after.effectiveTo.toString()).isAfter(LocalDate.parse(before.effectiveTo.toString())),'Paid renewal must extend effectiveTo.')
                break
            case 'renewalPendingRejected':
                Map s=subscription(f)
                Support.expect(Support.api('customer','POST','/access-control/subscriptions/me/'+s.id+'/renewal/quote',[ticketTypeId:s.data.ticketTypeId,periodQuantity:1]),409,'PENDING subscription is not renewable')
                break
            case 'reservationCustomerLifecycle':
            case 'reservationGuestLifecycle':
                Map r=reservation(f,spec.workflow=='reservationGuestLifecycle')
                Support.check(readReservation(r).status=='PENDING_PAYMENT','Reservation must be retrievable before payment.')
                if(r.guest) Support.expect(guestRequest('GET',r.id.toString(),'qa-invalid-access'),403,'Guest reservation requires its own access token')
                else Support.expect(Support.api('customer','POST','/parking/reservations/'+r.id+'/cancel'),409,'Unpaid reservation cannot be treated as paid cancellation')
                recordQaCash(r.data.invoiceId.toString(),'QA reservation payment')
                Support.check(readReservation(r).status=='HELD','Payment must hold the chosen space.')
                cleanupReservation(r.id.toString())
                f.resources.removeAll { it.type=='reservation' && it.id==r.id }
                break
            case 'reservationDuplicate':
                Map r=reservation(f)
                Support.expect(Support.api('customer','POST','/parking/reservations',r.payload),409,'Same plate cannot hold a second active reservation in the same zone')
                break
            case 'checkInPreview':
                Map s=activeOwnedSubscription()
                Map preview=expect(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/check-in/preview',[
                    subscriptionQrPayload:qr(s.id.toString()),laneId:UseCaseData.lane('IN').laneId,
                    vehicleTypeId:s.vehicle.data.vehicleTypeId,licensePlate:s.vehicle.data.licensePlate])
                Support.check(preview.parkingLotId==s.data.parkingLotId && preview.zoneId && preview.trackingMode,'Preview must resolve the correct lot and topology.')
                break
            case 'checkInDuplicate':
                Map context=admission(f)
                Map replayResponse=MultipartApi.send(UseCaseData.operatorRole(),'/parking/parking-sessions/check-in',context.request+[note:'QA DUPLICATE ATTEMPT'])
                if(context.request.spaceHoldId) {
                    Map replay=(Map)Support.expect(replayResponse,201,'Replay consumed hold')
                    Support.check((replay.parkingSessionId ?: replay.parkingSession?.parkingSessionId)==context.id,'Replay must return the original session.')
                    Map freshHold=context.request.findAll { key,value -> key!='spaceHoldId' }+[requestId:Support.nonexistent()]
                    Support.expect(Support.api(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/check-in/space-holds',freshHold),409,'Open subscription cannot acquire a new admission hold')
                } else Support.expect(replayResponse,409,'An already open plate must not create another session')
                Support.check(Support.list('customer','/parking/parking-sessions/me?keyword='+Support.encode(context.subscription.vehicle.data.licensePlate)).count { it.status=='OPEN' }==1,'Exactly one open session must exist.')
                break
            case 'checkInHoldCancel':
                Map s=activeOwnedSubscription()
                Map request=[subscriptionQrPayload:qr(s.id.toString()),laneId:UseCaseData.lane('IN').laneId,
                    vehicleTypeId:s.vehicle.data.vehicleTypeId,licensePlate:s.vehicle.data.licensePlate,requestId:Support.nonexistent()]
                Map hold=expect(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/check-in/space-holds',request,201)
                f.track('spaceHold',hold.holdId,UseCaseData.operatorRole())
                Support.check(hold.holdId && hold.status=='HELD','Admission hold must be short-lived and HELD.')
                expect(UseCaseData.operatorRole(),'DELETE','/parking/parking-sessions/check-in/space-holds/'+hold.holdId)
                f.resources.removeAll { it.type=='spaceHold' && it.id==hold.holdId }
                break
            case 'checkOutLifecycle':
                Map context=admission(f)
                Map preview=expect(UseCaseData.operatorRole(),'POST','/parking/parking-sessions/open-by-subscription-qr',[
                    subscriptionQrPayload:context.qr,parkingLotId:context.subscription.data.parkingLotId])
                Support.check(preview.parkingSessionId==context.id || preview.parkingSession?.parkingSessionId==context.id,'Checkout lookup must resolve the just-created QA session.')
                checkout(context);cleanupSession(context.id.toString())
                f.resources.removeAll { it.type=='parkingSession' && it.id==context.id }
                break
            case 'checkOutMismatch':
                Map context=admission(f)
                Map request=[laneId:UseCaseData.lane('OUT',context.subscription.data.parkingLotId.toString()).laneId,subscriptionQrPayload:context.qr,
                    licensePlate:UseCaseData.plate(),note:'QA WRONG PLATE']
                Support.expect(MultipartApi.send(UseCaseData.operatorRole(),'/parking/parking-sessions/check-out',request),409,'Mismatched plate must be rejected before closure')
                List rows=Support.list('customer','/parking/parking-sessions/me?keyword='+Support.encode(context.subscription.vehicle.data.licensePlate))
                Support.check(rows.find { it.parkingSessionId==context.id }?.status=='OPEN','Wrong-plate checkout must leave the original session open.')
                break
            case 'historyOwnScenario':
                Map context=admission(f)
                String path='/parking/parking-sessions/me?keyword='+Support.encode(context.subscription.vehicle.data.licensePlate)
                Support.check(Support.list('customer',path).any { it.parkingSessionId==context.id && it.status=='OPEN' },'Own history must show the open QA session.')
                checkout(context);cleanupSession(context.id.toString())
                f.resources.removeAll { it.type=='parkingSession' && it.id==context.id }
                Support.check(Support.list('customer',path).any { it.parkingSessionId==context.id && it.status=='CLOSED' },'Own history must show the closed QA session.')
                break
            case 'historyScope':
                Map lot=UseCaseData.publicLot()
                ['employee','parking_manager','partner_admin'].each { role ->
                    List rows=Support.list(role,'/parking/parking-sessions?parkingLotId='+lot.parkingLotId)
                    Support.check(rows.every { it.parkingLotId==lot.parkingLotId },'Session filter leaked another parking lot.')
                };break
            default: throw new IllegalArgumentException('Unknown UC11–UC20 workflow: '+spec.workflow)
        }
    }
}
