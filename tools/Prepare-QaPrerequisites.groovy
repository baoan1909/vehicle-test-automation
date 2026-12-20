import qa.*
import java.time.Instant
Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],'Local QA bootstrap only.')
if (System.getProperty('qa.fixture') == 'AcceptanceCustomers') {
    new GroovyShell(this.class.classLoader).evaluate(new File(Support.projectDir(),'tools/qa-setup/AcceptanceCustomers.groovy'))
    return
}
if (System.getProperty('qa.fixture') == 'Inventory') {
    new GroovyShell(this.class.classLoader).evaluate(new File(Support.projectDir(),'tools/qa-setup/Inventory.groovy'))
    return
}
if (System.getProperty('qa.fixture') == 'DisposableCustomer') {
    new GroovyShell(this.class.classLoader).evaluate(new File(Support.projectDir(),'tools/qa-setup/DisposableCustomer.groovy'))
    return
}
if (System.getProperty('qa.fixture') == 'PhysicalCard') {
    new GroovyShell(this.class.classLoader).evaluate(new File(Support.projectDir(),'tools/qa-setup/PhysicalCard.groovy'))
    println('Physical-card QA fixture preparation completed.')
    return
}
File poolFile=new File(Support.projectDir(),'.local/qa-fixture-pool.json')
Map pool=poolFile.isFile() ? Support.readJson(poolFile) : [ownership:'QA_ONLY',accounts:[:],createdAt:Instant.now().toString()]
Support.check(pool.ownership=='QA_ONLY','Only the QA-owned pool may be updated.')
Map roles=[:]
QaPrerequisites.ROOT_ROLES.each { String code ->
 Map role=(Map)Support.list('system_admin','/iam/roles').find { it.code==code }
 Support.check(role!=null,'Built-in role missing: '+code)
 Map data=(Map)Support.expect(Support.api('system_admin','GET','/roles/'+role.roleId+'/permissions'),200)
 roles[code]=[roleId:role.roleId,data:data]
}
if(!pool.builtInRoleBaseline) pool.builtInRoleBaseline=roles
poolFile.parentFile.mkdirs();poolFile.setText(Support.JSON.toJson(pool),'UTF-8')
for(int n=1;n<=3;n++) {
 String alias='qa_employee_'+String.format('%03d',n)
 Support.check(Support.accounts()[alias]?.username && Support.accounts()[alias]?.password,'Configure private credentials for '+alias+' first.')
 Map access=(Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access'),200)
 Support.check(access.roleCode=='EMPLOYEE' && access.accountStatus=='ACTIVE','Supplied QA identity must be an active EMPLOYEE.')
 Map existing=(Map)pool.accounts[alias]
 if(existing) Support.check(existing.accountId==access.accountId,'Pinned supplied account mismatch: '+alias)
 Map approval=(Map)Support.expect(Support.api(alias,'GET','/operations/approval-requests/internal-employee-onboarding/me'),200)
 Support.check(approval.request.approvalRequestStatus=='APPROVED' && approval.employee?.employeeId,'Complete and approve the supplied employee onboarding first.')
 pool.accounts[alias]=[accountId:access.accountId,employeeId:approval.employee.employeeId,authorizedByUser:true]
}
poolFile.setText(Support.JSON.toJson(pool),'UTF-8')
try {
 ['Employees','DisposableCustomer','PhysicalCard'].each { String name ->
  new GroovyShell(this.class.classLoader).evaluate(new File(Support.projectDir(),'tools/qa-setup/'+name+'.groovy'))
 }
 Map config=Support.config();config.readyEmployeeId=pool.accounts.qa_employee_001.employeeId;config.skipSepayTests=true
 new File(Support.projectDir(),'.local/config.json').setText(Support.JSON.toJson(config),'UTF-8')
 println('QA prerequisite preparation completed. Run the UI setup case before the employee update regression.')
} finally {
 roles.each { String code,Map original ->
  Map current=(Map)Support.expect(Support.api('system_admin','GET','/roles/'+original.roleId+'/permissions'),200)
  Support.check(current.permissions.collect { it.permissionId }.sort()==original.data.permissions.collect { it.permissionId }.sort(),'Built-in permission mappings changed: '+code)
 }
 println('Verified unchanged permission mappings on all five built-in roles.')
}
