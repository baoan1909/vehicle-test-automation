package qa

import java.time.LocalDate
import java.time.Instant

/** Local fixtures only. Never changes a permission mapping on a built-in role. */
class QaPrerequisites {
    static final List<String> ROOT_ROLES=['SYSTEM_ADMIN','PARTNER_ADMIN','PARKING_MANAGER','EMPLOYEE','CUSTOMER']
    static Map pool() {
        File file=new File(Support.projectDir(),'.local/qa-fixture-pool.json')
        if(!file.isFile()) throw new PreconditionMissing('Run tools/Prepare-QaPrerequisites.ps1 to configure the local QA account pool.')
        Support.readJson(file)
    }
    static Map employee(String alias) {
        Map item=(Map)pool().accounts[alias]
        Support.check(item?.employeeId && item?.accountId,'Missing pinned QA employee '+alias)
        Map access=(Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access'),200,'Read pinned QA identity')
        Support.check(access.accountId==item.accountId && access.roleCode=='EMPLOYEE' && access.accountStatus=='ACTIVE','Pinned QA staff must remain an active EMPLOYEE account.')
        Map value=(Map)Support.expect(Support.api('partner_admin','GET','/people/employees/'+item.employeeId),200,'Read pinned QA workforce profile')
        Support.check(value.accountId==item.accountId && value.status=='ACTIVE','QA employee ID must belong to the authorized account.')
        item
    }
    static void requireIsolatedEmployee(Map profile) {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],
                'QA employee profile changes require a loopback API.')
        if (profile.employeeCode?.toString()?.toUpperCase(Locale.ROOT)?.startsWith('QA')) {
            return
        }
        Map entries = pool().accounts
        String alias = ['qa_employee_001','qa_employee_002','qa_employee_003'].find { key ->
            Map item = entries[key]
            item?.authorizedByUser == true && item.employeeId == profile.employeeId &&
                    item.accountId == profile.accountId
        }
        if (!alias) {
            throw new PreconditionMissing('The worker profile is neither a synthetic QA record nor a user-authorized fixture.')
        }
        employee(alias)
    }
    static void protectRootPermissions(String method,String path) {
        if(!(method in ['POST','PUT','PATCH','DELETE'])) return
        String relative=path.startsWith(Support.api()) ? path.substring(Support.api().length()) : path
        def match=relative =~ /^\/roles\/([^\/]+)\/permissions(?:\/[^?]+)?(?:\?.*)?$/
        if(!match.matches()) return
        String id=match.group(1)
        Map target=(Map)Support.list('system_admin','/iam/roles').find { it.roleId.toString()==id }
        if(target==null) return // Preserve negative tests for nonexistent role IDs.
        Support.check(!(target.code in ROOT_ROLES),'QA policy forbids permission mutations on built-in role '+target.code+'. Create an isolated QA role instead.')
    }
    Map prepareRoster(Fixtures fixtures,String lotId) {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],'QA setup is restricted to local APIs.')
        Map lot=(Map)Support.expect(Support.api('partner_admin','GET','/parking/parking-lots/'+lotId),200)
        Support.check(lot.name?.toString()?.startsWith('QA Automation '),'Roster setup must target an isolated QA lot.')
        List<Map> staff=(1..7).collect { int n -> employee('qa_employee_'+String.format('%03d',n)) }
        Map level=(Map)Support.expect(Support.api('partner_admin','POST','/parking-lots/'+lotId+'/levels',[
            parkingLotId:lotId,code:Support.unique(),name:'QA Roster Level',displayOrder:1,elevation:0,floorHeight:3,canvasWidth:50,canvasHeight:50]),201)
        fixtures.track('level',level.parkingLevelId)
        Map type=UseCaseData.vehicleType()
        Map zone=(Map)Support.expect(Support.api('partner_admin','POST','/parking/zones',[
            parkingLotId:lotId,parkingLevelId:level.parkingLevelId,name:'QA Roster Zone',vehicleTypeId:type.vehicleTypeId,
            vehicleTypeIds:[type.vehicleTypeId],capacity:0,trackingMode:'SPACE']),201)
        fixtures.track('zone',zone.zoneId)
        List<Map> gates=(1..2).collect { int n ->
            Map gate=(Map)Support.expect(Support.api('partner_admin','POST','/parking/gates',[zoneId:zone.zoneId,name:'QA Roster Gate '+n]),201)
            fixtures.track('gate',gate.gateId)
            String direction = n == 1 ? 'IN' : 'OUT'
            Map lane = (Map)Support.expect(Support.api('partner_admin','POST','/parking/lanes',
                    [gateId:gate.gateId,name:'QA Roster Lane '+n,direction:direction]),201,
                    'Create a QA lane for weekly staffing')
            fixtures.track('lane',lane.laneId)
            gate
        }
        List<String> days=['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY']
        List<String> types=['MORNING','AFTERNOON','NIGHT']
        String from=Support.nextMonday()
        // Bounded SCHEDULED assignments cover the complete local week without
        // transferring the supplied employees away from their existing lots.
        String assignmentFrom=LocalDate.parse(from).atStartOfDay(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).toInstant().toString()
        String assignmentTo=LocalDate.parse(from).plusDays(7).atStartOfDay(java.time.ZoneId.of('Asia/Ho_Chi_Minh')).toInstant().toString()
        staff.each { Map person ->
            Map assignment=(Map)Support.expect(Support.api('partner_admin','POST',
                '/iam/parking-lot-assignments/organizations/'+lot.organizationId+'/parking-lots/'+lotId+'/employees',
                [employeeId:person.employeeId,assignmentType:'TEMPORARY',effectiveFrom:assignmentFrom,effectiveTo:assignmentTo]),201,'Assign QA staff for the test week')
            Support.check(assignment.effectiveTo && assignment.assignmentType=='TEMPORARY','QA assignments must be bounded and temporary.')
        }
        List<Map> rules=[]
        staff.eachWithIndex { Map person,int index ->
            Map body=[parkingLotId:lotId,employeeId:person.employeeId,weeklyDayOff:days[index],assignmentMode:index<6 ? 'FIXED':'RELIEF',
                preferredShiftType:index<6 ? types[(int)(index/2)] : null,preferredGateId:index<6 ? gates[index%2].gateId : null,
                effectiveFrom:from,effectiveTo:LocalDate.parse(from).plusDays(6).toString()]
            Map rule=(Map)Support.expect(Support.api('partner_admin','POST','/operations/employee-roster-rules',body),201,'Create isolated QA roster rule')
            fixtures.track('roster',rule.rosterRuleId);rules.add(rule)
        }
        [rules:rules,gates:gates,employeeIds:staff.collect { it.employeeId }]
    }
    static String skipReason(Map spec) {
        if (spec.requiresLocalSepay == true) {
            File file = new File(Support.projectDir(),'.local/qa-sepay-fixture.json')
            if (!file.isFile() || Support.api() != 'http://127.0.0.1:8082/vehicle-management/api') {
                return 'Chọn profile local-sepay và khởi động backend thanh toán mô phỏng trên loopback.'
            }
        }
        if(Support.config().skipSepayTests!=false && spec.requiresSepay==true)
            return 'TEMP-SKIP-SEPAY: Test phụ thuộc tích hợp SePay được tạm bỏ qua theo yêu cầu; không đổi cấu hình SePay.'
        null
    }
    static String deniedPermissionRole(Fixtures fixtures) {
        Map role=(Map)Support.expect(Support.api('system_admin','POST','/iam/roles',[
            code:Support.unique(),name:'QA Permission Denial',description:'Isolated role for non-admin permission denial',isSystem:false]),201)
        fixtures.track('role',role.roleId,'system_admin')
        role.roleId.toString()
    }
}
