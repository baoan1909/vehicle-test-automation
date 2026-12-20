import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.AcceptanceDesktop
import qa.NativeContext
import qa.PreconditionMissing
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC28_UI_003_TroLyHoiLaiKhiThieuThongTin')
Throwable failure = null
boolean opened = false
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map status = UseCaseScenarios.expect('anonymous','GET','/public/support/assistant/status')
    if (!status.enabled || status.captchaRequiredForAssistant) {
        throw new PreconditionMissing('Cần trợ lý công khai đang bật và có luồng QA được phép trên local.')
    }
    NativeContext.frontend(state.id.toString())
    NativeContext.configureDriver()
    WebUI.openBrowser('')
    opened = true
    NativeContext.setViewport(1440,1000)
    WebUI.navigateToUrl(Support.web() + '/help')
    def input = AcceptanceDesktop.css('Tin nhắn hỗ trợ','textarea[aria-label="Nhập tin nhắn hỗ trợ"]')
    assert WebUI.waitForElementVisible(input,Support.timeout())
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def send = AcceptanceDesktop.css('Gửi','button[aria-label="Gửi tin nhắn"]')
    WebUI.setText(input,'vẫn lỗi')
    WebUI.click(send)
    def clarify = AcceptanceDesktop.xpath('Trợ lý hỏi thêm thông tin',
        '//*[@role="log"]//article//p[starts-with(normalize-space(.),"Bạn cần trợ giúp ở màn hình hoặc chức năng nào")]')
    assert WebUI.waitForElementVisible(clarify,Support.timeout())
    assert WebUI.getText(clarify).contains('đã đến bước nào')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WebUI.setText(input,'Tôi muốn xem hóa đơn của tôi')
    WebUI.click(send)
    def limit = AcceptanceDesktop.xpath('Trợ lý nêu giới hạn truy cập',
        '//*[@role="log"]//article//p[contains(normalize-space(.),"Bạn cần đăng nhập để tra cứu dữ liệu của chính mình")]')
    assert WebUI.waitForElementVisible(limit,Support.timeout())
    Map answer = UseCaseScenarios.expect('anonymous','POST','/public/support/assistant/messages',
        [message:'Tôi muốn xem hóa đơn của tôi',sessionId:Support.nonexistent()])
    assert answer.diagnosticCode == 'AUTHENTICATION_REQUIRED' && answer.citations.isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (opened) WebUI.closeBrowser()
    } finally {
        NativeContext.finish(state,failure)
    }
}
