import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling
import qa.NativeContext
import qa.Support
import qa.Automation
import qa.LastUseCaseScenarios
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.LastUseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import org.openqa.selenium.Keys
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit
// Kỳ tương lai không có phát sinh trả số liệu 0
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC25_API_012_KyKhongDuLieu')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    LastUseCaseScenarios.deletionGuard(spec)
    def path = Support.expand('/dashboard/overview?fromDate=2099-01-01&toDate=2099-01-01', context).toString()
    def payload = Support.expand(null, context)
    def request = NativeContext.request(findTestObject('API/UC25/TC_UC25_API_012_KyKhongDuLieu'), 'partner_admin', 'GET', path, payload, null, Support.expand([:], context))
    'Gửi request bằng keyword Web Service của Katalon'
    def response = WS.sendRequest(request)
    NativeContext.trackUnexpectedCreation(fixtures, response, spec, path)
    'Kiểm tra HTTP status theo hợp đồng test case'
    WS.verifyResponseStatusCode(response, 200)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert Support.parse(response.responseBodyContent).timestamp : 'Envelope thành công phải có timestamp.'
    assert NativeContext.header(response, 'Content-Type')?.contains('application/json') : 'API response phải là JSON.'
    def data = NativeContext.data(response)
    assert data instanceof Map : 'Response data phải là object.'
    assert Automation.field(data, 'totalRevenue.value') == spec.expected.fields['totalRevenue.value'] : 'Sai giá trị data.totalRevenue.value'
    assert Automation.field(data, 'checkInCount.value') == spec.expected.fields['checkInCount.value'] : 'Sai giá trị data.checkInCount.value'
    assert Automation.field(data, 'checkOutCount.value') == spec.expected.fields['checkOutCount.value'] : 'Sai giá trị data.checkOutCount.value'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
