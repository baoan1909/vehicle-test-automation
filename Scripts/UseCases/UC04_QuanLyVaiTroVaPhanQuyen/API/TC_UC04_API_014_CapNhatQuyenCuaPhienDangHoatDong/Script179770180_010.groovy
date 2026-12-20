import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.Authentication
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.QaPrerequisites
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC04_API_014_CapNhatQuyenCuaPhienDangHoatDong')
Throwable failure = null
Map binding = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    String alias = 'qa_employee_003'
    Map employee = QaPrerequisites.employee(alias)
    Map before = UseCaseScenarios.expect(alias,'GET','/iam/accounts/current-access')
    Map role = UseCaseScenarios.expect('system_admin','POST','/iam/roles',
        [code:Support.unique(),name:'QA effective permissions',description:'Isolated role for permission checks',isSystem:false],201)
    state.fixtures.track('role',role.roleId,'system_admin')
    String token = Authentication.token(alias)
    NativeContext.protect(token)
    binding = [account:employee.accountId, original:before.roleId, qaRole:role.roleId]
    LocalAcceptanceDb.bindDisposableRole(binding)
    Map current = (Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access',null,token),200)
    assert current.accountId == employee.accountId && current.roleId == role.roleId
    String categories = '/operations/support-ticket-categories'
    Support.expect(Support.api(alias,'GET',categories,null,token),403)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map permission = Support.list('system_admin','/permissions').find { it.permissionCode == 'SUPPORT_TICKET_CATEGORY_READ_ALL' }
    assert permission.permissionId
    String path = '/roles/' + role.roleId + '/permissions'
    def acquired = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PUT'),'system_admin','PUT',
        path,[permissionIds:[permission.permissionId]]))
    WS.verifyResponseStatusCode(acquired,200)
    Map granted = (Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access',null,token),200)
    assert granted.permissionCodes.contains(permission.permissionCode)
    Support.expect(Support.api(alias,'GET',categories,null,token),200)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def removed = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/DELETE'),'system_admin','DELETE',
        path + '/' + permission.permissionId))
    WS.verifyResponseStatusCode(removed,200)
    Map after = (Map)Support.expect(Support.api(alias,'GET','/iam/accounts/current-access',null,token),200)
    assert !after.permissionCodes.contains(permission.permissionCode)
    Support.expect(Support.api(alias,'GET',categories,null,token),403)
    Map admin = UseCaseScenarios.expect('system_admin','GET','/iam/accounts/current-access')
    List logs = Support.list('system_admin',path + '/audit-logs')
    Map grant = logs.find { it.action == 'ROLE_PERMISSION_SYNC' }
    Map revoke = logs.find { it.action == 'ROLE_PERMISSION_REVOKE' }
    assert grant.actorAccountId == admin.accountId && grant.eventTime && grant.newData.addedPermissionCodes == [permission.permissionCode]
    assert revoke.actorAccountId == admin.accountId && revoke.eventTime && revoke.newData.removedPermissionCodes == [permission.permissionCode]
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (binding) LocalAcceptanceDb.restoreDisposableRole(binding)
    } finally {
        NativeContext.finish(state,failure)
    }
}
