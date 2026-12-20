import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import qa.LocalAcceptanceDb

def state = NativeContext.begin('TC_UC04_API_013_TruyVetGanVaThuHoiQuyen')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map role = UseCaseScenarios.expect('system_admin', 'POST', '/iam/roles',
        [code:Support.unique(), name:'QA permission audit',description:'Disposable role for permission audit',isSystem:false],201)
    assert role.isSystem == false
    state.fixtures.track('role',role.roleId,'system_admin')
    Map permission = Support.list('system_admin','/permissions').find { it.permissionCode == 'PARKING_LOT_READ_ALL' }
    assert permission.permissionId
    String path = '/roles/' + role.roleId + '/permissions'
    String actor = UseCaseScenarios.expect('system_admin','GET','/iam/accounts/current-access').accountId
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def grant = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PUT'),'system_admin','PUT',path,[permissionIds:[permission.permissionId]]))
    WS.verifyResponseStatusCode(grant, 200)
    assert NativeContext.data(grant).permissions.collect { it.permissionId } == [permission.permissionId]
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def revoke = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/DELETE'),'system_admin','DELETE',path + '/' + permission.permissionId))
    WS.verifyResponseStatusCode(revoke, 200)
    assert NativeContext.data(revoke).permissions.isEmpty()
    def log = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/GET'),'system_admin','GET',path + '/audit-logs'))
    WS.verifyResponseStatusCode(log, 200)
    List events = NativeContext.data(log)
    Map added = events.find { it.action == 'ROLE_PERMISSION_SYNC' }
    Map removed = events.find { it.action == 'ROLE_PERMISSION_REVOKE' }
    assert added.actorAccountId == actor && added.eventTime && added.oldData.permissionCodes.isEmpty()
    assert added.newData.addedPermissionCodes == [permission.permissionCode]
    assert removed.actorAccountId == actor && removed.eventTime && removed.oldData.active == true
    assert removed.newData.active == false && removed.newData.removedPermissionCodes == [permission.permissionCode]
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state, failure)
}
