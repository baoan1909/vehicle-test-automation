package qa

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import java.util.concurrent.TimeUnit

class AcceptanceCustomerData {
    static final String APPROVED = 'qa_accept_customer'
    static final String NO_PROFILE = 'qa_accept_no_profile'
    static final String PENDING = 'qa_accept_pending'
    static final String REJECTED = 'qa_accept_rejected'

    static Map available(String alias = APPROVED) {
        if (!(URI.create(Support.api()).host in ['localhost', '127.0.0.1'])) return null
        File registry = new File(Support.projectDir(), '.local/qa-acceptance-customers.json')
        if (!registry.isFile()) return null
        Map state = Support.readJson(registry)
        Map entry = state.customers?.get(alias) as Map
        if (!entry) return null
        Support.check(state.ownership == 'QA_ONLY' && entry.owned == true &&
            entry.email?.toString() ==~ /qa_accept_[a-z_]+_[0-9]+@example\.invalid/,
            'The requested customer is outside the dedicated local QA registry.')
        entry
    }

    static Map require(String alias = APPROVED) {
        Map entry = available(alias)
        if (!entry?.accountId) {
            throw new PreconditionMissing('Prepare the local AcceptanceCustomers fixtures before this suite.')
        }
        entry
    }

    static Map invoice() {
        Map owner = require()
        if (!owner.invoiceId) throw new PreconditionMissing('Complete the approved QA customer invoice fixture.')
        Map invoice = (Map)Support.expect(Support.api(APPROVED, 'GET', '/billing/invoices/' + owner.invoiceId),
            200, 'Verify the invoice can be read by its QA owner')
        Support.check(invoice.customerId == owner.customerId && invoice.parkingLotId == owner.parkingLotId,
            'The invoice must belong to the approved QA customer in its prepared lot.')
        invoice
    }
    static void waitForProfileStatus(String expected) {
        waitForBrowserCondition(
            'return [...document.querySelectorAll("h2")].some(heading => heading.textContent.trim() === arguments[0] && heading.getClientRects().length > 0);',
            expected, 'No matching profile status heading: ' + expected)
    }

    static void waitForPath(String expected) {
        waitForBrowserCondition('return location.pathname === arguments[0];', expected,
            'The application did not reach the expected path: ' + expected)
    }

    private static void waitForBrowserCondition(String predicate, String expected, String failure) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(Support.timeout())
        while (System.nanoTime() < deadline) {
            Object condition = WebUI.executeJavaScript(predicate, [expected])
            if (condition == true) return
            WebUI.delay(0.5)
        }
        Support.check(false, failure)
    }
    
    static boolean awaitBrowserSession() {
        String origin = Support.web()
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
        while (System.nanoTime() < deadline) {
            def ready = WebUI.executeJavaScript('return location.origin === ' + Support.JSON.toJson(origin) +
                ' && location.pathname !== "/login" && Object.keys(sessionStorage).some(k => k.startsWith("oidc.user:"));', null)
            if (ready == true) return true
            WebUI.delay(0.5)
        }
        return false
    }
    
    static boolean awaitHistoryRows(String plate, boolean expectEmpty) {
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(Support.timeout())
        while (System.nanoTime() < deadline) {
            def ready = WebUI.executeJavaScript('''
                const list = document.querySelector('.vm-history-desktop-timeline');
                if (!list) return false;
                const rows = [...list.querySelectorAll('[role="button"]')];
                if (arguments[1]) return rows.length === 0 && list.innerText.includes('Chưa có phiên gửi xe phù hợp với bộ lọc.');
                return rows.some(row => row.innerText.includes(arguments[0]) && row.innerText.includes('Đã hoàn tất'));
            ''', [plate, expectEmpty])
            if (ready == true) return true
            WebUI.delay(0.5)
        }
        return false
    }
}
