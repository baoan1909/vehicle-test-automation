package qa

class Fixtures implements Closeable {
    final List<Map> resources = []
    final List<String> cleanupFailures = []
    final String runId = Support.unique()

    Map registrationPayload() {
        String name = Support.unique().toLowerCase(Locale.ROOT)
        [username:name, email:name+'@example.invalid',password:'Qa!7'+UUID.randomUUID().toString(),fullName:'Automation Tester']
    }
    Map partnerPayload() {
        Map payload = registrationPayload()
        payload.organizationCode = Support.unique()
        payload.organizationName = 'QA Automation Organization'
        payload.phoneNumber = '09'+System.nanoTime().toString().takeRight(8)
        payload
    }
    Map registerCustomer(Map additions = [:]) {
        Map body = registrationPayload()+additions
        Map response = Support.api('anonymous','POST','/public/auth/register',body)
        Map data = (Map)Support.expect(response,201,'Register isolated customer')
        resources << [type:'account', id:data.accountId, role:'system_admin']
        [payload:body,data:data]
    }
    Map registerPartner() {
        Map body = partnerPayload()
        Map data = (Map)Support.expect(Support.api('anonymous','POST','/public/partner-registrations',body),201,'Register isolated partner')
        resources << [type:'account',id:data.accountId,role:'system_admin']
        resources << [type:'partner',id:data.approvalRequestId,role:'system_admin']
        [payload:body,data:data]
    }
    Map provisionEmployee() {
        String name = Support.unique().toLowerCase(Locale.ROOT)
        Map body = [username:name,email:name+'@example.invalid',fullName:'Automation Employee',roleCode:'EMPLOYEE']
        Map data = (Map)Support.expect(Support.api('partner_admin','POST','/iam/accounts/provisioned',body),201,'Provision isolated employee')
        String id = data.account?.accountId
        Support.check(id,'Provision response must include account.accountId.')
        resources << [type:'account',id:id,role:'partner_admin']
        [payload:body,data:data,id:id]
    }
    Map newLot(boolean creationUnderTest = false) {
        Map seed = Support.lot()
        Map body = [organizationId:seed.organizationId,name:'QA Automation '+runId,
            addressInputScheme:seed.addressInputScheme ?: 'CURRENT',addressDisplay:seed.addressDisplay,
            currentWardCode:seed.currentWardCode,legacyWardCode:seed.legacyWardCode,
            latitude:seed.latitude,longitude:seed.longitude,totalCapacity:0]
        Map response=Support.api('partner_admin','POST','/parking/parking-lots',body)
        if (!creationUnderTest && response.status != 201)
            throw new PreconditionMissing('Cannot prepare a QA lot: POST /parking/parking-lots returned HTTP '+response.status+'. See BUG-001 in docs/FINDINGS.md.')
        Map data = (Map)Support.expect(response,201,'Create isolated parking lot')
        resources << [type:'lot',id:data.parkingLotId,role:'partner_admin']
        Support.check(data.status == 'SETUP','New parking lot must begin in SETUP state.')
        [payload:body,data:data,id:data.parkingLotId]
    }
    Map newPlan(Map seed = [:]) {
        Map body = [code:Support.unique(),name:'QA Automation Price Plan',description:'Isolated automation fixture',
            appliesTo:seed.appliesTo ?: 'VISITOR',effectiveFrom:java.time.LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).toString(),effectiveTo:null]
        Map data = (Map)Support.expect(Support.api('partner_admin','POST','/catalog/price-plans',body),201,'Create isolated price plan')
        resources << [type:'plan',id:data.pricePlanId,role:'partner_admin']
        [payload:body,data:data,id:data.pricePlanId]
    }
    void track(String type, Object id, String role = 'partner_admin') {
        if (id) resources << [type:type,id:id.toString(),role:role]
    }
    void close() {
        resources.reverseEach { resource ->
            try {
                Map response
                String path
                switch (resource.type) {
                    case 'reservation':
                        UseCaseScenarios.cleanupReservation(resource.id.toString())
                        return
                    case 'vehicle':
                        response=Support.api(resource.role,'DELETE','/people/customer-vehicles/'+resource.id)
                        if(response.status==200) {
                            Map verified=Support.api(resource.role,'GET','/people/customer-vehicles/'+resource.id)
                            if(verified.status!=200 || verified.body?.data?.status!='INACTIVE')
                                cleanupFailures << 'vehicle: cleanup did not persist INACTIVE status'
                        }
                        break
                    case 'subscription':
                        Map subscriptionRead=Support.api(resource.role,'GET','/access-control/subscriptions/'+resource.id)
                        String state=subscriptionRead.body?.data?.status
                        if(subscriptionRead.status==404 || state in ['CANCELLED','REJECTED','EXPIRED']) return
                        if(state in ['PENDING','PENDING_PAYMENT'])
                            response=Support.api(resource.role,'PATCH','/access-control/subscriptions/'+resource.id+'/cancel')
                        else if(state=='ACTIVE')
                            response=Support.api('partner_admin','PATCH','/access-control/subscriptions/'+resource.id+'/expire')
                        else { cleanupFailures << 'subscription: unexpected cleanup state '+state;return }
                        break
                    case 'renewalInvoice':
                        response=Support.api(resource.role,'PATCH','/billing/invoices/'+resource.id+'/cancel')
                        if(response.status!=200) {
                            cleanupFailures << 'renewalInvoice: expected cancellation of the QA invoice, HTTP '+response.status
                        }
                        break
                    case 'spaceHold':
                        response=Support.api(resource.role,'DELETE','/parking/parking-sessions/check-in/space-holds/'+resource.id)
                        break
                    case 'parkingSession':
                        UseCaseScenarios.cleanupSession(resource.id.toString())
                        return
                    case 'account':
                        response = Support.api(resource.role,'PATCH','/iam/accounts/provisioned/'+resource.id+'/status',
                            [status:'DISABLED',reason:'QA automation cleanup'])
                        break
                    case 'qaVisitorCard':
                        response = Support.api(resource.role,'DELETE','/access-control/cards/'+resource.id)
                        break
                    case 'restoreTicketAvailability':
                        String availability = '/catalog/parking-lots/'+resource.lotId+'/availability'
                        response = Support.api(resource.role,'PUT',availability+'/ticket-types/'+resource.id,[enabled:true])
                        Map restored = (Map)Support.expect(response,200,'Restore original QA ticket availability')
                        Support.check(!restored.excludedTicketTypeIds.contains(resource.id),'QA ticket availability was not restored.')
                        break
                    case 'partner':
                        Map read = Support.api(resource.role,'GET','/iam/partner-registrations/'+resource.id)
                        if (read.status == 200 && read.body?.data?.status == 'PENDING')
                            response = Support.api(resource.role,'POST','/iam/partner-registrations/'+resource.id+'/reject',[note:'QA automation fixture cleanup', expectedReviewRevision:read.body.data.reviewRevision])
                        else return
                        break
                    case 'level':
                        response=Support.api(resource.role,'DELETE','/parking-levels/'+resource.id)
                        if(response.status==409 && response.body?.message=='Parking level still has zones') {
                            List children=resources.findAll { it.type=='zone' }.collect {
                                (Map)Support.expect(Support.api(resource.role,'GET','/parking/zones/'+it.id),200,'Verify retired QA zone')
                            }.findAll { it.parkingLevelId==resource.id }
                            Support.check(children && children.every { it.status=='CLOSED' },'QA level may be closed only after all its tracked zones are CLOSED.')
                            response=Support.api(resource.role,'PATCH','/parking-levels/'+resource.id+'/close')
                            Support.expect(response,200,'Close QA level retained for archived zones')
                            Map level=(Map)Support.expect(Support.api(resource.role,'GET','/parking-levels/'+resource.id),200,'Verify QA level cleanup')
                            Support.check(level.status=='CLOSED','QA level cleanup must persist CLOSED.')
                        }
                        break
                    case 'shift':
                        response = Support.api(resource.role,'PATCH','/operations/shifts/'+resource.id+'/cancel',[reason:'QA automation cleanup'])
                        break
                    default:
                        Map routes = [role:'/iam/roles/',lot:'/parking/parking-lots/',level:'/parking-levels/',zone:'/parking/zones/',
                            gate:'/parking/gates/',lane:'/parking/lanes/',plan:'/catalog/price-plans/',rule:'/catalog/price-rules/',
                            template:'/operations/shift-templates/',roster:'/operations/employee-roster-rules/',
                            supportCategory:'/operations/support-ticket-categories/',
                            registrationSpaceHold:'/access-control/subscriptions/me/space-selection/holds/']
                        path = routes[resource.type]+resource.id
                        response = Support.api(resource.role,'DELETE',path)
                }
                if (response.status == 404 && resource.type == 'account') {
                    Map check=Support.api(resource.role,'GET','/iam/accounts/provisioned/'+resource.id)
                    if (check.status == 200 && check.body?.data?.account?.accountStatus != 'DISABLED')
                        cleanupFailures << 'account: cleanup returned 404 but account still exists and is not DISABLED (BUG-002)'
                } else if (!(response.status in [200,204,404])) cleanupFailures << resource.type+': HTTP '+response.status
            } catch (Throwable ignored) { cleanupFailures << resource.type+': cleanup request failed' }
        }
    }
}
