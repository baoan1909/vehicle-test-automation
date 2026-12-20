package qa

import com.google.gson.GsonBuilder
import com.kms.katalon.core.configuration.RunConfiguration
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek

class Support {
    static final def JSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
    static final Map TOKEN_CACHE = [:]
    static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
        .followRedirects(HttpClient.Redirect.NEVER).build()
    static File projectDir() {
        String explicit = System.getProperty('qa.projectDir')
        if (explicit) return new File(explicit).canonicalFile
        try {
            String path = RunConfiguration.getProjectDir()
            if (path) return new File(path).canonicalFile
        } catch (Exception ignored) { }
        throw new IllegalStateException('Cannot locate project. Open the project in Katalon Studio.')
    }
    static Map readJson(File file) { (Map) JSON.fromJson(file.getText('UTF-8'), Map) }
    static Map config() {
        File local = new File(projectDir(), '.local/config.json')
        local.exists() ? readJson(local) : [:]
    }
    static Object profile(String key, Object fallback) {
        try {
            Class globals = Support.classLoader.loadClass('internal.GlobalVariable')
            def value = globals.getField(key).get(null)
            if (value != null && value.toString()) return value
        } catch (Exception ignored) { }
        fallback
    }
    static String web() { (profile('WEB_BASE_URL', config().webBaseUrl ?: 'http://localhost:5173') as String).replaceAll('/+$', '') }
    static String api() { (profile('API_BASE_URL', config().apiBaseUrl ?: 'http://localhost:8080/vehicle-management/api') as String).replaceAll('/+$', '') }
    static String authority() { (config().oidcAuthority ?: 'http://localhost:8081/realms/vehicle-management').toString().replaceAll('/+$', '') }
    static String clientId() { (config().oidcClientId ?: 'vehicle-management-frontend').toString() }
    static int timeout() {
        Object value=profile('TIMEOUT', config().timeoutSeconds ?: 30)
        int seconds=value instanceof Number ? ((Number)value).intValue() : new BigDecimal(value.toString()).intValueExact()
        check(seconds > 0,'TIMEOUT must be a positive number of seconds.')
        seconds
    }
    static Map accounts() {
        File file = new File(projectDir(), '.local/accounts.json')
        file.exists() ? readJson(file) : [:]
    }
    static Map account(String role) {
        String prefix = role.toUpperCase(Locale.ROOT)
        Map local = (Map) (accounts()[role] ?: [:])
        String username = System.getenv('QA_' + prefix + '_USERNAME') ?: profile(prefix + '_USERNAME', local.username ?: '').toString()
        String password = System.getenv('QA_' + prefix + '_PASSWORD') ?: profile(prefix + '_PASSWORD', local.password ?: '').toString()
        check(username && password, 'Missing local credentials for role ' + role + '; see docs/RUN_GUIDE.md.')
        [username:username, password:password]
    }
    static void check(Object condition, String message) {
        if (!condition) throw new AssertionError((Object)message)
    }
    static String unique() { 'QA' + Instant.now().toEpochMilli() + UUID.randomUUID().toString().take(5).toUpperCase(Locale.ROOT) }
    static String nonexistent() { UUID.randomUUID().toString() }
    static String nextMonday() { LocalDate.now(ZoneId.of('Asia/Ho_Chi_Minh')).with(TemporalAdjusters.next(DayOfWeek.MONDAY)).toString() }
    static String encode(Object value) { URLEncoder.encode(value.toString(), StandardCharsets.UTF_8) }
    static String query(Map values) { values.findAll { k,v -> v != null }.collect { k,v -> encode(k)+'='+encode(v) }.join('&') }
    static Map parse(String body) {
        if (!body?.trim()) return [:]
        try {
            def value = JSON.fromJson(body, Object)
            return value instanceof Map ? (Map)value : [value:value]
        } catch (Exception ignored) { return [nonJson:true] }
    }
    static String redact(String value) {
        String safe = value ?: ''
        accounts().values().each { a ->
            [a.username,a.password].findAll { it }.each { secret -> safe = safe.replace(secret.toString(), '[REDACTED]') }
        }
        safe.replaceAll('[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}', '[EMAIL]')
            .replaceAll('eyJ[A-Za-z0-9_\\-]+\\.[A-Za-z0-9_\\-]+\\.[A-Za-z0-9_\\-]+', '[TOKEN]')
    }
    static Map api(String role, String method, String path, Object body = null, String bearerOverride = null, Map extraHeaders = [:]) {
        QaPrerequisites.protectRootPermissions(method,path)
        String token = bearerOverride != null ? bearerOverride : (role && role != 'anonymous' ? Authentication.token(role) : '')
        Map headers = ['Accept':'application/json']
        headers.putAll(extraHeaders)
        if (token) headers.Authorization = 'Bearer ' + token
        String serialized = body == null ? null : JSON.toJson(body)
        if (body != null) headers['Content-Type'] = 'application/json'
        Map response = http(method, api()+path, serialized, headers)
        response.path = path
        response.body = parse(response.raw as String)
        response.remove('raw')
        response
    }
    static Map http(String method, String url, String body = null, Map headers = [:]) {
        def builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(Math.max(45, timeout())))
        headers.each { k,v -> builder.header(k.toString(),v.toString()) }
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
        def response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        [status:response.statusCode(), raw:response.body(), headers:response.headers().map()]
    }
    static Object expect(Map response, int status, String context = '') {
        Automation.log('VERIFY HTTP '+status+' '+(response.path ?: '')+(context ? ' | '+context : ''))
        check(response.status == status, "${context} ${response.path ?: ''}: expected HTTP ${status}, actual ${response.status}. " + redact(response.body?.message?.toString() ?: ''))
        if (status >= 200 && status < 300 && status != 204) {
            check(response.body?.success == true, context + ': successful response must have success=true.')
            check(response.body?.timestamp, context + ': missing response timestamp.')
        }
        if (status == 401) {
            String challenge=response.headers['www-authenticate']?.find()?.toString() ?: ''
            check(challenge.toLowerCase(Locale.ROOT).contains('bearer'),context+': unauthenticated response must contain a Bearer challenge.')
        } else if (status >= 400) {
            check(response.body?.success == false, context + ': error response must have success=false.')
            check(response.body?.message, context + ': missing error message.')
        }
        response.body?.data
    }
    static List list(String role, String path) {
        def data = expect(api(role,'GET',path),200,'Read fixture')
        check(data instanceof List, 'Fixture endpoint must return a list: '+path)
        (List)data
    }
    static Map lot(String role = 'partner_admin') {
        def lots = list(role,'/parking/parking-lots')
        def lot = lots.find { it.status == 'ACTIVE' } ?: lots.find { it.status != 'CLOSED' }
        if (!lot) throw new PreconditionMissing('No accessible parking lot for '+role)
        (Map)lot
    }
    static Map foreignLot() {
        Set visible = list('parking_manager','/parking/parking-lots').collect { it.parkingLotId } as Set
        def candidate = list('system_admin','/parking/parking-lots').find { it.parkingLotId && it.status != 'CLOSED' && !visible.contains(it.parkingLotId) }
        if (candidate) return (Map)candidate

        // Use an unassigned QA lot owned by the test, with the same cleanup as other lot fixtures.
        Fixtures fixtures = (Fixtures)NativeContext.ACTIVE.get()?.fixtures
        if (!fixtures || !(URI.create(api()).host in ['localhost','127.0.0.1'])) {
            throw new PreconditionMissing('No unassigned parking lot is available for this local QA check.')
        }
        Map created = fixtures.newLot()
        boolean assigned = list('parking_manager','/parking/parking-lots').any { it.parkingLotId==created.id }
        if (assigned) {
            throw new PreconditionMissing('The supplied parking manager can already see newly created lots in this organization.')
        }
        (Map)created.data
    }
    static Map employee(String role = 'partner_admin') {
        def rows = list(role,'/people/employees')
        def row = rows.find { it.status == 'ACTIVE' } ?: rows.find()
        if (!row) throw new PreconditionMissing('No accessible employee for '+role)
        (Map)row
    }
    static Map role(String code = 'CUSTOMER') {
        def row = list('system_admin','/iam/roles').find { it.code == code }
        if (!row) throw new PreconditionMissing('Missing system role '+code)
        (Map)row
    }
    static Object expand(Object value, Map context) {
        if (value instanceof Map) return value.collectEntries { k,v -> [k,expand(v,context)] }
        if (value instanceof List) return value.collect { expand(it,context) }
        if (!(value instanceof String)) return value
        String text = value
        Map suppliers = [
            unique:{context.unique}, uuid:{context.uuid}, monday:{nextMonday()},
            customerEmail:{account('customer').username}, lot:{lot().parkingLotId},
            foreignLot:{foreignLot().parkingLotId}, organization:{lot().organizationId},
            employee:{employee().employeeId}, role:{role().roleId},
            existingPartnerRequest:{
                def row = list('system_admin','/iam/partner-registrations').find { it.status != 'PENDING' }
                if (!row) throw new PreconditionMissing('No reviewed partner request to verify terminal-state handling.')
                row.approvalRequestId
            }
        ]
        suppliers.putAll(UseCaseData.suppliers(context))
        suppliers.putAll(LastUseCaseData.suppliers(context))
        text.replaceAll(/\$\{([A-Za-z]+)\}/) { all,key ->
            check(suppliers.containsKey(key), 'Unknown data token '+key)
            suppliers[key]().toString()
        }
    }
}

class PreconditionMissing extends RuntimeException {
    PreconditionMissing(String message) { super(message) }
}
