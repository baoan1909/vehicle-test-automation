package qa

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.logging.KeywordLogger
import com.kms.katalon.core.main.SecureDataMasker
import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.testobject.TestObjectProperty
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.impl.HttpTextBodyContent
import com.kms.katalon.core.testobject.impl.HttpBinaryBodyContent
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.OutputType
import org.openqa.selenium.TakesScreenshot
import java.time.Instant
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Infrastructure only: native TC scripts own their actions and assertions. */
class NativeContext {
    static final Map<String,Map> LAST_RESULTS=[:]
    static final ThreadLocal<Map> ACTIVE=new ThreadLocal<Map>()
    static final Map<Map,ResponseObject> ORIGINAL=Collections.synchronizedMap(new IdentityHashMap<Map,ResponseObject>())

    static void protect(Object value) {
        if(value==null || !value.toString()) return
        KeywordLogger logger=KeywordLogger.getInstance(NativeContext)
        SecureDataMasker masker=logger.getSecureDataMasker()
        if(masker==null) { masker=new SecureDataMasker();logger.setSecureDataMasker(masker) }
        masker.addSecureValue(value.toString())
    }
    static void protectPayload(Object value,String key='') {
        if(value instanceof Map) { value.each { k,v -> protectPayload(v,k.toString()) };return }
        if(value instanceof List) { value.each { protectPayload(it,key) };return }
        if(key.toLowerCase(Locale.ROOT)==~ /.*(password|token|secret|authorization).*/) protect(value)
    }
    static Map begin(String id) {
        Map spec=(Map)Automation.cases().find { it.id==id }
        Support.check(spec!=null,'Unknown native test case '+id)
        Support.accounts().values().each { Map account -> protect(account.username);protect(account.password) }
        Map state=[id:id,spec:spec,context:[unique:Support.unique(),uuid:Support.nonexistent()],
            fixtures:spec.uc.substring(2).toInteger()>=21 ? new LastFixtures():new Fixtures(),
            started:System.nanoTime(),recoveries:[],attempts:[]]
        ACTIVE.set(state)
        StepTrace.initialize(state)
        StepTrace.forceStop(state)
        return state
    }
    static Map account(String role) { Map value=Support.account(role);protect(value.username);protect(value.password);value }
    static String token(String role) { String value=Authentication.token(role);protect(value);value }
    static void frontend(String id) {
        Map event=FrontendRecovery.ensure(id)
        if(event && ACTIVE.get()!=null) ACTIVE.get().recoveries.add(event)
    }
    static void configureDriver() {
        String configured=System.getenv('QA_CHROMEDRIVER') ?: Support.config().chromeDriver
        File driver=new File(Support.projectDir(),'.local/drivers/chromedriver.exe')
        if(!configured && driver.exists()) configured=driver.absolutePath
        if(configured) {
            System.setProperty('webdriver.chrome.driver',configured)
            // Studio 11 resolves this project-local override before its bundled driver.
            // A hard link reuses the verified binary without adding another 24 MB copy.
            if(System.getProperty('os.name').toLowerCase(Locale.ROOT).contains('windows')) {
                File preferred=new File(Support.projectDir(),'Include/drivers/chromedriver_win64/chromedriver.exe')
                if(!preferred.exists()) {
                    preferred.parentFile.mkdirs()
                    try { Files.createLink(preferred.toPath(),new File(configured).toPath()) }
                    catch(java.io.IOException ignored) { Files.copy(new File(configured).toPath(),preferred.toPath(),StandardCopyOption.REPLACE_EXISTING) }
                }
            }
        }
        if(Support.config().headless!=false)
            RunConfiguration.setWebDriverPreferencesProperty('args',['--headless=new','--window-size=1440,1000','--disable-notifications'])
    }
    /** Set the actual CSS viewport, including Chrome windows with a minimum outer width. */
    static void setViewport(int width,int height) {
        def driver=DriverFactory.getWebDriver()
        if(driver instanceof org.openqa.selenium.chromium.HasCdp)
            driver.executeCdpCommand('Emulation.clearDeviceMetricsOverride',[:])
        com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords.setViewPortSize(width,height)
        if(driver instanceof org.openqa.selenium.chromium.HasCdp) {
            driver.executeCdpCommand('Emulation.setDeviceMetricsOverride',
                [width:width,height:height,deviceScaleFactor:1,mobile:false])
        }
        Map actual=(Map)((JavascriptExecutor)driver).executeScript('return {width:window.innerWidth,height:window.innerHeight}')
        Support.check(((Number)actual.width).intValue()==width && ((Number)actual.height).intValue()==height,
            "Requested viewport ${width}x${height}; actual viewport ${actual.width}x${actual.height}")
    }
    static RequestObject request(RequestObject object,String role,String method,String path,Object body=null,String bearerOverride=null,Map extraHeaders=[:]) {
        Support.check(object!=null,'Native request must reference an Object Repository object.')
        QaPrerequisites.protectRootPermissions(method,path)
        String bearer=bearerOverride!=null ? bearerOverride : (role && role!='anonymous' ? token(role):'')
        protect(bearer);protectPayload(body)
        Map headers=['Accept':'application/json']+extraHeaders
        extraHeaders.each { k,v -> if(k.toString().toLowerCase(Locale.ROOT)==~ /.*(token|secret|access|authorization).*/) protect(v) }
        if(bearer) headers.Authorization='Bearer '+bearer
        if(body!=null) headers['Content-Type']='application/json'
        object.setServiceType('RESTful');object.setRestRequestMethod(method)
        object.setRestUrl(path.startsWith('http://') || path.startsWith('https://') ? path : Support.api()+path)
        object.setFollowRedirects(false)
        object.setHttpHeaderProperties(headers.collect { k,v -> new TestObjectProperty(k.toString(),ConditionType.EQUALS,v.toString()) })
        object.setBodyContent(body==null ? null : new HttpTextBodyContent(Support.JSON.toJson(body),'UTF-8','application/json'))
        return object
    }
    static RequestObject multipartRequest(RequestObject object,String role,String path,Object payload=[:],Map options=[:]) {
        object=request(object,role,'POST',path)
        String boundary='qa-'+UUID.randomUUID().toString()
        ByteArrayOutputStream stream=new ByteArrayOutputStream()
        def write={ String value -> stream.write(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)) }
        if(options.includeRequest!=false) {
            write('--'+boundary+'\r\nContent-Disposition: form-data; name="request"\r\nContent-Type: application/json\r\n\r\n')
            write(options.rawRequest!=null ? options.rawRequest.toString() : Support.JSON.toJson(payload));write('\r\n')
        }
        List images=options.images!=null ? (List)options.images : ['licensePlateImage','vehicleImage','personImage']
        images.each { String name ->
            write('--'+boundary+'\r\nContent-Disposition: form-data; name="'+name+'"; filename="qa-test.png"\r\nContent-Type: image/png\r\n\r\n')
            if(options.emptyImages!=true) {
                File image=new File(Support.projectDir(),'Include/fixtures/qa-test.png')
                Support.check(image.isFile(),'Missing synthetic QA image fixture.');stream.write(image.bytes)
            }
            write('\r\n')
        }
        write('--'+boundary+'--\r\n')
        String contentType='multipart/form-data; boundary='+boundary
        object.httpHeaderProperties.add(new TestObjectProperty('Content-Type',ConditionType.EQUALS,contentType))
        object.setBodyContent(new HttpBinaryBodyContent(stream.toByteArray(),contentType))
        object
    }
    static RequestObject guestRequest(RequestObject object,String method,String id,String access,Object body=null) {
        protect(access)
        request(object,'anonymous',method,'/public/parking/reservations/'+id,body,null,['X-Reservation-Access':access])
    }
    static String browserToken() {
        String json=((JavascriptExecutor)DriverFactory.getWebDriver()).executeScript('const k=Object.keys(sessionStorage).find(k=>k.startsWith("oidc.user:"));return k?sessionStorage.getItem(k):null;')
        Map user=json ? Support.parse(json):[:]
        ['access_token','id_token','refresh_token'].each { String key -> protect(user[key]) }
        user.access_token?.toString()
    }
    static void attempt(Map state,int number,Throwable failure) {
        state.attempts.add([attempt:number,time:Instant.now().toString(),detail:Support.redact(failure.message ?: failure.class.simpleName)])
        try {
            File folder=new File(Support.projectDir(),'.local/screenshots');folder.mkdirs()
            byte[] bytes=((TakesScreenshot)DriverFactory.getWebDriver()).getScreenshotAs(OutputType.BYTES)
            File screenshot=new File(folder,state.id+'-'+state.fixtures.runId+'-native-attempt-'+number+'.png')
            screenshot.bytes=bytes
            state.attempts.last().screenshot=Support.projectDir().toPath().relativize(screenshot.toPath()).toString().replace('\\','/')
        } catch(Throwable ignored) { }
    }
    static Map wrap(ResponseObject response,String path='') {
        Map value=[status:response.statusCode,body:Support.parse(response.responseBodyContent ?: ''),
            headers:(response.headerFields ?: [:]).collectEntries { k,v -> [(k.toString().toLowerCase(Locale.ROOT)):v] },path:path]
        ORIGINAL[value]=response
        return value
    }
    static ResponseObject original(Map value) {
        ResponseObject response=ORIGINAL[value]
        Support.check(response!=null,'Response did not originate from a native WS.sendRequest step.')
        response
    }
    static Object data(ResponseObject response) { Support.parse(response.responseBodyContent ?: '').data }
    static String header(ResponseObject response,String name) {
        Object value=(response.headerFields ?: [:]).find { k,v -> k?.toString()?.equalsIgnoreCase(name) }?.value
        value instanceof List ? value.join(', ') : value?.toString()
    }
    static void trackUnexpectedCreation(Fixtures fixtures,ResponseObject response,Map spec,String path) {
        Map value=Support.parse(response.responseBodyContent ?: '')
        if(response.statusCode==201 && spec.expected.status!=201 && path=='/people/customer-vehicles/me' && value?.data?.customerVehicleId)
            fixtures.track('vehicle',value.data.customerVehicleId,'customer')
    }
    static Throwable failure(Throwable value) {
        StepTrace.failed(ACTIVE.get(),value)
        if(value instanceof PreconditionMissing) return new AssertionError((Object)('BLOCKED: '+Support.redact(value.message)))
        value
    }
    static void finish(Map state,Throwable failure=null) {
        Fixtures fixtures=(Fixtures)state.fixtures
        Throwable cleanupFailure=null
        try { fixtures.close() } catch(Throwable problem) { cleanupFailure=problem }
        if(!fixtures.cleanupFailures.isEmpty() && cleanupFailure==null) cleanupFailure=new AssertionError((Object)fixtures.cleanupFailures.join('; '))
        Throwable problem=StepTrace.complete(state,failure ?: cleanupFailure)
        String status=problem==null ? 'PASSED' : problem instanceof PreconditionMissing ? 'BLOCKED' :
            problem instanceof AssertionError || problem.class.simpleName.contains('StepFailed') ? 'FAILED':'ERROR'
        Map result=[id:state.id,testCaseId:state.spec.testCaseId,uc:state.spec.uc,type:state.spec.type,title:state.spec.title,role:state.spec.role,
            status:status,durationMs:Math.round((System.nanoTime()-(state.started as long))/1_000_000d),finishedAt:Instant.now().toString(),
            detail:problem==null ? '' : Support.redact(problem.message ?: problem.class.simpleName),
            fixtures:fixtures.resources,fixtureCount:fixtures.resources.size(),cleanupFailures:fixtures.cleanupFailures,
            frontendRecoveries:state.recoveries,uiAttempts:state.attempts,screenshots:state.attempts.findAll { it.screenshot }.collect { it.screenshot },
            steps:state.steps,stepGranularity:'Observed logical steps; stop this TC on first non-Pass.',
            source:'Katalon native Script keywords']
        try {
            LAST_RESULTS[state.spec.testCaseId.toString()]=result
            File folder=new File(Support.projectDir(),'.local/native-results');folder.mkdirs()
            new File(folder,'results-'+fixtures.runId+'.json').setText(Support.JSON.toJson(result),'UTF-8')
        } finally {
            StepTrace.restoreDefault(state)
            ACTIVE.remove();ORIGINAL.clear()
        }
        if(failure==null && problem!=null) throw NativeContext.failure(problem)
    }
}
