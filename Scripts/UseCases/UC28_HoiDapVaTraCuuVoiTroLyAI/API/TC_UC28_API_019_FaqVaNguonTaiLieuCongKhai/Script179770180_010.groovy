import qa.NativeContext
import qa.PreconditionMissing
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC28_API_019_FaqVaNguonTaiLieuCongKhai')
Throwable failure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map status = UseCaseScenarios.expect('anonymous','GET','/public/support/assistant/status')
    if (!status.enabled || status.captchaRequiredForAssistant) {
        throw new PreconditionMissing('Cần trợ lý công khai đang bật trên môi trường QA.')
    }
    String path = '/public/support/assistant/messages'
    Map faq = UseCaseScenarios.expect('anonymous','POST',path,
        [message:'Cách đăng ký tài khoản như thế nào?',sessionId:Support.nonexistent()])
    assert faq.answer.contains('email xác minh') && faq.answer.contains('Đăng ký')
    assert faq.citations.any { it.title == 'authentication-and-profile' && it.section == 'Câu hỏi khách hàng thường gặp' }
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map document = UseCaseScenarios.expect('anonymous','POST',path,
        [message:'Đăng nhập như thế nào?',sessionId:Support.nonexistent()])
    assert document.answer.toLowerCase(java.util.Locale.ROOT).contains('đăng nhập')
    assert document.citations.any { it.title == 'authentication-and-profile' && it.section && it.label }
    assert !document.handoffRecommended
    CustomKeywords.'qa.StepTrace.passed'(2)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(state,failure)
}
