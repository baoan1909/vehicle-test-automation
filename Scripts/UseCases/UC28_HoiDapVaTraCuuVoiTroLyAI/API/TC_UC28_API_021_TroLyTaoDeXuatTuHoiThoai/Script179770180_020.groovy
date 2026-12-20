import qa.AcceptanceAssistant
import qa.AcceptanceCustomerData
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios

def state = NativeContext.begin('TC_UC28_API_021_TroLyTaoDeXuatTuHoiThoai')
Throwable failure = null
List generated = []
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    String owner = AcceptanceCustomerData.APPROVED
    AcceptanceCustomerData.require(owner)
    Map category = Support.list('anonymous','/public/support/categories').find { it.categoryId }
    assert category.categoryId
    String title = 'QA support action ' + Support.unique()
    String content = 'Toi can kiem tra yeu cau ho tro tren moi truong QA.'
    String question = 'Hãy soạn thẻ xác nhận tạo phiếu hỗ trợ; danh mục mã: ' + category.categoryId +
        '; tiêu đề: "' + title + '"; nội dung: "' + content + '"'
    List history = AcceptanceAssistant.exchange(owner,question,generated,'WAITING_CONFIRMATION')
    Map turn = generated[0]
    turn.title = title
    Map message = history.find { it.replyToMessageId == turn.message && it.messageType == 'ACTION_CARD' &&
        it.relatedSchema == 'ai' && it.relatedTable == 'ai_tool_calls' }
    assert message?.relatedId : 'Hội thoại trợ lý chưa tạo thẻ đề xuất cho câu yêu cầu QA.'
    turn.action = message.relatedId
    String path = '/ai/tool-calls/' + turn.action
    Map pending = UseCaseScenarios.expect(owner,'GET',path)
    assert pending.status == 'AWAITING_CONFIRMATION' && pending.toolName == 'create_support_ticket'
    assert LocalAcceptanceDb.qaConversationTickets(turn).isEmpty()
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map result = UseCaseScenarios.expect(owner,'POST',path + '/confirm')
    assert result.status == 'SUCCEEDED'
    List tickets = LocalAcceptanceDb.qaConversationTickets(turn)
    assert tickets.size() == 1 && tickets[0].title == title && tickets[0].content == content
    assert tickets[0].requester == turn.account && tickets[0].category == category.categoryId
    CustomKeywords.'qa.StepTrace.passed'(2)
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
