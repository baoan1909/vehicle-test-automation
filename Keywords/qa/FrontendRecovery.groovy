package qa
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit

class FrontendRecovery {
    static boolean healthy() {
        try {
            URI configured = URI.create(Support.web())
            List<URI> probes = configured.host == 'localhost' ?
                    ['127.0.0.1', '::1'].collect { host ->
                        new URI(configured.scheme, null, host, configured.port, configured.path, null, null)
                    } : [configured]
            return probes.any { URI probe ->
                try {
                    def request = HttpRequest.newBuilder(probe).version(java.net.http.HttpClient.Version.HTTP_1_1)
                            .timeout(Duration.ofSeconds(5)).GET().build()
                    Support.HTTP.send(request,HttpResponse.BodyHandlers.discarding()).statusCode() == 200
                } catch (IOException ignored) { false }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt()
            return false
        } catch (Exception ignored) {
            return false
        }
    }
    static Map ensure(String caseId,String reason='preflight') {
        if(healthy()) return [:]
        URI web=URI.create(Support.web())
        if(!(web.host in ['localhost','127.0.0.1']) || Support.config().autoRestartFrontend==false)
            throw new PreconditionMissing('Frontend unavailable; automatic recovery is limited to explicitly configured local frontend runs.')
        File helper=new File(Support.projectDir(),'tools/Ensure-TestFrontend.ps1')
        if(!helper.isFile()) throw new PreconditionMissing('Missing tools/Ensure-TestFrontend.ps1 for frontend recovery.')
        File directory=new File(Support.projectDir(),'.local/frontend-recovery');directory.mkdirs()
        File log=new File(directory,caseId+'-'+System.currentTimeMillis()+'.log')
        List<String> command=['powershell.exe','-NoProfile','-ExecutionPolicy','Bypass','-File',helper.absolutePath,
            '-ProjectRoot',Support.projectDir().absolutePath]
        if(Support.config().frontendPath) command.addAll(['-FrontendPath',Support.config().frontendPath.toString()])
        def process=new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log).start()
        boolean finished=process.waitFor(150,TimeUnit.SECONDS)
        if(!finished) { process.destroy();throw new PreconditionMissing('Frontend recovery timed out; inspect '+log.name) }
        if(process.exitValue()!=0 || !healthy()) throw new PreconditionMissing('Frontend recovery failed; inspect .local/frontend-recovery/'+log.name)
        Map event=[caseId:caseId,reason:reason,time:Instant.now().toString(),log:log.name]
        new File(directory,'case-events.jsonl').append(Support.JSON.toJson(event).replaceAll('[\\r\\n]+','')+'\n','UTF-8')
        Automation.log('FRONTEND_RECOVERED '+caseId+'; previous failure evidence is preserved.')
        event
    }
}
