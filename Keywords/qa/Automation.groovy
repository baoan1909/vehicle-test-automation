package qa

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import java.time.Instant
import org.openqa.selenium.JavascriptExecutor

class Automation {
    static final String SESSION = Support.unique()
    static List<Map> CASES
    static final Map<String,Map> LAST_RESULTS=[:]
    static List<Map> cases() {
        if (CASES == null) {
            File directory = new File(Support.projectDir(), 'Include/data')
            Support.check(directory.isDirectory(), 'Test definition directory not found: Include/data')
            List<File> files = directory.listFiles().findAll {
                it.isFile() && it.name ==~ /UC\d{2}_.+\.json/
            }.sort { it.name }
            Support.check(!files.isEmpty(), 'No use case definitions found in Include/data/UCxx_*.json')
            List<Map> definitions = []
            Set<String> identifiers = new HashSet<String>()
            files.each { File file ->
                Object parsed = Support.JSON.fromJson(file.getText('UTF-8'), Object)
                Support.check(parsed instanceof List, file.name + ': expected a JSON array of test cases.')
                String expectedUc = file.name.substring(0, file.name.indexOf('_'))
                parsed.each { Object item ->
                    Support.check(item instanceof Map, file.name + ': each test definition must be an object.')
                    Map definition = (Map) item
                    Support.check(definition.uc == expectedUc, file.name + ': test case belongs to a different use case.')
                    Support.check(definition.id instanceof String && definition.id.startsWith('TC_' + expectedUc + '_'),
                        file.name + ': test case ID must start with TC_' + expectedUc + '_.')
                    Support.check(identifiers.add(definition.id.toString()), 'Duplicate test case ID: ' + definition.id)
                    definitions.add(definition)
                }
            }
            CASES = definitions
        }
        CASES
    }
    static void log(String message) {
        if (System.getProperty('qa.standalone')) println(message)
        else KeywordUtil.logInfo(message)
    }
    @Keyword
    void runCase(String caseId) {
        Map spec = cases().find { it.id == caseId }
        Support.check(spec != null,'Test definition not found: '+caseId)
        long started = System.nanoTime()
        Fixtures fixtures = spec.uc.toString().substring(2).toInteger()>=21 ? new LastFixtures() : new Fixtures()
        Browser browser = null
        Throwable problem = null
        List<Map> recoveries=[]
        List<Map> uiAttempts=[]
        log('START '+caseId+' | '+spec.title+' | role='+spec.role)
        try {
            switch (spec.kind) {
                case 'api': apiCase(spec,fixtures); break
                case 'workflow': Workflows.run(spec.workflow.toString(),fixtures); break
                case 'scenario': UseCaseScenarios.run(spec,fixtures); break
                case 'lastScenario': LastUseCaseScenarios.run(spec,fixtures); break
                case 'uiPage':
                case 'uiForm':
                case 'uiLogin':
                case 'uiInvalidLogin':
                case 'uiProtected':
                case 'uiScenario':
                    for(int attempt=1;attempt<=2;attempt++) {
                        Map recovery=FrontendRecovery.ensure(caseId)
                        if(recovery) recoveries.add(recovery)
                        browser = new Browser()
                        try {
                            if(spec.kind=='uiScenario') UiScenarios.run(spec,browser,fixtures)
                            else uiCase(spec,browser)
                            break
                        } catch(Throwable uiFailure) {
                            browser.screenshot(caseId+'-attempt-'+attempt)
                            uiAttempts.add([attempt:attempt,time:Instant.now().toString(),detail:Support.redact(uiFailure.message ?: uiFailure.class.simpleName)])
                            if(attempt>=2 || FrontendRecovery.healthy()) throw uiFailure
                            browser.close();browser=null
                            Map recovered=FrontendRecovery.ensure(caseId,'retry_after_connection_loss')
                            if(recovered) recoveries.add(recovered)
                        }
                    }
                    break
                default: throw new IllegalArgumentException('Unknown test kind '+spec.kind)
            }
        } catch (Throwable failure) {
            problem=failure
            if (browser != null) browser.screenshot(caseId)
        } finally {
            try { browser?.close() } catch (Throwable failure) { if (problem == null) problem=failure }
            fixtures.close()
        }
        if (!fixtures.cleanupFailures.isEmpty() && problem == null)
            problem = new AssertionError((Object)('Fixture cleanup failed: '+fixtures.cleanupFailures.join('; ')))
        String status=problem == null ? 'PASSED' : problem instanceof PreconditionMissing ? 'BLOCKED' : problem instanceof AssertionError ? 'FAILED' : 'ERROR'
        String detail=problem == null ? '' : problem instanceof AssertionError || problem instanceof PreconditionMissing ? Support.redact(problem.message) : 'Execution error: '+problem.class.simpleName
        Map result=[id:caseId,uc:spec.uc,type:spec.type,title:spec.title,role:spec.role,status:status,
            durationMs:Math.round((System.nanoTime()-started)/1_000_000d),finishedAt:Instant.now().toString(),
            detail:detail,cleanupFailures:fixtures.cleanupFailures,fixtureCount:fixtures.resources.size(),fixtures:fixtures.resources,
            frontendRecoveries:recoveries,uiAttempts:uiAttempts,source:System.getProperty('qa.executionSource','Katalon Studio')]
        LAST_RESULTS[spec.testCaseId.toString()]=result
        File folder=new File(Support.projectDir(),'.local/results');folder.mkdirs()
        File stream=new File(folder,'run-'+SESSION+'.jsonl')
        stream.append(Support.JSON.toJson(result).replaceAll('[\\r\\n]+','')+'\n','UTF-8')
        log(status+' '+caseId+(detail ? ' | '+detail : ''))
        if (problem != null) {
            File errors=new File(Support.projectDir(),'.local/errors');errors.mkdirs()
            StringWriter buffer=new StringWriter();problem.printStackTrace(new PrintWriter(buffer))
            new File(errors,caseId+'.log').setText(Support.redact(buffer.toString()),'UTF-8')
            throw new AssertionError((Object)(status+': '+caseId+' | '+detail))
        }
    }
    static void apiCase(Map spec,Fixtures fixtures=null) {
        if(spec.uc.toString().substring(2).toInteger()>=21) LastUseCaseScenarios.deletionGuard(spec)
        Map context=[unique:Support.unique(),uuid:Support.nonexistent()]
        String path=Support.expand(spec.path,context)
        Object payload=Support.expand(spec.payload,context)
        Map response=spec.transport=='multipart' ? MultipartApi.send(spec.role.toString(),path,payload,(Map)(spec.multipart ?: [:])) :
            Support.api(spec.role.toString(),spec.method.toString(),path,payload,spec.bearerOverride?.toString(),(Map)(Support.expand(spec.headers,context) ?: [:]))
        if(fixtures && response.status==201 && spec.expected.status!=201 && path=='/people/customer-vehicles/me' && response.body?.data?.customerVehicleId)
            fixtures.track('vehicle',response.body.data.customerVehicleId,spec.role.toString())
        Object data=Support.expect(response,(spec.expected.status as Number).intValue(),spec.id.toString())
        String contentType=response.headers['content-type']?.find()?.toString() ?: ''
        if (response.status != 401) Support.check(contentType.contains('application/json'),'API response must be JSON.')
        if (spec.expected.shape == 'list') Support.check(data instanceof List,'Response data must be a list.')
        if (spec.expected.shape == 'map') Support.check(data instanceof Map,'Response data must be an object.')
        if (spec.expected.empty == true) Support.check(data instanceof List && data.isEmpty(),'Unknown search keyword must return an empty list.')
        (spec.expected.fields ?: [:]).each { key,value ->
            Support.check(field(data,key.toString()) == value,'Response data field '+key+' has an unexpected value.')
        }
        (spec.expected.required ?: []).each { key -> Support.check(field(data,key.toString()) != null,'Response must include data.'+key) }
        if (spec.expected.every) {
            Support.check(data instanceof List,'Every-row checks require a list.')
            spec.expected.every.each { key,value -> Support.check(data.every { field(it,key.toString()) == value },'Filtered rows do not match '+key) }
        }
        (spec.expected.absent ?: []).each { key -> Support.check(field(data,key.toString())==null,'User response must omit '+key) }
        (spec.expected.everyAbsent ?: []).each { key ->
            Support.check(data instanceof List,'List field-redaction assertions require a list.')
            Support.check(data.every { field(it,key.toString())==null },'List row must omit '+key)
        }
        if(spec.expected.maxItems!=null) Support.check(data instanceof List && data.size()<=((Number)spec.expected.maxItems).intValue(),'Response exceeds requested limit.')
        if(spec.expected.messageContains) Support.check(response.body?.message?.toString()?.contains(spec.expected.messageContains.toString()),'Expected business error message: '+spec.expected.messageContains)
    }
    static Object field(Object data,String path) {
        Object current=data
        for (String part : path.split('\\.')) {
            if (!(current instanceof Map)) return null
            current=current[part]
        }
        current
    }
    static void uiCase(Map spec, Browser browser) {
        Map context=[unique:Support.unique(),uuid:Support.nonexistent()]
        if (spec.kind == 'uiLogin') {
            browser.login(spec.role.toString())
            String expectedPrefix=spec.role == 'customer' ? '/customer/' : '/admin/'
            Support.check(new URI(browser.driver.currentUrl).path.startsWith(expectedPrefix),'Authenticated role must land in the expected portal.')
            String token=((JavascriptExecutor)browser.driver).executeScript('''
                const key=Object.keys(sessionStorage).find(k=>k.startsWith('oidc.user:'));
                return key ? JSON.parse(sessionStorage.getItem(key)).access_token : null;
            ''')
            Support.check(token,'UI login must produce an OIDC user session.')
            Map identity=(Map)Support.expect(Support.api('anonymous','GET','/iam/accounts/current-access',null,token),200,'Verify actual UI session')
            Support.check(identity.roleCode == spec.role.toString().toUpperCase(Locale.ROOT),'UI session must belong to the intended role.')
            Support.check(identity.accessState == 'ACTIVE','UI account must have active operational access.')
            return
        }
        if (spec.kind == 'uiInvalidLogin') {
            browser.visit('/login')
            browser.fill('#username','qa_nonexistent_'+context.unique)
            browser.fill('#password','Qa!7InvalidFixture')
            browser.click('#kc-login')
            browser.element('.vm-auth-alert-error[role=alert], #input-error, .alert-error, #kc-error-message')
            browser.text('Email hoặc mật khẩu không đúng.')
            Support.check(!browser.driver.currentUrl.startsWith(Support.web()),'Invalid credentials must not create an application session.')
            return
        }
        if (spec.kind == 'uiProtected') {
            browser.visit(spec.route.toString())
            browser.element('#username')
            Support.check(browser.driver.currentUrl.startsWith(Support.authority()),'Anonymous admin route must redirect to the configured identity provider.')
            return
        }
        if (spec.role && spec.role != 'anonymous') browser.login(spec.role.toString())
        browser.visit(spec.route.toString())
        browser.path(new URI(Support.web()+spec.route).path)
        if (spec.kind == 'uiForm') {
            (spec.fill ?: [:]).each { selector,value -> browser.fill(selector.toString(),Support.expand(value,context)) }
            if (spec.acceptTerms == true) browser.click('input[type=checkbox]')
            browser.click('button[type=submit]')
        }
        (spec.texts ?: []).each { browser.text(it.toString()) }
        (spec.selectors ?: []).each { browser.element(it.toString()) }
        if (spec.searchSelector) {
            browser.fill(spec.searchSelector.toString(),'qa_no_results_'+context.unique)
            browser.text(spec.emptyText.toString())
        }
        if (spec.kind == 'uiForm') browser.path(new URI(Support.web()+spec.route).path)
    }
}
