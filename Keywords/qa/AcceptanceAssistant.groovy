package qa

class AcceptanceAssistant {
    static Map expectedVehicles(String role) {
        List rows = Support.list(role,'/people/customer-vehicles/me?limit=20')
        List<String> plates = rows.collect { it.licensePlate.toString() }
        Set<String> masked = plates.take(5).collect { '***' + it.substring(Math.max(0,it.length()-3)) } as Set
        return [masked:masked,plates:plates]
    }

    static void verifyOwnVehicles(String answer, Map own, Map other) {
        Set shown = (answer =~ /\*\*\*[A-Z0-9.-]{3}/).collect { it.toString() } as Set
        Support.check(shown == own.masked, 'Trợ lý không trả đúng danh sách biển số đã che của khách đang đăng nhập.')
        Support.check(!shown.any { other.masked.contains(it) && !own.masked.contains(it) },
            'Trợ lý trả về xe ngoài danh sách của khách hiện hành.')
        Support.check(!(own.plates + other.plates).any { answer.contains(it) },
            'Trợ lý trả về biển số đầy đủ thay vì dữ liệu đã che.')
    }

    static String ask(String role, String question, List generated) {
        List history = exchange(role,question,generated)
        Map turn = generated.last()
        Map reply = (Map)history.find { it.replyToMessageId == turn.message && it.messageType == 'ASSISTANT_TEXT' }
        Support.check(reply?.content, 'Không có nội dung trả lời của trợ lý cho tin nhắn QA.')
        return reply.content
    }

    static List exchange(String role, String question, List generated, String expectedStatus = "COMPLETED") {
        Map status = UseCaseScenarios.expect(role,'GET','/ai/assistant/status')
        if (!status.enabled) throw new PreconditionMissing('Cần trợ lý đăng nhập được bật trên local.')
        Map me = UseCaseScenarios.expect(role,'GET','/iam/accounts/current-access')
        Map chat = UseCaseScenarios.expect(role,'GET','/operations/support-tickets/assistant-conversation')
        String path = '/operations/chat/conversations/' + chat.conversationId + '/messages'
        Map message = UseCaseScenarios.expect(role,'POST',path,[content:question],201)
        generated.add([account:me.accountId,conversation:chat.conversationId,message:message.messageId])
        String observation = '/ai/assistant/messages/' + message.messageId + '/status'
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(75)
        Map result = [:]
        while (System.nanoTime() < deadline) {
            result = UseCaseScenarios.expect(role,'GET',observation)
            if (result.terminal || result.status == expectedStatus) break
            Thread.sleep(800)
        }
        Support.check(result.status == expectedStatus && !result.errorCode,
            'Không hoàn tất được hội thoại trợ lý QA, trạng thái ' + result.status + ', mã ' + result.errorCode)
        return Support.list(role,path+'?limit=20')
    }
}
