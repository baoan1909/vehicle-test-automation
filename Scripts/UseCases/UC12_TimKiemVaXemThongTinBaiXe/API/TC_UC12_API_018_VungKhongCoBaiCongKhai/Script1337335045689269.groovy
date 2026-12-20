import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import java.time.LocalDate
import java.util.UUID

def nativeState = NativeContext.begin('TC_UC12_API_018_VungKhongCoBaiCongKhai')
def fixtures = nativeState.fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    String path = '/public/parking-lots/nearby?latitude=-80&longitude=0&radiusKm=1&limit=20'
    def request = NativeContext.request(findTestObject('API/Shared/GET'), 'anonymous', 'GET', path)
    def response = WS.sendRequest(request)
    CustomKeywords.'qa.StepTrace.passed'(1)

    CustomKeywords.'qa.StepTrace.start'(2)
    WS.verifyResponseStatusCode(response, 200)
    WS.verifyElementPropertyValue(response, 'success', true)
    assert NativeContext.data(response) == [] : 'A valid lookup outside the QA dataset must return an empty list.'
    CustomKeywords.'qa.StepTrace.passed'(2)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
