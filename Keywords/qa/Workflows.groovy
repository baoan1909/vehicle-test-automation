package qa

class Workflows {
    static void run(String name, Fixtures fixtures) {
        switch(name) {
            case 'customerRegistration': customerRegistration(fixtures); break
            case 'provisionedAccountLifecycle': provisionedAccountLifecycle(fixtures); break
            case 'accountScope': accountScope(); break
            case 'roleLifecycle': roleLifecycle(fixtures); break
            case 'protectedSystemRole': protectedSystemRole(); break
            case 'partnerRegistration': partnerRegistration(fixtures); break
            case 'partnerReview': partnerReview(fixtures); break
            case 'parkingStructure': parkingStructure(fixtures); break
            case 'parkingLayout': parkingLayout(fixtures); break
            case 'pricingLifecycle': pricingLifecycle(fixtures); break
            case 'pricePlanLifecycle': pricePlanLifecycle(fixtures); break
            case 'invalidPriceRule': invalidPriceRule(fixtures); break
            case 'employeeLifecycle': employeeLifecycle(fixtures); break
            case 'employeeScope': employeeScope(); break
            case 'shiftGeneration': shiftGeneration(fixtures); break
            default: throw new IllegalArgumentException('Unknown workflow '+name)
        }
    }
    static void customerRegistration(Fixtures f) {
        Map created = f.registerCustomer([roleCode:'SYSTEM_ADMIN',status:'ACTIVE',emailVerified:true])
        Support.check(created.data.nextAction == 'VERIFY_EMAIL','New customer must require email verification.')
        Support.check(created.data.accountStatus == 'PENDING','New customer must remain PENDING.')
        Support.check(created.data.onboardingRequired == true,'New customer must require onboarding.')
        Map stored = (Map)Support.expect(Support.api('system_admin','GET','/iam/accounts/provisioned/'+created.data.accountId),200)
        Support.check(stored.role.roleCode == 'CUSTOMER','Registration must ignore role mass assignment.')
        Support.check(stored.account.accountStatus == 'PENDING','Registration must ignore status mass assignment.')
        Map duplicate = new LinkedHashMap(created.payload)
        duplicate.email = Support.unique().toLowerCase(Locale.ROOT)+'@example.invalid'
        Support.expect(Support.api('anonymous','POST','/public/auth/register',duplicate),409,'Duplicate username')
    }
    static void provisionedAccountLifecycle(Fixtures f) {
        Map created = f.provisionEmployee()
        String path = '/iam/accounts/provisioned/'+created.id
        Map read = (Map)Support.expect(Support.api('partner_admin','GET',path),200)
        Support.check(read.account.username == created.payload.username,'Created account must be readable in its organization.')
        Support.check(read.role.roleCode == 'EMPLOYEE','Provisioning must persist the requested role.')
        Map duplicate = new LinkedHashMap(created.payload)
        duplicate.email = Support.unique().toLowerCase(Locale.ROOT)+'@example.invalid'
        Support.expect(Support.api('partner_admin','POST','/iam/accounts/provisioned',duplicate),409,'Duplicate provisioned username')
        Support.expect(Support.api('partner_admin','PATCH',path+'/role',[roleCode:'CUSTOMER']),403,'Partner cannot assign customer roles')
        Support.expect(Support.api('system_admin','PATCH',path+'/role',[roleCode:'CUSTOMER']),403,'Platform scope must not manage a partner employee account')
        Map locked = (Map)Support.expect(Support.api('partner_admin','PATCH',path+'/status',[status:'LOCKED',reason:'QA lifecycle check']),200)
        Support.check(locked.account.accountStatus == 'LOCKED','Account must become LOCKED.')
        Map disabled = (Map)Support.expect(Support.api('partner_admin','PATCH',path+'/status',[status:'DISABLED',reason:'QA lifecycle check']),200)
        Support.check(disabled.account.accountStatus == 'DISABLED','Account must become DISABLED.')
        Support.expect(Support.api('partner_admin','PATCH',path+'/status',[status:'LOCKED',reason:'QA invalid transition']),400)
        Map after = (Map)Support.expect(Support.api('partner_admin','GET',path),200)
        Support.check(after.account.accountStatus == 'DISABLED','Rejected status change must preserve persisted state.')
    }
    static void accountScope() {
        Set visible = Support.list('partner_admin','/iam/accounts/provisioned').collect { it.account.accountId } as Set
        def foreign = Support.list('system_admin','/iam/accounts/provisioned').find { !visible.contains(it.account.accountId) }
        if (!foreign) throw new PreconditionMissing('No account outside the partner organization.')
        Support.expect(Support.api('partner_admin','GET','/iam/accounts/provisioned/'+foreign.account.accountId),403,'Cross-organization account access')
    }
    static void roleLifecycle(Fixtures f) {
        Map body = [code:Support.unique(),name:'QA Automation Role',description:'No real accounts use this role']
        Map role = (Map)Support.expect(Support.api('system_admin','POST','/iam/roles',body),201)
        f.track('role',role.roleId,'system_admin')
        String path = '/iam/roles/'+role.roleId
        Map read = (Map)Support.expect(Support.api('system_admin','GET',path),200)
        Support.check(read.code == body.code && read.isSystem == false,'New role must persist and must not become a system role.')
        Support.expect(Support.api('system_admin','POST','/iam/roles',body),409,'Duplicate role code')
        Map update = body+[name:'QA Automation Role Updated',isActive:true]
        Map updated = (Map)Support.expect(Support.api('system_admin','PUT',path,update),200)
        Support.check(updated.name == update.name,'Role update must persist.')
        List permissions = Support.list('system_admin','/permissions')
        def permission = permissions.find { it.permissionCode?.toString()?.endsWith('_READ_ALL') } ?: permissions.find()
        if (!permission) throw new PreconditionMissing('No permission available for the isolated role.')
        String grants = '/roles/'+role.roleId+'/permissions'
        Support.expect(Support.api('system_admin','PUT',grants,[permissionIds:[permission.permissionId]]),200)
        Map assigned = (Map)Support.expect(Support.api('system_admin','GET',grants),200)
        Support.check(assigned.permissions.collect { it.permissionId } == [permission.permissionId],'Role permission synchronization must persist exactly the selected permission.')
        Map revoked = (Map)Support.expect(Support.api('system_admin','DELETE',grants+'/'+permission.permissionId),200)
        Support.check(revoked.permissions.isEmpty(),'Revoked role permission must disappear.')
        Support.expect(Support.api('system_admin','DELETE',path),200)
        Map inactive = (Map)Support.expect(Support.api('system_admin','GET',path),200)
        Support.check(inactive.isActive == false,'Role deletion must deactivate the isolated role.')
    }
    static void protectedSystemRole() {
        Map role = Support.role('SYSTEM_ADMIN')
        Map unchanged = [code:role.code,name:role.name,description:role.description,isActive:role.isActive]
        Support.expect(Support.api('system_admin','PUT','/iam/roles/'+role.roleId,unchanged),400,'System role update protection')
        Support.expect(Support.api('system_admin','DELETE','/iam/roles/'+role.roleId),400,'System role deactivation protection')
        Map after = (Map)Support.expect(Support.api('system_admin','GET','/iam/roles/'+role.roleId),200)
        Support.check(after.isSystem == true && after.isActive == true && after.code == 'SYSTEM_ADMIN','System role must remain unchanged.')
    }
    static void partnerRegistration(Fixtures f) {
        Map created = f.registerPartner()
        Support.check(created.data.accountStatus == 'PENDING','Partner account must remain PENDING.')
        Support.check(created.data.approvalStatus == 'PENDING','Partner registration must await review.')
        Support.check(created.data.nextAction == 'VERIFY_EMAIL','Partner registration must require verification.')
        Map request = (Map)Support.expect(Support.api('system_admin','GET','/iam/partner-registrations/'+created.data.approvalRequestId),200)
        Support.check(request.status == 'PENDING' && request.organizationCode == created.payload.organizationCode,'Partner request must be persisted with the submitted organization.')
        Support.expect(Support.api('anonymous','POST','/public/partner-registrations',created.payload),409,'Duplicate partner registration')
    }
    static void partnerReview(Fixtures f) {
        Map created = f.registerPartner()
        String path = '/iam/partner-registrations/'+created.data.approvalRequestId
        Support.expect(Support.api('system_admin','POST',path+'/approve',[note:'QA unverified partner']),409,'Unverified partner must not be approved')
        Support.expect(Support.api('system_admin','POST',path+'/reject',[note:'   ']),400,'Rejection requires a reason')
        Map pending = (Map)Support.expect(Support.api('system_admin','GET',path),200)
        Support.check(pending.status == 'PENDING','Invalid review must not change the pending request.')
        Map rejected = (Map)Support.expect(Support.api('system_admin','POST',path+'/reject',[note:'QA fixture rejected after validation']),200)
        Support.check(rejected.status == 'REJECTED','Valid rejection must persist REJECTED state.')
        Support.expect(Support.api('system_admin','POST',path+'/reject',[note:'QA repeat rejection']),409,'Reviewed request cannot be reviewed twice')
        Support.expect(Support.api('system_admin','POST',path+'/approve',[note:'QA repeat approval']),409,'Rejected request cannot be approved directly')
    }
    static Map structure(Fixtures f, boolean withGate = false) {
        Map lot = f.newLot(withGate)
        Map level = (Map)Support.expect(Support.api('partner_admin','POST','/parking-lots/'+lot.id+'/levels',[
            parkingLotId:lot.id,code:Support.unique(),name:'QA Level',displayOrder:1,elevation:0,floorHeight:3,canvasWidth:50,canvasHeight:50]),201)
        f.track('level',level.parkingLevelId)
        List vehicles = Support.list('partner_admin','/catalog/vehicle-types')
        def vehicle = vehicles.find { it.status == 'ACTIVE' } ?: vehicles.find()
        if (!vehicle) throw new PreconditionMissing('No active vehicle type.')
        Map zone = (Map)Support.expect(Support.api('partner_admin','POST','/parking/zones',[
            parkingLotId:lot.id,parkingLevelId:level.parkingLevelId,name:'QA Zone',vehicleTypeId:vehicle.vehicleTypeId,
            vehicleTypeIds:[vehicle.vehicleTypeId],capacity:0,trackingMode:'SPACE']),201)
        f.track('zone',zone.zoneId)
        Map result = [lot:lot,level:level,zone:zone,vehicle:vehicle]
        if (withGate) {
            Map gate = (Map)Support.expect(Support.api('partner_admin','POST','/parking/gates',[zoneId:zone.zoneId,name:'QA Gate']),201)
            f.track('gate',gate.gateId)
            Map lane = (Map)Support.expect(Support.api('partner_admin','POST','/parking/lanes',[gateId:gate.gateId,name:'QA Lane',direction:'IN']),201)
            f.track('lane',lane.laneId)
            result.gate=gate; result.lane=lane
        }
        result
    }
    static void parkingStructure(Fixtures f) {
        Map s = structure(f,true)
        List levels = Support.list('partner_admin','/parking-lots/'+s.lot.id+'/levels')
        Support.check(levels.any { it.parkingLevelId == s.level.parkingLevelId },'New level must belong to the isolated lot.')
        Map zone = (Map)Support.expect(Support.api('partner_admin','GET','/parking/zones/'+s.zone.zoneId),200)
        Support.check(zone.parkingLotId == s.lot.id && zone.parkingLevelId == s.level.parkingLevelId && zone.capacity == 0,'Zone structure and capacity must persist.')
        Map lane = (Map)Support.expect(Support.api('partner_admin','GET','/parking/lanes/'+s.lane.laneId),200)
        Support.check(lane.gateId == s.gate.gateId && lane.direction == 'IN','Lane must retain its gate and direction.')
        Support.expect(Support.api('parking_manager','GET','/parking/parking-lots/'+s.lot.id),403,'Manager cannot access an unassigned QA lot')
    }
    static void parkingLayout(Fixtures f) {
        Map s=structure(f)
        String path='/parking/zones/'+s.zone.zoneId+'/layout/draft'
        Map draft=(Map)Support.expect(Support.api('partner_admin','POST',path),201)
        Support.check(draft.draftRevision != null,'Draft must expose its optimistic-lock revision.')
        Map payload=[expectedDraftRevision:draft.draftRevision,items:[],elements:[]]
        Map saved=(Map)Support.expect(Support.api('partner_admin','PUT',path,payload),200)
        Support.check(saved.draftRevision > draft.draftRevision,'Saving a layout must advance its revision.')
        Support.expect(Support.api('partner_admin','PUT',path,payload),409,'Stale draft revision must be rejected')
        Map current=(Map)Support.expect(Support.api('partner_admin','GET',path),200)
        Support.check(current.draftRevision == saved.draftRevision,'Rejected stale write must preserve the latest draft.')
        Support.expect(Support.api('partner_admin','DELETE',path+'?expectedDraftRevision='+current.draftRevision.longValue()),200)
        Support.expect(Support.api('partner_admin','GET',path),404,'Discarded draft must no longer be returned')
    }
    static void pricePlanLifecycle(Fixtures f) {
        Map seed = Support.list('partner_admin','/catalog/price-rules').find { it.lifecycleStatus == 'ACTIVE' }
        if (!seed) throw new PreconditionMissing('No active price rule available as an input template.')
        Map oldPlan=(Map)Support.expect(Support.api('partner_admin','GET','/catalog/price-plans/'+seed.pricePlanId),200)
        Map plan=f.newPlan(oldPlan)
        Support.check(plan.data.lifecycleStatus == 'DRAFT','New price plan must begin in DRAFT.')
        Map planBody=plan.payload+[name:'QA Updated Price Plan']
        planBody.remove('appliesTo')
        Map updated=(Map)Support.expect(Support.api('partner_admin','PUT','/catalog/price-plans/'+plan.id,planBody),200)
        Support.check(updated.name == planBody.name,'Price plan update must persist.')
        Support.expect(Support.api('partner_admin','POST','/catalog/price-plans',plan.payload),409,'Duplicate price plan code')
        // The supplied tenant already has an active open-ended plan of this same type.
        // Assert the overlap guard instead of disabling its real operational plan.
        def today=java.time.LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh'))
        if (!(oldPlan.lifecycleStatus == 'ACTIVE' && java.time.LocalDate.parse(oldPlan.effectiveFrom.toString()) <= today &&
            (!oldPlan.effectiveTo || java.time.LocalDate.parse(oldPlan.effectiveTo.toString()) >= today)))
            throw new PreconditionMissing('The plan-overlap scenario requires an active plan whose effective period includes today.')
        Support.expect(Support.api('partner_admin','PATCH','/catalog/price-plans/'+plan.id+'/activate'),409,'Overlapping effective period must not activate')
        Map preserved=(Map)Support.expect(Support.api('partner_admin','GET','/catalog/price-plans/'+plan.id),200)
        Support.check(preserved.lifecycleStatus == 'DRAFT','Rejected activation must preserve DRAFT state.')
        Support.expect(Support.api('partner_admin','DELETE','/catalog/price-plans/'+plan.id),200)
        Map inactive=(Map)Support.expect(Support.api('partner_admin','GET','/catalog/price-plans/'+plan.id),200)
        Support.check(inactive.lifecycleStatus == 'INACTIVE','Price plan deactivation must persist.')
    }
    static void pricingLifecycle(Fixtures f) {
        Map lot=f.newLot()
        Map seed = Support.list('partner_admin','/catalog/price-rules').find { it.lifecycleStatus == 'ACTIVE' }
        if (!seed) throw new PreconditionMissing('No active price rule available as an input template.')
        Map ruleBody=[parkingLotId:lot.id,pricePlanId:seed.pricePlanId,vehicleTypeId:seed.vehicleTypeId,ticketTypeId:seed.ticketTypeId,
            ruleName:'QA Isolated Rule',timeFrom:seed.timeFrom,timeTo:seed.timeTo,basePrice:12345,unit:seed.unit,lostCardFee:0,priority:0]
        Map rule=(Map)Support.expect(Support.api('partner_admin','POST','/catalog/price-rules',ruleBody),201)
        f.track('rule',rule.priceRuleId)
        Support.check(rule.lifecycleStatus == 'DRAFT' && rule.basePrice == 12345,'New price rule must persist its price in DRAFT.')
        Map activated=(Map)Support.expect(Support.api('partner_admin','PATCH','/catalog/price-rules/'+rule.priceRuleId+'/activate'),200)
        Support.check(activated.lifecycleStatus == 'ACTIVE','Price rule activation must persist.')
        Support.expect(Support.api('partner_admin','DELETE','/catalog/price-rules/'+rule.priceRuleId),200)
        Map read=(Map)Support.expect(Support.api('partner_admin','GET','/catalog/price-rules/'+rule.priceRuleId),200)
        Support.check(read.lifecycleStatus == 'INACTIVE','Price rule deactivation must persist.')
    }
    static void invalidPriceRule(Fixtures f) {
        Map seed=Support.list('partner_admin','/catalog/price-rules').find()
        if (!seed) throw new PreconditionMissing('No accessible rule to derive valid references.')
        Map plan=(Map)Support.expect(Support.api('partner_admin','GET','/catalog/price-plans/'+seed.pricePlanId),200)
        Map isolated=f.newPlan(plan)
        Map body=[parkingLotId:seed.parkingLotId,pricePlanId:isolated.id,vehicleTypeId:seed.vehicleTypeId,ticketTypeId:seed.ticketTypeId,
            ruleName:'QA Invalid Price Rule',unit:seed.unit,basePrice:1000,lostCardFee:0,priority:0]
        [[basePrice:-1],[lostCardFee:-1],[priority:-1],[timeFrom:'08:00:00',timeTo:null],
            [timeFrom:'08:00:00',timeTo:'08:00:00']].each { invalid ->
            Map response=Support.api('partner_admin','POST','/catalog/price-rules',body+invalid)
            if (response.status == 201) f.track('rule',response.body?.data?.priceRuleId)
            Support.expect(response,400,'Invalid price-rule values '+invalid.keySet().join(','))
        }
    }
    static void employeeLifecycle(Fixtures f) {
        String id=Support.config().readyEmployeeId
        if (!id) throw new PreconditionMissing('Configure readyEmployeeId for a QA employee with completed onboarding; a newly provisioned account has no employee record yet.')
        Map employee=(Map)Support.expect(Support.api('partner_admin','GET','/people/employees/'+id),200)
        QaPrerequisites.requireIsolatedEmployee(employee)
        String path='/people/employees/'+employee.employeeId
        Map original=[employeeCode:employee.employeeCode,jobTitle:employee.jobTitle,hiredAt:employee.hiredAt,status:employee.status]
        try {
            Map body=original+[jobTitle:'QA Isolated Employee']
            Map updated=(Map)Support.expect(Support.api('partner_admin','PUT',path,body),200)
            Support.check(updated.employeeCode == body.employeeCode && updated.jobTitle == body.jobTitle,'Employee update must persist its business fields.')
            Map invalid=new LinkedHashMap(body)
            invalid.employeeCode='INVALID<CODE>'
            Support.expect(Support.api('partner_admin','PUT',path,invalid),400,'Invalid employee code')
            Map unchanged=(Map)Support.expect(Support.api('partner_admin','GET',path),200)
            Support.check(unchanged.employeeCode == body.employeeCode,'Rejected employee update must preserve prior data.')
        } finally {
            Support.expect(Support.api('partner_admin','PUT',path,original),200,'Restore QA employee fixture')
        }
    }
    static void employeeScope() {
        Set visible=Support.list('parking_manager','/people/employees').collect { it.employeeId } as Set
        Map other=Support.list('partner_admin','/people/employees').find { !visible.contains(it.employeeId) }
        if (!other) throw new PreconditionMissing('No employee outside manager scope.')
        Support.expect(Support.api('parking_manager','GET','/people/employees/'+other.employeeId),403,'Out-of-scope employee read')
    }
    static void shiftGeneration(Fixtures f) {
        Map lot=f.newLot()
        String monday=Support.nextMonday()
        Map schedule=[parkingLotId:lot.id,weekStartDate:monday]
        Support.expect(Support.api('partner_admin','POST','/operations/work-schedules/generate-week',schedule),409,'Generation requires exactly three shift templates')
        [['MORNING','00:00:00','08:00:00'],['AFTERNOON','08:00:00','16:00:00'],['NIGHT','16:00:00','00:00:00']].each { def values ->
            Map template=(Map)Support.expect(Support.api('partner_admin','POST','/operations/shift-templates',[
                parkingLotId:lot.id,shiftType:values[0],name:'QA '+values[0],startLocalTime:values[1],endLocalTime:values[2]]),201)
            f.track('template',template.shiftTemplateId)
        }
        Map generation=Support.api('partner_admin','POST','/operations/work-schedules/generate-week',schedule)
        if(generation.status==409 && generation.body?.message?.toString()?.contains('exactly two fixed roster rules'))
            throw new PreconditionMissing('ENV-UC10-ROSTER: dedicated QA lot has no complete fixed/flexible employee roster. Generation and later state checks were not executed.')
        List shifts=(List)Support.expect(generation,201)
        shifts.each { f.track('shift',it.shiftId) }
        Support.check(shifts.size() == 21,'Generation must produce 21 shifts across seven days.')
        Support.check(shifts.every { it.status == 'DRAFT' && it.parkingLotId == lot.id },'Generated shifts must remain DRAFT in the selected lot.')
        Support.check(shifts.collect { it.shiftDate }.toSet().size() == 7,'Generated shifts must cover exactly seven days.')
        Support.expect(Support.api('partner_admin','POST','/operations/work-schedules/generate-week',schedule),409,'Duplicate week cannot be generated')
        Support.expect(Support.api('partner_admin','PATCH','/operations/work-schedules/approve-week',schedule),409,'Unstaffed shifts must not be approved')
        Support.expect(Support.api('partner_admin','PATCH','/operations/shifts/'+shifts[0].shiftId+'/open',[openingCash:0,note:'QA invalid draft opening']),409,'DRAFT shift cannot be opened')
        Map persisted=(Map)Support.expect(Support.api('partner_admin','GET','/operations/shifts/'+shifts[0].shiftId),200)
        Support.check(persisted.status == 'DRAFT','Rejected operation must preserve shift state.')
    }
}
