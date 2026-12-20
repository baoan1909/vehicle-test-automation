package qa

import java.time.Instant

class AcceptanceWorkforce {
    static Map findAssignment(Instant from, Instant to) {
        Map pool = QaPrerequisites.pool().accounts
        List lots = AcceptanceFixtures.operationalLots()
        for (Map lot : lots) {
            if (!lot.organizationId) continue
            String path = '/iam/parking-lot-assignments/organizations/' + lot.organizationId + '/employees'
            List assigned = Support.list('partner_admin',path)
            for (Map.Entry candidate : pool.entrySet()) {
                if (!candidate.key.toString().startsWith('qa_employee_') || !candidate.value.employeeId) continue
                boolean covers = assigned.any { Map value ->
                    value.employeeId == candidate.value.employeeId && value.parkingLotId == lot.parkingLotId &&
                        value.status == 'ACTIVE' && !Instant.parse(value.effectiveFrom.toString()).isAfter(from) &&
                        (!value.effectiveTo || !Instant.parse(value.effectiveTo.toString()).isBefore(to))
                }
                if (covers) return [employee:QaPrerequisites.employee(candidate.key.toString()),lot:lot,alias:candidate.key.toString()]
            }
        }
        throw new PreconditionMissing('Chưa tìm được phân công bãi QA bao phủ hai ca tại thời điểm đã chọn.')
    }

    static Map openingFixture(Fixtures fixtures, Instant to, List temporaryAssignments) {
        List audience = ['qa_employee_001','qa_employee_002','qa_employee_003'].collect { alias ->
            Map worker = QaPrerequisites.employee(alias)
            Support.check(worker.authorizedByUser == true, 'QA employee must be explicitly authorized.')
            return [alias:alias,accountId:worker.accountId,employeeId:worker.employeeId]
        }
        Map data = AcceptanceLot.prepareWithoutPricing(fixtures)
        AcceptanceLot.publishPrice(fixtures,data)
        Map lot = UseCaseScenarios.expect('partner_admin','PATCH',data.lotPath+'/activate')
        String path = '/iam/parking-lot-assignments/organizations/'+lot.organizationId+
            '/parking-lots/'+lot.parkingLotId+'/employees'
        for (Map worker : audience.take(2)) {
            Map assigned = UseCaseScenarios.expect('partner_admin','POST',path,
                [employeeId:worker.employeeId,assignmentType:'TEMPORARY',
                 effectiveFrom:Instant.now().toString(),effectiveTo:to.plusSeconds(600).toString()],201)
            temporaryAssignments.add([id:assigned.assignmentId,employee:worker.employeeId,lot:lot.parkingLotId])
        }
        return [lot:lot,gate:data.gate.gateId,staff:audience.take(2),outside:audience[2],setup:data]
    }

    static Map createScheduledShift(Fixtures fixtures, Map lot, String gateId, Map worker, Instant from, Map second=null, int durationSeconds=600) {
        String root = '/operations/shifts'
        Map shift = UseCaseScenarios.expect('partner_admin','POST',root,
            [parkingLotId:lot.parkingLotId,name:'Ca QA ' + Support.unique(),
             startTime:from.toString(),endTime:from.plusSeconds(durationSeconds).toString(),note:'QA open shift acceptance'],201)
        fixtures.track('shift',shift.shiftId)
        String path = root + '/' + shift.shiftId
        UseCaseScenarios.expect('partner_admin','POST',path + '/assignments',
            [employeeId:worker.employeeId,gateId:gateId],201)
        if (second) UseCaseScenarios.expect('partner_admin','POST',path + '/assignments',
            [employeeId:second.employeeId,gateId:gateId],201)
        return UseCaseScenarios.expect('partner_admin','PATCH',path + '/approve',[acknowledgeStaffShortage:true])
    }

    static void closeQaShift(Fixtures fixtures, String id) {
        String path = '/operations/shifts/' + id
        Map shift = UseCaseScenarios.expect('partner_admin','GET',path)
        if (shift.status == 'OPEN') {
            shift = UseCaseScenarios.expect('partner_admin','PATCH',path + '/close',
                [closingCash:0,note:'QA cleanup'])
        }
        if (shift.status == 'CLOSED') {
            LocalAcceptanceDb.releaseClosedQaShiftWindow(id,shift.parkingLotId)
            fixtures.resources.removeAll { it.type == 'shift' && it.id == id }
        }
    }

    static String employeeName(Map employee) {
        return employee.userProfile?.fullName ?: employee.employeeCode
    }

    static void applyCheckInRole(Fixtures fixtures, Map worker, boolean reviewAllowed, List bindings, Collection<String> shared=[], boolean includeIdentityOverride=true) {
        Map access = UseCaseScenarios.expect(worker.alias,'GET','/iam/accounts/current-access')
        String overridePermission = 'PARKING_SESSION_PLATE_OVERRIDE_ALL'
        Set codes = ['PARKING_SCOPE_SHIFT','PARKING_SESSION_CHECK_IN_ALL'] as Set
        String reviewPermission = 'PARKING_SESSION_PLATE_REVIEW_ALL'
        codes.addAll(shared)
        if (reviewAllowed) codes.add(reviewPermission)
        if (reviewAllowed && includeIdentityOverride) codes.add(overridePermission)
        List permissionIds = Support.list('system_admin','/permissions')
            .findAll { codes.contains(it.permissionCode) }.collect { it.permissionId }
        Support.check(permissionIds.size() == codes.size(), 'Thiếu mã quyền cấu hình ca QA.')
        Map role = UseCaseScenarios.expect('system_admin','POST','/iam/roles',
            [code:Support.unique(),name:'QA check-in role',description:'Isolated QA role',isSystem:false],201)
        fixtures.track('role',role.roleId,'system_admin')
        UseCaseScenarios.expect('system_admin','PUT','/roles/' + role.roleId + '/permissions',[permissionIds:permissionIds])
        Map binding = [account:worker.accountId,original:access.roleId,qaRole:role.roleId]
        bindings.add(binding)
        LocalAcceptanceDb.bindDisposableRole(binding)
        Map effective = UseCaseScenarios.expect(worker.alias,'GET','/iam/accounts/current-access')
        Support.check(effective.permissionCodes.containsAll(codes) &&
            effective.permissionCodes.contains(overridePermission) == (reviewAllowed && includeIdentityOverride) &&
            effective.permissionCodes.contains(reviewPermission) == reviewAllowed,
            'Vai trò QA không có cấu hình quyền đã dự kiến.')
    }

}
