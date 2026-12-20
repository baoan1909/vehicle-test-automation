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

def state = NativeContext.begin('TC_UC26_API_019_KhachGuiVaTheoDoiYeuCauHoTro')
Throwable failure = null
String marker = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    String root = '/public/support'
    List categories = Support.list('anonymous',root + '/categories')
    Map selected = categories.find { it.categoryId }
    assert selected.categoryId
    marker = Support.unique().toLowerCase(Locale.ROOT)
    Map body = [categoryId:selected.categoryId,title:'QA Guest Support ' + marker,
        content:'Request for instructions about parking hours.',email:marker+'@example.invalid',
        sessionId:UUID.randomUUID().toString()]
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def req = NativeContext.request(findTestObject('API/Shared/POST'),'anonymous','POST',root + '/requests',body,null,
        ['Idempotency-Key':UUID.randomUUID().toString()])
    def created = WS.sendRequest(req)
    WS.verifyResponseStatusCode(created,201)
    Map report = NativeContext.data(created)
    NativeContext.protect(report.capabilityToken)
    assert report.referenceCode && report.capabilityToken && report.capabilityExpiresAt
    assert report.status == 'OPEN' && report.categoryId == selected.categoryId
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def access = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'anonymous','POST',root + '/requests/access',
        [referenceCode:report.referenceCode,capabilityToken:report.capabilityToken]))
    WS.verifyResponseStatusCode(access,200)
    Map found = NativeContext.data(access)
    assert found.referenceCode == report.referenceCode && found.title == body.title && found.status == 'OPEN'
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (marker != null) LocalAcceptanceDb.removeGuestReport(marker)
    } finally {
        NativeContext.finish(state, failure)
    }
}
