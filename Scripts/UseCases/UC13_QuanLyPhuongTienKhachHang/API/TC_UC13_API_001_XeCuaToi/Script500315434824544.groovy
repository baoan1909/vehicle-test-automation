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
// Khách hàng xem phương tiện của mình
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC13_API_001_XeCuaToi')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
def context = nativeState.context
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def path = Support.expand('/people/customer-vehicles/me', context).toString()
    def payload = Support.expand(null, context)
    def request = NativeContext.request(findTestObject('API/UC13/TC_UC13_API_001_XeCuaToi'), 'customer', 'GET', path, payload, null, Support.expand([:], context))
    'Gửi request bằng keyword Web Service của Katalon'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def response = WS.sendRequest(request)
    NativeContext.trackUnexpectedCreation(fixtures, response, spec, path)
    'Kiểm tra HTTP status theo hợp đồng test case'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WS.verifyResponseStatusCode(response, 200)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyElementPropertyValue(response, 'success', true)
    CustomKeywords.'qa.StepTrace.passed'(4)
    CustomKeywords.'qa.StepTrace.start'(5)
    assert Support.parse(response.responseBodyContent).timestamp : 'Envelope thành công phải có timestamp.'
    CustomKeywords.'qa.StepTrace.passed'(5)
    CustomKeywords.'qa.StepTrace.start'(6)
    assert NativeContext.header(response, 'Content-Type')?.contains('application/json') : 'API response phải là JSON.'
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    def data = NativeContext.data(response)
    assert data instanceof List : 'Response data phải là danh sách.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    assert data instanceof List && data.every { row -> Automation.field(row, 'createdBy') == null } : 'Danh sách không được lộ createdBy'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    assert data instanceof List && data.every { row -> Automation.field(row, 'updatedBy') == null } : 'Danh sách không được lộ updatedBy'
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    assert data instanceof List && data.every { row -> Automation.field(row, 'customerId') == null } : 'Danh sách không được lộ customerId'
    CustomKeywords.'qa.StepTrace.passed'(10)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
