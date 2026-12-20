package qa

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Local DOCX export from actual verdicts. Never executes a TC or changes its verdict. */
class BugReport {
    static final String W='http://schemas.openxmlformats.org/wordprocessingml/2006/main'
    static final ZoneId ZONE=ZoneId.of('Asia/Ho_Chi_Minh')
    static final String PRODUCER='VehicleManagement BugReport v1'

    static Map settings() {
        File file=new File(Support.projectDir(),'Include/config/bug-report.json')
        file.isFile() ? Support.readJson(file) : [:]
    }
    static String reportStatus(Map result) {
        // Katalon may represent a blocked precondition as Failed + BLOCKED: message.
        if(result.observedStatus?.toString()?.toUpperCase(Locale.ROOT) in ['BLOCKED','SUSPENDED']) return 'Suspended'
        TemplateReport.status(result.status,result.detail ?: result.observedDetail)
    }
    static boolean isFailure(Map result) { reportStatus(result)=='Fail' }
    static boolean shouldExport(Map result) { reportStatus(result) in ['Fail','Not Executed','Suspended','Crashed'] }
    static String safe(Object text) {
        Support.redact(text==null ? '' : text.toString())
            .replaceAll(/(?i)(Bearer\s+)[A-Za-z0-9._~+\/=\-]+/,'$1[PROTECTED]')
            .replaceAll(/(?i)([?&](?:access_token|token|secret|password|accessKey)=)[^&\s]+/,'$1[PROTECTED]')
            .replaceAll(/[\x00-\x08\x0B\x0C\x0E-\x1F]/,'')
    }
    static String shortText(Object value,int maximum=340) {
        String text=safe(value).replaceAll(/\s+/,' ').trim()
        text.size()>maximum ? text.take(maximum-3)+'...' : text
    }
    static String html(Object value) { safe(value).replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;') }
    static String relative(File base,File file) { base.canonicalFile.toPath().relativize(file.canonicalFile.toPath()).toString().replace('\\','/') }
    static File ownedFile(File folder,String path) {
        File file=new File(folder,path).canonicalFile
        Support.check(file.toPath().startsWith(folder.canonicalFile.toPath()) && file!=folder.canonicalFile,'Bug report path must stay inside its output folder.')
        file
    }
    static Document xml(byte[] bytes) {
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance()
        factory.namespaceAware=true
        factory.setFeature('http://apache.org/xml/features/disallow-doctype-decl',true)
        factory.setFeature('http://xml.org/sax/features/external-general-entities',false)
        factory.setFeature('http://xml.org/sax/features/external-parameter-entities',false)
        factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes))
    }
    static byte[] serialize(Document doc) {
        ByteArrayOutputStream out=new ByteArrayOutputStream()
        def transformer=TransformerFactory.newInstance().newTransformer()
        transformer.setOutputProperty('encoding','UTF-8')
        transformer.transform(new DOMSource(doc),new StreamResult(out));out.toByteArray()
    }
    static List<Element> descendants(Node node,String local) {
        def found=node instanceof Document ? node.getElementsByTagNameNS(W,local) : ((Element)node).getElementsByTagNameNS(W,local)
        (0..<found.length).collect { (Element)found.item(it) }
    }
    static void setParagraph(Element paragraph,String value) {
        List<Element> texts=descendants(paragraph,'t')
        if(texts.isEmpty()) {
            Element run=paragraph.ownerDocument.createElementNS(W,'w:r')
            Element text=paragraph.ownerDocument.createElementNS(W,'w:t');run.appendChild(text);paragraph.appendChild(run);texts=[text]
        }
        // Preserve source pPr and each run's rPr. Only editable text is replaced.
        texts.each { it.textContent='' }
        Element first=texts[0];Element run=(Element)first.parentNode
        String[] lines=value.split('\\n',-1)
        first.textContent=lines[0];first.setAttributeNS('http://www.w3.org/XML/1998/namespace','xml:space','preserve')
        for(int i=1;i<lines.length;i++) {
            run.appendChild(paragraph.ownerDocument.createElementNS(W,'w:br'))
            Element next=paragraph.ownerDocument.createElementNS(W,'w:t');next.textContent=lines[i];run.appendChild(next)
        }
    }
    static void writeDocx(File template,File target,Map<String,String> slots,List<String> steps) {
        Map<String,byte[]> entries=[:]
        new ZipInputStream(new FileInputStream(template)).withCloseable { ZipInputStream zip ->
            ZipEntry entry
            while((entry=zip.nextEntry)!=null) { if(!entry.directory) entries[entry.name]=zip.readAllBytes() }
        }
        entries.keySet().findAll { String name -> name ==~ /word\/footer\d+\.xml/ }.each { String name ->
            Document footer=xml(entries[name])
            descendants(footer,'p').each { Element paragraph ->
                String text=descendants(paragraph,'t').collect { it.textContent }.join('')
                if(text.toLowerCase(Locale.ROOT).contains('made by gary gaspar') || text.toLowerCase(Locale.ROOT).contains('getmarker.io')) setParagraph(paragraph,'')
            }
            entries[name]=serialize(footer)
        }
        Document doc=xml(entries['word/document.xml'])
        List<Element> paragraphs=descendants(doc,'p')
        Set<String> replaced=[] as Set
        paragraphs.each { Element p ->
            String text=descendants(p,'t').collect { it.textContent }.join('')
            if(text=='{{STEPS}}') {
                Support.check(!steps.isEmpty(),'Bug report needs reproducible steps.')
                steps.each { String step -> Element clone=(Element)p.cloneNode(true);setParagraph(clone,safe(step));p.parentNode.insertBefore(clone,p) }
                p.parentNode.removeChild(p);replaced.add('STEPS')
            } else {
                slots.each { String key,String value ->
                    if(text.contains('{{'+key+'}}')) { text=text.replace('{{'+key+'}}',safe(value));replaced.add(key) }
                }
                if(text!=descendants(p,'t').collect { it.textContent }.join('')) setParagraph(p,text)
            }
        }
        Support.check(replaced.containsAll(slots.keySet()+['STEPS']),'Bug template is missing required slots: '+((slots.keySet()+['STEPS'])-replaced))
        entries['word/document.xml']=serialize(doc)
        target.parentFile.mkdirs()
        File pending=new File(target.parentFile,target.name+'.tmp')
        try {
            new ZipOutputStream(new FileOutputStream(pending)).withCloseable { ZipOutputStream zip ->
                entries.each { String name,byte[] bytes -> zip.putNextEntry(new ZipEntry(name));zip.write(bytes);zip.closeEntry() }
            }
            Files.move(pending.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING)
        } finally { if(pending.exists()) pending.delete() }
    }
    static Map model(Map spec,Map result,Map config,String scope) {
        Map card=TemplateReport.card(result,spec,TemplateReport.settings())
        String id=result.id.toString()
        String bugId='BUG_'+id.tokenize('_').drop(1).take(3).join('_')
        String verdict=reportStatus(result)
        String detail=safe(result.detail ?: result.observedDetail ?: ('Bộ chạy ghi nhận '+verdict+' nhưng không có thông báo chi tiết.'))
        String keyLine=detail.readLines().find { it==~ /(?i).*expected (?:status code|HTTP).*actual.*|.*cleanup returned.*|.*Caused by:.*/ }
        String actual=shortText(result.observedDetail ?: keyLine ?: TemplateReport.failureSummary(detail),520)
        def http=detail =~ /(?i)expected (?:status code is '?|HTTP\s+)(\d{3})'?[^\r\n]*?actual (?:status code is '?|)(\d{3})/
        String mismatch=http.find() ? 'HTTP '+http.group(2)+' thay vì '+http.group(1) : ''
        String name=shortText(card.title,150)+' ['+verdict+']'+(mismatch ? ' - '+mismatch : '')
        Map captured=(Map)(result.lastRequest ?: [:])
        String endpoint=spec.path?.toString()
        String url
        if(result.cleanupFailures && actual.toLowerCase(Locale.ROOT).contains('cleanup')) url='API base: '+Support.api()+'; lỗi phát sinh khi dọn dữ liệu QA, xem log nguồn.'
        else if(captured.url) url=captured.url.toString()
        else if(endpoint) url=Support.api()+endpoint
        else if(spec.route) url=Support.web()+spec.route
        else url='API base: '+Support.api()+'; workflow nhiều request, URL lỗi cụ thể xem log nguồn.'
        String source=safe(result.sourceRun ?: result.junit ?: result.source ?: scope)
        List<String> steps=[]
        if(result.steps) steps.addAll(card.steps.collect { Map step -> step.details+' ['+step.status+']' })
        else if(verdict=='Not Executed') steps.add('TC chưa được thực thi; không có thao tác đã chạy để tái hiện từ lượt này.')
        else steps.addAll((List<String>)(spec.testSteps ?: []))
        if(steps.isEmpty()) steps.addAll(card.step.readLines().findAll { it }.collect { it.replaceFirst(/^\d+\.\s*/,'') })
        String replay='Để tái hiện bằng automation: chọn profile local, chạy đúng TC '+id+' trong Katalon Studio và xem assertion/cleanup tại điểm lỗi.'
        String summary='['+verdict+'] '+shortText(card.title,140)+'. Ghi nhận: '+actual
        String description='TC '+id+' ('+(spec.uc ?: result.uc)+', '+(spec.type ?: result.type)+') kết thúc '+verdict+'.\nVai trò: '+(spec.role ?: result.role ?: 'Chưa ghi nhận')+'.\nTiền điều kiện: '+card.prerequisites.join(' ')+'\n'+summary
        List<String> notes=['TC: '+id,'Script: '+(spec.testCaseId ?: result.testCaseId),'Nguồn thực thi: '+source,'Thời điểm thực thi: '+TemplateReport.testedDate(result.finishedAt)+' (Asia/Saigon).','Trạng thái TC: '+verdict+'. Báo cáo phản ánh kết quả thực thi; nguyên nhân gốc, Severity và người xử lý cần được triage.','Priority lấy từ TC: '+(spec.priority ?: 'Chưa khai báo')+'.','Chứng cứ chi tiết được lưu cùng báo cáo trong file .evidence.json; không tự suy diễn lỗi ở các bước chưa chạy.']
        notes.add(replay)
        if(spec.transport=='multipart') notes.add('Dùng multipart/form-data; tùy chọn: '+Support.JSON.toJson(TemplateReport.safeData(spec.multipart ?: [:])).replaceAll(/[\r\n]+/,' '))
        if(result.cleanupFailures) notes.add('Cleanup chưa thành công: '+safe(result.cleanupFailures.join('; ')))
        if(verdict=='Suspended') notes.add('TC bị chặn bởi tiền điều kiện; chưa kết luận đây là lỗi chức năng ứng dụng.')
        if(verdict=='Not Executed') notes.add('TC chưa được thực thi hoặc bị bỏ qua; không gán kết quả kiểm tra cho thao tác chưa chạy.')
        if(verdict=='Crashed') notes.add('Tiến trình hoặc thao tác phát sinh exception; cần phân biệt lỗi hạ tầng và lỗi ứng dụng khi triage.')
        if(!result.steps) notes.add('Nguồn lịch sử không có trace từng step; mô tả bước là kế hoạch, không phải bằng chứng từng bước đã chạy.')
        Map failedStep=result.steps ? card.steps.find { Map step -> step.status!='Pass' } : null
        if(failedStep) {
            actual='Step '+failedStep.number+': '+failedStep.actual
            notes.add('Step dừng ('+failedStep.status+'): '+failedStep.number+'. '+failedStep.details)
        }
        String expected=failedStep ? failedStep.expected : card.expected
        if(mismatch) expected+='\nTại điểm kiểm tra thất bại: HTTP '+http.group(1)+'.'
        if(result.cleanupFailures) expected+='\nCleanup hoàn tất và xác nhận tài nguyên QA đã về trạng thái yêu cầu, không còn lỗi dọn dữ liệu.'
        Map slots=[BUG_ID:bugId,STATUS:verdict,NAME:name,REPORTER:safe(config.reporter ?: 'Katalon Studio'),SUBMIT_DATE:TemplateReport.testedDate(result.finishedAt),SUMMARY:summary,URL:safe(url),
            SCREENSHOT:spec.type=='API' ? 'N/A (TC API). Xem log và file .evidence.json đi kèm.' : 'Ảnh lỗi của lượt chạy (nếu có) được ghi trong .evidence.json; không dùng ảnh cũ.',
            PLATFORM:spec.type=='API' ? 'Web API / Katalon Studio' : 'Web / Katalon Studio',OS:safe(result.environment?.os ?: 'Không ghi nhận trong kết quả nguồn'),BROWSER:spec.type=='API' ? 'N/A (API)' : safe(result.environment?.browser ?: 'Xem cấu hình lượt chạy nguồn'),
            SEVERITY:safe(spec.bugSeverity ?: config.defaultSeverity ?: 'Chưa đánh giá'),ASSIGNED_TO:safe(spec.bugAssignedTo ?: config.assignedTo ?: 'Chưa phân công'),PRIORITY:safe(spec.priority ?: 'Chưa khai báo'),
            DESCRIPTION:description,EXPECTED:expected,ACTUAL:actual,NOTES:notes.join('\n')]
        [bugId:bugId,status:verdict,slots:slots,steps:steps,detail:detail,source:source]
    }
    static synchronized Map exportResults(String scope,List<Map> results,File folder) {
        Map config=settings()
        if(config.enabled==false) return [disabled:true,count:0]
        Map<String,Map> definitions=Automation.cases().collectEntries { [(it.id.toString()):it] }
        File index=new File(folder,'index.json')
        Map previous=index.isFile() ? Support.readJson(index) : [:]
        Support.check(!previous || previous.producer==PRODUCER,'Refusing to overwrite an unmanaged bug report index.')
        Map<String,Map> reports=((List<Map>)(previous.reports ?: [])).collectEntries { [(it.testCaseId.toString()):it] }
        List<Map> selected=results.findAll { shouldExport(it) }
        if(selected.isEmpty() && reports.isEmpty()) return [count:0,files:[],statusCounts:[:]]
        File template=new File(Support.projectDir(),config.template?.toString() ?: 'Include/templates/BugReportTemplate.docx')
        if(selected) Support.check(template.isFile(),'Bug report template not found: '+template.path)
        results.each { Map result ->
            String id=(result.id ?: result.testCaseId?.toString()?.tokenize('/')?.last())?.toString()
            Support.check(id==~ /TC_UC\d{2}_(?:UI|API)_\d{3}_[A-Za-z0-9_]+/,'Invalid bug report TC ID.')
            Map spec=definitions[id] ?: [:]
            String uc=spec.uc?.toString() ?: id.tokenize('_')[1]
            Map prior=reports.remove(id)
            if(!shouldExport(result)) {
                if(prior) ([prior.docx,prior.evidence]+(prior.assets ?: [])).each { Object name -> File stale=ownedFile(folder,name.toString());if(stale.exists()) Support.check(stale.delete(),'Cannot remove stale report for resolved TC '+id) }
                return
            }
            Map item=model(spec,result+[id:id],config,scope)
            String stem=uc+'/'+item.bugId
            File docx=ownedFile(folder,stem+'.docx'),evidence=ownedFile(folder,stem+'.evidence.json')
            List<String> assets=[]
            // Only copy screenshots explicitly recorded by this TC attempt. Never scan for an old screenshot.
            if(spec.type=='UI') ((List)(result.screenshots ?: [])).eachWithIndex { Object path,int number ->
                File image=new File(Support.projectDir(),path.toString()).canonicalFile
                File allowed=new File(Support.projectDir(),'.local/screenshots').canonicalFile
                if(image.isFile() && image.toPath().startsWith(allowed.toPath()) && image.name.startsWith(id+'-') && image.name.endsWith('.png')) {
                    String asset=stem+'.screenshot-'+(number+1)+'.png'
                    File target=ownedFile(folder,asset);target.parentFile.mkdirs()
                    Files.copy(image.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);assets.add(asset)
                }
            }
            if(assets) item.slots.SCREENSHOT=assets.collect { 'File đính kèm: '+new File(it).name }.join('\n')
            if(prior) ((List)(prior.assets ?: [])).findAll { !assets.contains(it) }.each { Object old -> File stale=ownedFile(folder,old.toString());if(stale.exists()) Support.check(stale.delete(),'Cannot replace stale screenshot.') }
            writeDocx(template,docx,(Map<String,String>)item.slots,(List<String>)item.steps)
            Map safeResult=[:]
            ['id','testCaseId','uc','type','role','status','observedStatus','finishedAt','durationMs','source','sourceRun','junit','cleanupFailures','lastRequest','lastResponse','environment','screenshots'].each { String key -> if(result.containsKey(key)) safeResult[key]=result[key] }
            Map proof=[producer:PRODUCER,bugId:item.bugId,status:item.status,testCaseId:id,scope:safe(scope),source:item.source,generatedAt:Instant.now().toString(),result:TemplateReport.safeData(safeResult),
                detail:item.detail,stepResults:result.steps ?: [],steps:item.steps.collect { safe(it) },expected:item.slots.EXPECTED,actual:item.slots.ACTUAL,screenshotAttachments:assets,
                definition:TemplateReport.safeData(spec.findAll { k,v -> k in ['method','path','route','payload','multipart','testSteps','expected','expectedResults','preconditions','priority','sourceRefs'] })]
            evidence.setText(safe(Support.JSON.toJson(proof)),'UTF-8')
            reports[id]=[bugId:item.bugId,testCaseId:id,uc:uc,status:item.status,finishedAt:result.finishedAt,source:item.source,docx:stem+'.docx',evidence:stem+'.evidence.json',assets:assets]
        }
        folder.mkdirs()
        List<Map> ordered=reports.values().sort { it.testCaseId }
        Map manifest=[producer:PRODUCER,scope:safe(scope),generatedAt:Instant.now().toString(),selection:'Fail, Not Executed, Suspended and Crashed; excludes Pass; preserves source verdict and normalized report status',count:ordered.size(),statusCounts:ordered.countBy { it.status },reports:ordered]
        File temporary=new File(folder,'index.json.tmp')
        temporary.setText(Support.JSON.toJson(manifest),'UTF-8')
        Files.move(temporary.toPath(),index.toPath(),StandardCopyOption.REPLACE_EXISTING)
        String rows=ordered.collect { Map row -> '<tr><td>'+html(row.uc)+'</td><td><a href="'+html(row.docx)+'">'+html(row.bugId)+'</a></td><td>'+html(row.status)+'</td><td>'+html(row.testCaseId)+'</td><td><a href="'+html(row.evidence)+'">Chứng cứ</a></td></tr>' }.join('\n')
        new File(folder,'index.html').setText('<!doctype html><html lang="vi"><meta charset="utf-8"><title>Bug reports</title><style>body{font:15px Arial;margin:32px;color:#17233e}table{border-collapse:collapse;width:100%}td,th{border:1px solid #ccd5df;padding:10px;text-align:left}th{background:#eef2f6}a{color:#0756d8}</style><h1>Bug reports ('+ordered.size()+')</h1><p>Mỗi TC Fail, Not Executed, Suspended hoặc Crashed có một file Word với đúng trạng thái nguồn. Pass không tạo báo cáo.</p><table><tr><th>UC</th><th>Báo cáo Word</th><th>Trạng thái TC</th><th>Test case</th><th>Chứng cứ</th></tr>'+rows+'</table></html>','UTF-8')
        [count:ordered.size(),statusCounts:manifest.statusCounts,index:index.absolutePath,files:ordered.collect { ownedFile(folder,it.docx.toString()).absolutePath }]
    }
}
