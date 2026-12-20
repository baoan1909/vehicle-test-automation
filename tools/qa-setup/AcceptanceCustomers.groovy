
import qa.Support
import qa.Fixtures
import qa.UseCaseData
import qa.UseCaseScenarios
import java.time.LocalDate
import java.time.ZoneId

File project = Support.projectDir()
File registry = new File(project, '.local/qa-acceptance-customers.json')
File credentials = new File(project, '.local/accounts.json')
Map state = registry.isFile() ? Support.readJson(registry) : [ownership: 'QA_ONLY', customers: [:]]
Support.check(state.ownership == 'QA_ONLY', 'Accept only the local QA customer registry.')
Map accounts = Support.accounts()
Map settings = [:]
new File(System.getProperty('qa.backendEnvFile')).eachLine('UTF-8') { String line ->
    int split = line.indexOf('=')
    if (split > 0 && !line.trim().startsWith('#')) {
        settings[line.substring(0, split).trim()] = line.substring(split + 1).trim().replaceAll(/^['"]|['"]$/, '')
    }
}
String identity = settings.KEYCLOAK_BASE_URL ?: 'http://localhost:8081'
String realm = settings.KEYCLOAK_REALM ?: 'vehicle-management'
Support.check(URI.create(identity).host in ['localhost', '127.0.0.1'], 'Identity fixture requires a loopback server.')
Map token = Support.http('POST', identity + '/realms/' + realm + '/protocol/openid-connect/token',
    Support.query([grant_type: 'client_credentials', client_id: settings.KEYCLOAK_ADMIN_CLIENT_ID,
        client_secret: settings.KEYCLOAK_ADMIN_CLIENT_SECRET]), ['Content-Type': 'application/x-www-form-urlencoded'])
Support.check(token.status == 200, 'Local identity administration is unavailable.')
Map auth = ['Authorization': 'Bearer ' + Support.parse(token.raw.toString()).access_token,
            'Content-Type': 'application/json']
String approvalPath = '/operations/approval-requests/customer-onboarding'
def saveRegistry = { registry.setText(Support.JSON.toJson(state), 'UTF-8') }

Map scenarios = [
    qa_accept_customer: [target: 'APPROVED', suffix: '1901'],
    qa_accept_no_profile: [target: 'NO_PROFILE', suffix: '1902'],
    qa_accept_pending: [target: 'PENDING', suffix: '1903'],
    qa_accept_rejected: [target: 'REJECTED', suffix: '1904']
]
scenarios.each { String alias, Map scenario ->
    Map item = (Map)(state.customers[alias] ?: [:])
    if (item.accountId) {
        Support.check(item.owned == true && item.email?.toString() ==~ /qa_accept_[a-z_]+_[0-9]+@example\.invalid/,
            'Refuse to modify a customer outside this QA registry.')
        Map existing = Support.api('system_admin', 'GET', '/iam/accounts/provisioned/' + item.accountId)
        if (existing.status == 404) item = [:]
        else Support.expect(existing, 200, 'Read the saved local QA identity')
    }
    if (!item.accountId) {
        String username = alias + '_' + System.currentTimeMillis()
        String email = username + '@example.invalid'
        Map account = (Map)Support.expect(Support.api('system_admin', 'POST', '/iam/accounts/provisioned',
            [username: username, email: email, fullName: 'QA Acceptance ' + scenario.suffix, roleCode: 'CUSTOMER']), 201)
        item = [owned: true, accountId: account.account.accountId, keycloakUserId: account.account.keycloakUserId,
                email: email]
        state.customers[alias] = item
        accounts[alias] = [username: email, password: 'Qa!' + UUID.randomUUID().toString() + '9a']
        credentials.setText(Support.JSON.toJson(accounts), 'UTF-8')
        saveRegistry()
    }
    Support.check(item.owned == true && item.keycloakUserId && accounts[alias]?.username == item.email &&
        accounts[alias]?.password, 'Missing credentials for a dedicated QA identity.')
    if (item.identityReady != true) {
        String userUrl = identity + '/admin/realms/' + realm + '/users/' + item.keycloakUserId
        int resetStatus = Support.http('PUT', userUrl + '/reset-password',
            Support.JSON.toJson([type:'password', temporary:false, value:accounts[alias].password]), auth).status
        Support.check(resetStatus == 204, 'Cannot initialize a dedicated QA password.')
        Map userRead = Support.http('GET', userUrl, null, auth)
        Support.check(userRead.status == 200, 'Cannot read the dedicated identity.')
        Map user = Support.parse(userRead.raw.toString())
        Support.check(user.email == item.email, 'The local identity does not belong to this QA fixture.')
        user.requiredActions = []
        user.emailVerified = true
        Support.check(Support.http('PUT', userUrl, Support.JSON.toJson(user), auth).status == 204,
            'Cannot finish local identity provisioning.')
        item.identityReady = true
        saveRegistry()
    }
    Support.TOKEN_CACHE.remove(alias)
    Map access = (Map)Support.expect(Support.api(alias, 'GET', '/iam/accounts/current-access'), 200)
    Support.check(access.accountId == item.accountId && access.roleCode == 'CUSTOMER',
        'The authenticated identity must match the local QA registry.')
    if (scenario.target == 'NO_PROFILE') {
        Support.check(access.onboardingRequired == true && !access.onboardingApprovalStatus,
            'The QA identity for profile validation must be awaiting its initial profile.')
        item.accessState = access.accessState
        saveRegistry()
        return
    }
    Map approval = Support.api(alias, 'GET', approvalPath + '/me')
    if ((access.onboardingRequired == true && !access.onboardingApprovalStatus) ||
        approval.status == 404 || (approval.status == 200 && !approval.body?.data?.request?.approvalRequestId)) {
        Support.expect(Support.api(alias, 'POST', '/iam/accounts/onboarding',
            [fullName: 'QA Acceptance ' + scenario.suffix, phoneNumber: '090000' + scenario.suffix,
             dateOfBirth: '2000-01-01', gender: 'Nam', identifyCard: 'QAONLY' + scenario.suffix]), 200)
        approval = Support.api(alias, 'GET', approvalPath + '/me')
    }
    Map detail = (Map)Support.expect(approval, 200, 'Read the submitted QA profile')
    String approvalId = detail.request?.approvalRequestId
    Support.check(approvalId, 'A submitted QA profile must provide its approval ID.')
    if (detail.request.approvalRequestStatus == 'PENDING' && scenario.target in ['APPROVED','REJECTED']) {
        String decision = scenario.target == 'APPROVED' ? '/approve' : '/reject'
        String note = scenario.target == 'APPROVED' ? 'QA acceptance profile approved' : 'QA acceptance profile requires correction'
        Map body = [note: note]
        if (detail.request.reviewRevision != null) body.expectedReviewRevision = detail.request.reviewRevision
        Support.expect(Support.api('system_admin', 'PATCH', approvalPath + '/' + approvalId + decision, body), 200,
            'Apply the intended decision to the dedicated QA profile')
        detail = (Map)Support.expect(Support.api(alias, 'GET', approvalPath + '/me'), 200)
        item.decisionNote = note
    }
    Support.check(detail.request.approvalRequestStatus == scenario.target,
        'The QA profile must be in the intended ' + scenario.target + ' state.')
    item.customerId = detail.customer?.customerId
    item.approvalId = approvalId
    item.approvalStatus = detail.request.approvalRequestStatus
    item.decisionNote = detail.request.note
    saveRegistry()
}
String alias = 'qa_accept_customer'
Map approved = state.customers[alias]
Support.check(approved.customerId && approved.approvalStatus == 'APPROVED',
    'An approved customer must expose its business record.')
Fixtures resources = new Fixtures()
try {
    if (approved.vehicleId) {
        Map existing = Support.api(alias, 'GET', '/people/customer-vehicles/' + approved.vehicleId)
        if (existing.status == 404) {
            approved.remove('vehicleId')
            approved.remove('subscriptionId')
            approved.remove('invoiceId')
        } else Support.expect(existing, 200, 'Read the saved QA vehicle')
    }
    if (!approved.vehicleId) {
        approved.vehicleId = UseCaseScenarios.vehicle(resources, alias).id
        saveRegistry()
        resources.resources.clear()
    }
    if (approved.subscriptionId) {
        Map existing = Support.api(alias, 'GET', '/access-control/subscriptions/' + approved.subscriptionId)
        if (existing.status == 404) approved.remove('subscriptionId')
        else Support.expect(existing, 200, 'Read the saved QA subscription')
    }
    String today = LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).toString()
    if (!approved.subscriptionId) {
        Set capacityLots = Support.list('partner_admin', '/parking/zones').findAll {
            it.status == 'ACTIVE' && it.trackingMode == 'CAPACITY'
        }.collect { it.parkingLotId } as Set
        Map lot = Support.list('anonymous', '/public/parking-lots').find {
            it.status == 'ACTIVE' && capacityLots.contains(it.parkingLotId)
        } as Map
        Support.check(lot?.parkingLotId, 'Prepare a published CAPACITY QA lot for the second customer.')
        Map free = Support.list('anonymous', '/public/pricing/ticket-types?parkingLotId=' + lot.parkingLotId)
            .find { it.code == 'FREE' } as Map
        Support.check(free?.ticketTypeId, 'The selected local lot requires a published FREE ticket type.')
        Map created = (Map)Support.expect(Support.api(alias, 'POST', '/access-control/subscriptions/me',
            [customerVehicleId:approved.vehicleId, ticketTypeId:free.ticketTypeId, parkingLotId:lot.parkingLotId,
             periodQuantity:1, requestedEffectiveFrom:today, physicalCardRequested:false]), 201, 'Register the QA vehicle')
        approved.parkingLotId = lot.parkingLotId
        approved.subscriptionId = created.subscriptionId
        saveRegistry()
    }
    Map ticket = (Map)Support.expect(Support.api(alias, 'GET', '/access-control/subscriptions/' + approved.subscriptionId), 200)
    if (ticket.status == 'PENDING') {
        Support.expect(Support.api('partner_admin', 'PATCH', '/access-control/subscriptions/' + approved.subscriptionId + '/approve'),
            200, 'Approve the second customer QA ticket')
        ticket = (Map)Support.expect(Support.api(alias, 'GET', '/access-control/subscriptions/' + approved.subscriptionId), 200)
    }
    Support.check(ticket.customerVehicleId == approved.vehicleId && ticket.parkingLotId == approved.parkingLotId,
        'The approved QA customer must own the registered vehicle and ticket at the same lot.')
    Support.check(ticket.status == 'ACTIVE', 'The FREE QA ticket must be active.')
    if (approved.invoiceId) {
        Map invoiceRead = Support.api(alias, 'GET', '/billing/invoices/' + approved.invoiceId)
        if (invoiceRead.status == 404) approved.remove('invoiceId')
        else Support.expect(invoiceRead, 200, 'Read the saved synthetic invoice')
    }
    if (!approved.invoiceId) {
        Map invoice = (Map)Support.expect(Support.api('partner_admin', 'POST', '/billing/invoices',
            [customerId:approved.customerId, parkingLotId:approved.parkingLotId, amount:10000, discountAmount:0]), 201,
            'Create the second customer QA invoice')
        approved.invoiceId = invoice.invoiceId
        saveRegistry()
    }
    Map invoice = (Map)Support.expect(Support.api(alias, 'GET', '/billing/invoices/' + approved.invoiceId), 200)
    Support.check(invoice.customerId == approved.customerId && invoice.parkingLotId == approved.parkingLotId,
        'The second customer must be able to read only its own synthetic invoice in this fixture.')
    println('Prepared four customer profile states and verified the approved QA vehicle, active ticket and invoice.')
} finally {
    resources.close()
}
