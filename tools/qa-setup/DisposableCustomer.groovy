import qa.*
import java.time.Instant
Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],'QA bootstrap is restricted to local APIs.')
File project=Support.projectDir(),file=new File(project,'.local/qa-fixture-pool.json')
Map pool=Support.readJson(file),accounts=Support.accounts(),env=[:]
String alias='qa_disposable_customer'
new File(System.getProperty('qa.backendEnvFile')).readLines('UTF-8').each { String line ->
 if(line && !line.startsWith('#') && line.contains('=')){int n=line.indexOf('=');env[line.substring(0,n).trim()]=line.substring(n+1).trim().replaceAll(/^['"]|['"]$/,'')}
}
String base=env.KEYCLOAK_BASE_URL ?: 'http://localhost:8081',realm=env.KEYCLOAK_REALM ?: 'vehicle-management'
Support.check(URI.create(base).host in ['localhost','127.0.0.1'],'Local QA identity bootstrap only.')
Map token=Support.http('POST',base+'/realms/'+realm+'/protocol/openid-connect/token',Support.query([grant_type:'client_credentials',client_id:env.KEYCLOAK_ADMIN_CLIENT_ID,client_secret:env.KEYCLOAK_ADMIN_CLIENT_SECRET]),['Content-Type':'application/x-www-form-urlencoded'])
Support.check(token.status==200,'Local QA identity service unavailable.')
Map headers=['Authorization':'Bearer '+Support.parse(token.raw.toString()).access_token,'Content-Type':'application/json']
Map item=(Map)(pool.accounts[alias] ?: [:])
if (item.accountId && item.owned == true &&
    item.email?.toString() ==~ /qa_disposable_[0-9]+@example\.invalid/) {
 Map existing = Support.api('system_admin','GET','/iam/accounts/provisioned/'+item.accountId)
 if (existing.status == 404) {
  item = [:]
  Support.TOKEN_CACHE.remove(alias)
 } else {
  Support.expect(existing,200,'Verify the stored disposable QA customer')
 }
}
if(!item.accountId){
 String name='qa_disposable_'+System.currentTimeMillis()
 Map created=(Map)Support.expect(Support.api('system_admin','POST','/iam/accounts/provisioned',[username:name,email:name+'@example.invalid',fullName:'QA Disposable Customer',roleCode:'CUSTOMER']),201)
 item=[accountId:created.account.accountId,keycloakUserId:created.account.keycloakUserId,username:name,email:name+'@example.invalid',owned:true]
 pool.accounts[alias]=item;accounts[alias]=[username:item.email,password:accounts.qa_employee_001.password]
 file.setText(Support.JSON.toJson(pool),'UTF-8');new File(project,'.local/accounts.json').setText(Support.JSON.toJson(accounts),'UTF-8')
}
Support.check(item.owned==true && item.email.toString().startsWith('qa_disposable_') && item.email.toString().endsWith('@example.invalid'),'Only owned local QA identity may be bootstrapped.')
Support.check(Support.http('PUT',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId+'/reset-password',Support.JSON.toJson([type:'password',temporary:false,value:accounts[alias].password]),headers).status==204,'QA password setup failed.')
Map user=Support.parse(Support.http('GET',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId,null,headers).raw.toString())
user.requiredActions=[];user.emailVerified=true
Support.check(Support.http('PUT',base+'/admin/realms/'+realm+'/users/'+item.keycloakUserId,Support.JSON.toJson(user),headers).status==204,'QA initialization failed.')
Map access=(Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access'),200)
if(access.onboardingRequired==true) Support.expect(Support.api(alias,'POST','/iam/accounts/onboarding',[fullName:'QA Disposable Customer',phoneNumber:'0900090009',dateOfBirth:'2000-01-01',gender:'Nam',identifyCard:'QAONLY000009']),200)
Map approval=Support.api(alias,'GET','/operations/approval-requests/customer-onboarding/me')
Support.check(approval.status==200,'Owned customer onboarding approval must exist.')
if(approval.body.data.request.approvalRequestStatus=='PENDING') Support.expect(Support.api('system_admin','PATCH','/operations/approval-requests/customer-onboarding/'+approval.body.data.request.approvalRequestId+'/approve',[note:'QA disposable customer fixture']),200)
Support.TOKEN_CACHE.remove(alias)
Map impact=Support.api(alias,'GET','/iam/account-deletion-requests/impact')
Support.check(impact.status==200 && ((List)impact.body.data.accountBlockers).isEmpty(),'Disposable QA customer must have no blocking obligations.')
Map config=Support.config();config.qaDisposableDeletionRole=alias;config.qaDisposableDeletionAccountId=item.accountId;config.qaDisposableDeletionAllowed=true
new File(project,'.local/config.json').setText(Support.JSON.toJson(config),'UTF-8')
file.setText(Support.JSON.toJson(pool),'UTF-8')
println('Prepared a separate owned CUSTOMER QA identity with no blockers for deletion-request/cancel testing.')
