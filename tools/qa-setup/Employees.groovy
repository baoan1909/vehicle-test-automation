import qa.*
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDate
Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],'QA bootstrap is restricted to local APIs.')
File project=Support.projectDir()
File privateFile=new File(project,'.local/qa-fixture-pool.json')
Map pool=privateFile.isFile() ? Support.readJson(privateFile) : [ownership:'QA_ONLY',createdAt:Instant.now().toString(),accounts:[:]]
Map accounts=Support.accounts()
Map env=[:]
new File(System.getProperty('qa.backendEnvFile')).readLines('UTF-8').each { String line ->
 if(line && !line.startsWith('#') && line.contains('=')){int n=line.indexOf('=');env[line.substring(0,n).trim()]=line.substring(n+1).trim().replaceAll(/^['"]|['"]$/,'')}
}
String base=env.KEYCLOAK_BASE_URL ?: 'http://localhost:8081'
String realm=env.KEYCLOAK_REALM ?: 'vehicle-management'
Support.check(URI.create(base).host in ['localhost','127.0.0.1'],'QA account initialization restricted to local Keycloak.')
Map tokenResponse=Support.http('POST',base+'/realms/'+realm+'/protocol/openid-connect/token',Support.query([
 grant_type:'client_credentials',client_id:env.KEYCLOAK_ADMIN_CLIENT_ID,client_secret:env.KEYCLOAK_ADMIN_CLIENT_SECRET]),['Content-Type':'application/x-www-form-urlencoded'])
Support.check(tokenResponse.status==200,'Local service credential exchange failed.')
String adminToken=Support.parse(tokenResponse.raw.toString()).access_token
Map headers=['Authorization':'Bearer '+adminToken,'Content-Type':'application/json']
def persist={ -> privateFile.setText(Support.JSON.toJson(pool),'UTF-8');new File(project,'.local/accounts.json').setText(Support.JSON.toJson(accounts),'UTF-8') }
for(int number=4;number<=7;number++) {
 String alias='qa_employee_'+String.format('%03d',number)
 Map item=(Map)(pool.accounts[alias] ?: [:])
 if (item.accountId && item.owned == true &&
     item.username?.toString()?.startsWith('qa_auto_emp_') &&
     item.email?.toString()?.endsWith('@example.invalid')) {
  Map known = Support.api('system_admin','GET','/iam/accounts/provisioned/'+item.accountId)
  if (known.status == 404) {
   item = [:]
   Support.TOKEN_CACHE.remove(alias)
  } else {
   Support.expect(known,200,'Verify persisted QA roster account')
  }
 }
 if(!item.accountId){
  String name='qa_auto_emp_'+String.format('%03d',number)+'_'+System.currentTimeMillis()
  Map created=(Map)Support.expect(Support.api('partner_admin','POST','/iam/accounts/provisioned',[
    username:name,email:name+'@example.invalid',fullName:'QA AUTO EMP '+String.format('%03d',number),roleCode:'EMPLOYEE']),201,'Provision QA staff')
  item=[accountId:created.account.accountId,keycloakUserId:created.account.keycloakUserId,username:name,email:name+'@example.invalid',owned:true]
  pool.accounts[alias]=item
  accounts[alias]=[username:item.username,password:Support.accounts().qa_employee_001.password]
  persist()
 }
 if(item.approved==true) { QaPrerequisites.employee(alias); println('Reused pinned '+alias); continue }
 Support.check(item.owned==true && item.username.toString().startsWith('qa_auto_emp_') && item.email.toString().endsWith('@example.invalid'),'Only owned synthetic identities may receive a bootstrap password.')
 Map update=Support.http('PUT',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId+'/reset-password',Support.JSON.toJson([
   type:'password',temporary:false,value:accounts[alias].password]),headers)
 Support.check(update.status==204,'Could not set local QA fixture password.')
 Map read=Support.http('GET',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId,null,headers)
 Support.check(read.status==200,'Cannot read owned Keycloak user.')
 Map user=Support.parse(read.raw.toString())
 user.requiredActions=[];user.emailVerified=true
 Map enabled=Support.http('PUT',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId,Support.JSON.toJson(user),headers)
 Support.check(enabled.status==204,'Could not initialize owned QA identity.')
 Support.TOKEN_CACHE.remove(alias)
 Map current=Support.api(alias,'GET','/iam/accounts/current-access')
 Support.check(current.status==200 && current.body?.data?.accountId==item.accountId,'QA identity pin failed.')
 if(current.body.data.onboardingRequired==true){
  Map completed=Support.api(alias,'POST','/iam/accounts/onboarding',[
   fullName:'QA AUTO EMP '+String.format('%03d',number),phoneNumber:'090009'+String.format('%04d',number),dateOfBirth:'2000-01-01',gender:'Nam',identifyCard:'QAONLY'+String.format('%06d',number),avatarUrl:null])
  Support.check(completed.status in [200,201],'QA onboarding failed HTTP '+completed.status+': '+completed.body?.message)
 }
 Map approval=Support.api(alias,'GET','/operations/approval-requests/internal-employee-onboarding/me')
 Support.check(approval.status==200,'QA onboarding approval not found.')
 if(approval.body.data.request.approvalRequestStatus=='PENDING')
  Support.expect(Support.api('partner_admin','PATCH','/operations/approval-requests/internal-employee-onboarding/'+approval.body.data.request.approvalRequestId+'/approve',[note:'QA local roster fixture']),200,'Approve QA onboarding')
 Map finalApproval=Support.api(alias,'GET','/operations/approval-requests/internal-employee-onboarding/me')
 item.employeeId=finalApproval.body?.data?.employee?.employeeId
 Support.check(item.employeeId,'Approved QA identity must have employeeId.')
 item.approved=true;persist()
 println('Prepared '+alias+' with approved workforce profile.')
}
