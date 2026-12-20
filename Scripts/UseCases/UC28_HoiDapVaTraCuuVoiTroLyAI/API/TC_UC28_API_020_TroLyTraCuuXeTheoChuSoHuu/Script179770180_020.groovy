import qa.AcceptanceAssistant
import qa.AcceptanceCustomerData
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC28_API_020_TroLyTraCuuXeTheoChuSoHuu')
Throwable failure = null
List generated = []
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    String other = AcceptanceCustomerData.APPROVED
    AcceptanceCustomerData.require(other)
    Map carOne = UseCaseScenarios.vehicle(state.fixtures,'customer')
    Map carTwo = UseCaseScenarios.vehicle(state.fixtures,other)
    Map ownFirst = AcceptanceAssistant.expectedVehicles('customer')
    Map ownSecond = AcceptanceAssistant.expectedVehicles(other)
    assert ownFirst.masked != ownSecond.masked
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String first = AcceptanceAssistant.ask('customer','Danh sách phương tiện đã đăng ký của tôi?',generated)
    AcceptanceAssistant.verifyOwnVehicles(first,ownFirst,ownSecond)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    String second = AcceptanceAssistant.ask(other,'Danh sách phương tiện đã đăng ký của tôi?',generated)
    AcceptanceAssistant.verifyOwnVehicles(second,ownSecond,ownFirst)
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        generated.each { LocalAcceptanceDb.removeQaAssistantTurn(it) }
    } finally {
        NativeContext.finish(state,failure)
    }
}
