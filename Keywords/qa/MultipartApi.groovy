package qa
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.nio.charset.StandardCharsets

class MultipartApi {
    static Map send(String role,String path,Object payload=[:],Map options=[:]) {
        String boundary='qa-'+UUID.randomUUID().toString()
        ByteArrayOutputStream body=new ByteArrayOutputStream()
        def write={String text -> body.write(text.getBytes(StandardCharsets.UTF_8)) }
        if(options.includeRequest!=false) {
            write('--'+boundary+'\r\nContent-Disposition: form-data; name="request"\r\nContent-Type: application/json\r\n\r\n')
            write(options.rawRequest!=null ? options.rawRequest.toString() : Support.JSON.toJson(payload))
            write('\r\n')
        }
        List images=options.images!=null ? (List)options.images : ['licensePlateImage','vehicleImage','personImage']
        images.each { name ->
            write('--'+boundary+'\r\nContent-Disposition: form-data; name="'+name+'"; filename="qa-test.png"\r\nContent-Type: image/png\r\n\r\n')
            if(options.emptyImages!=true) {
                File sample=new File(Support.projectDir(),'Include/fixtures/qa-test.png')
                Support.check(sample.isFile(),'Missing synthetic QA image fixture.')
                body.write(sample.bytes)
            }
            write('\r\n')
        }
        write('--'+boundary+'--\r\n')
        def request=HttpRequest.newBuilder(URI.create(Support.api()+path)).timeout(Duration.ofSeconds(60))
            .header('Accept','application/json').header('Content-Type','multipart/form-data; boundary='+boundary)
        if(role!='anonymous') request.header('Authorization','Bearer '+Authentication.token(role))
        def response=Support.HTTP.send(request.POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        [status:response.statusCode(),body:Support.parse(response.body()),headers:response.headers().map(),path:path]
    }
}
