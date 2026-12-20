package qa

import com.kms.katalon.core.annotation.Keyword
import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.pdf.BaseFont
import com.lowagie.text.pdf.ColumnText
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPageEventHelper
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import java.awt.Color
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory

/** Exports actual run results into the supplied testcase-card report structure. */
class TemplateReport {
    static final String ACCEPTANCE_SUITE = 'Test Suites/TheoKeHoach/Smoke/TS_KHKT_96AC_TongHop'
    static final List<String> HEADERS = ['Test Case ID', 'Test Case Description', 'Created By', 'Reviewed By',
        'Version', "Tester's Name", 'Date Tested', 'Test Case (Pass/Fail/Not Executed/Suspended/Crashed)',
        'Prerequisites:', 'Test Data', 'Step #', 'Step Details', 'Expected Results', 'Actual Results',
        'Pass / Fail / Not executed / Suspended/Crashed']
    static final ZoneId ZONE = ZoneId.of('Asia/Ho_Chi_Minh')
    static final Color LABEL = new Color(232,239,248)
    static final Color ACTUAL = new Color(246,248,251)
    static final Color BORDER = new Color(157,170,188)
    static final Color NAVY = new Color(33,58,91)

    static Map settings() {
        File file = new File(Support.projectDir(),'Include/config/report-template.json')
        file.exists() ? Support.readJson(file) : [enabled:true,testerName:'Katalon Studio',version:'1.0']
    }
    @Keyword
    Map exportLatestSuite() {
        File reports = new File(Support.projectDir(),'Reports')
        List<File> candidates=[]
        reports.eachFileRecurse { File file -> if(file.name == 'JUnit_Report.xml') candidates.add(file) }
        Support.check(!candidates.isEmpty(),'No Katalon suite report found. Run a Test Suite first.')
        File latest=candidates.max { it.lastModified() }
        exportJUnit(latest,new File(latest.parentFile,'TemplateReport'))
    }
    static Map exportJUnit(File junit, File output) {
        def factory=DocumentBuilderFactory.newInstance()
        factory.setFeature('http://apache.org/xml/features/disallow-doctype-decl',true)
        factory.setFeature('http://xml.org/sax/features/external-general-entities',false)
        factory.setFeature('http://xml.org/sax/features/external-parameter-entities',false)
        factory.setXIncludeAware(false)
        factory.setExpandEntityReferences(false)
        def xml=factory.newDocumentBuilder().parse(junit)
        def suites=xml.getElementsByTagName('testsuite')
        String suiteId=suites.length ? suites.item(0).getAttribute('id') : xml.documentElement.getAttribute('name')
        String timestamp=suites.length ? suites.item(0).getAttribute('timestamp') : ''
        if(!timestamp) timestamp=Instant.ofEpochMilli(junit.lastModified()).toString()
        List<Map> results=[]
        def cases=xml.getElementsByTagName('testcase')
        for(int i=0;i<cases.length;i++) {
            def tc=cases.item(i)
            String casePath=tc.getAttribute('name')
            String status=tc.getAttribute('status')
            def failures=tc.getElementsByTagName('failure')
            def errors=tc.getElementsByTagName('error')
            def skipped=tc.getElementsByTagName('skipped')
            if(!status) status=failures.length ? 'FAILED' : errors.length ? 'ERROR' : skipped.length ? 'SKIPPED' : 'PASSED'
            String message=failures.length ? failures.item(0).getAttribute('message') : errors.length ? errors.item(0).getAttribute('message') : ''
            results.add([id:casePath.tokenize('/').last(),testCaseId:casePath,status:status,
                detail:Support.redact(message),finishedAt:timestamp,
                durationMs:new BigDecimal(tc.getAttribute('time') ?: '0').multiply(1000).longValue(),
                source:'Katalon JUnit_Report.xml'])
        }
        // Only the sidecar beside this exact Katalon run may supply real step results.
        File sidecar=new File(junit.parentFile,'TemplateReport/execution-results.json')
        if(sidecar.isFile()) {
            attachStepEvidence(results,Support.readJson(sidecar))
        }
        // Include planned cases omitted by an aborted execution as Not Executed.
        File entity=new File(Support.projectDir(),suiteId+'.ts')
        if(entity.isFile()) {
            def planned=factory.newDocumentBuilder().parse(entity).getElementsByTagName('testCaseLink')
            Set<String> observed=results.collect { it.testCaseId } as Set
            for(int i=0;i<planned.length;i++) {
                def link=planned.item(i)
                def enabled=link.getElementsByTagName('isRun')
                if(enabled.length && enabled.item(0).textContent.trim().equalsIgnoreCase('false')) continue
                def paths=link.getElementsByTagName('testCaseId')
                if(!paths.length) continue
                String casePath=paths.item(0).textContent.trim()
                if(!observed.contains(casePath)) results.add([id:casePath.tokenize('/').last(),testCaseId:casePath,
                    status:'NOT_EXECUTED',detail:'Katalon không ghi nhận thực thi TC này trong lượt chạy.',
                    finishedAt:timestamp,durationMs:0,source:'Katalon suite plan'])
            }
        }
        exportResults(suiteId,results,output)
    }
    static void attachStepEvidence(List<Map> results,Map evidence) {
        Map capturedByPath=((List<Map>)(evidence.cases ?: [])).groupBy { Map row -> row.testCaseId }
        Map<String,Integer> occurrence=[:]
        results.each { Map result ->
            int index=occurrence[result.testCaseId] ?: 0
            occurrence[result.testCaseId]=index+1
            List<Map> matches=(List<Map>)(capturedByPath[result.testCaseId] ?: [])
            Map captured=index<matches.size() ? matches[index] : null
            if(captured && (status(captured.status)==status(result.status) || (status(captured.status)=='Suspended' && status(result.status)=='Fail'))) {
                result.steps=captured.steps ?: []
                result.detail=result.detail ?: captured.detail
                result.observedDetail=captured.observedDetail
                result.observedStatus=captured.observedStatus
            }
        }
    }
    static Map exportResults(String suiteId,List<Map> results,File output,boolean classify=true) {
        Map config=settings()
        if(config.enabled == false) return [disabled:true]
        Support.check(!results.isEmpty(),'No test results or planned cases are available to export.')
        Map<String,Map> definitions=Automation.cases().collectEntries { [(it.id.toString()):it] }
        List<Map> cards=results.collect { result -> card(result,definitions[result.id.toString()] ?: [:],config) }
        Map<String,Integer> occurrences=[:]
        cards.each { item ->
            String base=item.fileStem
            int count=(occurrences[base] ?: 0)+1
            occurrences[base]=count
            if(count>1) item.fileStem=base+'_'+count
        }
        output.mkdirs()
        new File(output,'execution-results.json').setText(Support.JSON.toJson([suiteId:suiteId,cases:results]),'UTF-8')
        File perCase=new File(output,'csv');perCase.mkdirs()
        File diagnostics=new File(output,'details')
        File summary=new File(output,'TestCases.csv')
        List<List> flat=[HEADERS]
        cards.each { item ->
            if(item.fullDetail) {
                diagnostics.mkdirs()
                item.detailFile='details/'+item.fileStem+'.txt'
                new File(output,item.detailFile).setText(item.fullDetail,'UTF-8')
                item.actual+='\nLog đầy đủ: '+item.detailFile
                item.steps.findAll { Map row -> row.status in ['Fail','Suspended','Crashed'] }.each { Map row -> row.actual+='\nLog đầy đủ: '+item.detailFile }
            }
            item.steps.each { Map row ->
                flat.add([item.id,item.title,item.createdBy,item.reviewedBy,item.version,item.tester,item.date,item.status,
                    item.prerequisites.join('\n'),item.data.join('\n'),row.number,row.details,row.expected,row.actual,row.status])
            }
            writeCsv(new File(perCase,item.fileStem+'.csv'),grid(item))
        }
        writeCsv(summary,flat)
        List<Map> coverage=suiteId == ACCEPTANCE_SUITE ? acceptanceCoverage(results) : []
        File pdf=new File(output,'TestCases.pdf')
        writePdf(pdf,suiteId,cards,config,coverage)
        Map manifest=[suiteId:suiteId,generatedAt:Instant.now().toString(),timezone:'Asia/Saigon',
            source:System.getProperty('qa.executionSource','Katalon Studio execution results'),testCases:cards.size(),
            statusCounts:cards.countBy { it.status },
            useCases:results.groupBy { it.uc ?: (it.id.toString() =~ /TC_(UC\d{2})_/)[0][1] }.collectEntries { uc,rows -> [(uc):rows.size()] },
            granularity:'One concrete action per row; end report at first non-Pass. Continue other TCs; retain full evidence separately.',
            stepStatusCounts:cards.collectMany { it.steps }.countBy { it.status },
            files:[csv:summary.name,pdf:pdf.name,perCaseCsv:'csv/'],
            cases:cards.collect { [id:it.id,status:it.status,csv:'csv/'+it.fileStem+'.csv',detail:it.detailFile,steps:it.steps] }]
        if(coverage) manifest.acceptanceCriteria=coverage
        new File(output,'manifest.json').setText(Support.JSON.toJson(manifest),'UTF-8')
        Map byUseCase=[:]
        if(classify) {
            results.groupBy { it.uc ?: (it.id.toString() =~ /TC_(UC\d{2})_/)[0][1] }.each { uc,rows ->
                File ucFolder=new File(output,'ByUseCase/'+uc)
                Map exported=exportResults(suiteId+' / '+uc,(List<Map>)rows,ucFolder,false)
                byUseCase[uc]=exported.pdf
                File stable=new File(Support.projectDir(),'Reports/Latest_ByUseCase/'+uc);stable.mkdirs()
                ['TestCases.pdf','TestCases.csv','manifest.json'].each { filename ->
                    try { Files.copy(new File(ucFolder,filename).toPath(),new File(stable,filename).toPath(),StandardCopyOption.REPLACE_EXISTING) }
                    catch(Exception ignored) { Automation.log('Cannot update open per-UC report: '+uc+'/'+filename) }
                }
                ['csv','details'].each { folderName ->
                    File sourceFolder=new File(ucFolder,folderName)
                    if(sourceFolder.isDirectory()) sourceFolder.eachFileRecurse { File source ->
                        if(source.isFile()) {
                            String relative=sourceFolder.toPath().relativize(source.toPath()).toString()
                            File target=new File(stable,folderName+'/'+relative);target.parentFile.mkdirs()
                            try { Files.copy(source.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING) }
                            catch(Exception ignored) { Automation.log('Cannot update open report detail: '+uc+'/'+folderName+'/'+relative) }
                        }
                    }
                }
            }
        }
        Map latest=classify ? publishLatest(summary,pdf,output,manifest) : [:]
        // Per-case bug documents are independent of the CSV/PDF testcase layout.
        if(classify) BugReport.exportResults(suiteId,results,new File(output,'BugReports'))
        [csv:summary.absolutePath,pdf:pdf.absolutePath,perCaseCsv:perCase.absolutePath,
            count:cards.size(),statusCounts:manifest.statusCounts,byUseCase:byUseCase]+latest
    }
    static Map publishLatest(File csv,File pdf,File archive,Map manifest) {
        File reports=new File(Support.projectDir(),'Reports')
        reports.mkdirs()
        Map paths=[:]
        try {
            File latestPdf=new File(reports,'Latest_TemplateReport.pdf')
            File latestCsv=new File(reports,'Latest_TemplateReport.csv')
            Files.copy(pdf.toPath(),latestPdf.toPath(),StandardCopyOption.REPLACE_EXISTING)
            Files.copy(csv.toPath(),latestCsv.toPath(),StandardCopyOption.REPLACE_EXISTING)
            new File(reports,'Latest_TemplateReport.json').setText(Support.JSON.toJson([
                suiteId:manifest.suiteId,generatedAt:manifest.generatedAt,testCases:manifest.testCases,
                statusCounts:manifest.statusCounts,source:manifest.source,useCases:manifest.useCases,archive:archive.absolutePath,
                pdf:latestPdf.name,csv:latestCsv.name]),'UTF-8')
            paths.latestPdf=latestPdf.absolutePath
            paths.latestCsv=latestCsv.absolutePath
        } catch(Exception ignored) {
            Automation.log('Template report saved in '+archive.absolutePath+
                '; latest-copy update failed. Close any open Latest_TemplateReport files and export again.')
        }
        paths
    }
    static String clean(Object value) { Support.redact(value == null ? '' : value.toString()) }
    static String failureSummary(Object value) {
        List<String> lines=clean(value).readLines().collect { it.trim() }.findAll { it }
        String selected=lines.find { it.contains('BLOCKED:') } ?:
            lines.find { it.contains('expected HTTP') || it.contains('Expected status code') } ?:
            lines.find { it.contains('AssertionError:') } ?:
            lines.find { it.startsWith('Caused by:') } ?:
            lines.find { !it.startsWith('at ') && it!='Reason:' } ?: ''
        if(selected.contains('BLOCKED:')) selected=selected.substring(selected.indexOf('BLOCKED:')+'BLOCKED:'.length()).trim()
        selected=selected.replaceFirst(/^Caused by:\s*/, '').replaceFirst(/^[\w.$]+(?:Exception|Error):\s*/, '')
        if(selected.startsWith('TC_') && selected.contains('|')) selected=selected.substring(selected.indexOf('|')+1).trim()
        selected=selected.replaceAll(/\s+/,' ')
        selected.size()>420 ? selected.take(417)+'...' : selected
    }
    static Object safeData(Object value,String key='') {
        if(key.toLowerCase(Locale.ROOT) ==~ /.*(password|token|secret|authorization).*/) return '[PROTECTED]'
        if(value instanceof Map) return value.collectEntries { k,v -> [(k):safeData(v,k.toString())] }
        if(value instanceof List) return value.collect { safeData(it,key) }
        value instanceof String ? clean(value) : value
    }
    static String status(Object value,Object detail='') {
        if(detail?.toString()?.contains('BLOCKED:') || value?.toString()?.toUpperCase(Locale.ROOT)=='BLOCKED') return 'Suspended'
        switch(value?.toString()?.toUpperCase(Locale.ROOT)) {
            case 'PASSED':case 'PASS':return 'Pass'
            case 'FAILED':case 'FAIL':return 'Fail'
            case 'ERROR':case 'CRASHED':return 'Crashed'
            case 'SUSPENDED':return 'Suspended'
            default:return 'Not Executed'
        }
    }
    static String testedDate(Object value) {
        try { DateTimeFormatter.ofPattern('dd/MM/yyyy HH:mm:ss').withZone(ZONE).format(Instant.parse(value.toString())) }
        catch(Exception ignored) { 'Chưa ghi nhận' }
    }
    static Map card(Map result,Map spec,Map config) {
        String id=result.id.toString()
        String verdict=status(result.status,result.detail)
        String route=spec.route?.toString()
        List<String> prerequisites=['Môi trường local và các dịch vụ cần cho TC đang hoạt động.']
        prerequisites.add(spec.role && spec.role!='anonymous' ? 'Tài khoản kiểm thử có vai trò '+spec.role+' và đáp ứng tiền điều kiện nghiệp vụ.' : 'Người dùng chưa đăng nhập hoặc request không có thông tin xác thực theo kịch bản.')
        if(route) prerequisites.add('Mở trang '+route+'.')
        if(spec.kind=='workflow') prerequisites.add('Dữ liệu QA độc lập; chuẩn bị và dọn dẹp theo workflow '+spec.workflow+'.')
        if(spec.preconditions) prerequisites=(List<String>)spec.preconditions
        List<String> data=[]
        if(spec.method) data.add(spec.method+' '+spec.path)
        if(route) data.add('Route: '+route)
        if(spec.fill) data.addAll(((Map)safeData(spec.fill)).collect { k,v -> k+': '+v })
        if(spec.payload != null) data.add('Request: '+Support.JSON.toJson(safeData(spec.payload)).replaceAll('[\\r\\n]+',' '))
        if(spec.selectors) data.add('CSS selectors: '+spec.selectors.join(', '))
        if(spec.role) data.add('Vai trò: '+spec.role)
        if(data.isEmpty()) data.add('Theo định nghĩa TC; không ghi thông tin xác thực trong báo cáo.')
        String steps
        if(spec.kind=='uiForm') steps='Mở '+route+'; nhập dữ liệu theo Test Data; '+(spec.acceptTerms==true ? 'đồng ý điều khoản; ' : '')+'nhấn submit và kiểm tra thông báo.'
        else if(spec.kind=='uiPage') steps='Mở '+route+'; kiểm tra nội dung và các phần tử hiển thị.'
        else if(spec.kind=='uiLogin') steps='Mở /login; đăng nhập qua Keycloak bằng vai trò '+spec.role+'; kiểm tra portal và phiên xác thực.'
        else if(spec.kind=='uiInvalidLogin') steps='Mở /login; nhập thông tin không hợp lệ; gửi yêu cầu và kiểm tra lỗi xác thực.'
        else if(spec.kind=='uiProtected') steps='Truy cập '+spec.route+' khi chưa đăng nhập; kiểm tra chuyển hướng đến Keycloak.'
        else if(spec.kind=='api') steps='Gửi '+spec.method+' '+spec.path+'; kiểm tra HTTP status và các điều kiện response.'
        else if(spec.kind=='workflow') steps='Thực hiện workflow '+spec.workflow+': chuẩn bị dữ liệu QA, thực hiện nghiệp vụ, đọc lại trạng thái và dọn dữ liệu.'
        else steps='Thực hiện test case '+id+'.'
        List<String> expectations=[]
        if(spec.expected) {
            expectations.add('HTTP '+((Number)spec.expected.status).intValue())
            if(spec.expected.shape) expectations.add('data: '+spec.expected.shape)
            if(spec.expected.empty==true) expectations.add('Danh sách dữ liệu rỗng.')
            if(spec.expected.fields) expectations.add('Các giá trị: '+Support.JSON.toJson(safeData(spec.expected.fields)).replaceAll('[\\r\\n]+',' '))
            if(spec.expected.required) expectations.add('Có các trường: '+spec.expected.required.join(', '))
            if(spec.expected.every) expectations.add('Từng bản ghi đáp ứng: '+Support.JSON.toJson(safeData(spec.expected.every)).replaceAll('[\\r\\n]+',' '))
        }
        if(spec.texts) expectations.addAll(spec.texts.collect { 'Hiển thị: '+it })
        if(spec.selectors) expectations.add('Các phần tử xuất hiện: '+spec.selectors.join(', '))
        if(spec.kind=='uiLogin') expectations.add('Đúng vai trò, accessState ACTIVE, vào portal phù hợp.')
        if(spec.kind=='uiInvalidLogin') expectations.add('Hiển thị lỗi; không tạo phiên đăng nhập ứng dụng.')
        if(spec.kind=='uiProtected') expectations.add('Chuyển đến trang đăng nhập của Keycloak.')
        if(spec.testSteps) steps=spec.testSteps.withIndex().collect { text,index -> (index+1)+'. '+text }.join('\n')
        if(spec.expectedResults) expectations=(List<String>)spec.expectedResults
        if(expectations.isEmpty()) expectations.add(spec.title ?: 'Đạt các điều kiện kiểm tra trong TC.')
        String actual=verdict=='Pass' ? 'Như mong đợi' : (failureSummary(result.detail) ?: 'Chưa ghi nhận nguyên nhân.')
        [id:id,title:clean(spec.title ?: result.title ?: id),createdBy:clean(config.createdBy) ?: 'Chưa khai báo',
            reviewedBy:clean(config.reviewedBy) ?: 'Chưa khai báo',version:clean(config.version ?: '1.0'),
            tester:clean(config.testerName ?: 'Katalon Studio'),date:testedDate(result.finishedAt),status:verdict,
            prerequisites:prerequisites.collect { clean(it) },data:data.collect { clean(it) },
            step:clean(steps),expected:clean(expectations.join('\n')),actual:actual,
            steps:scenarioRows(result,spec,steps,expectations.join('\n'),verdict,actual),
            fullDetail:verdict=='Pass' ? '' : clean(result.detail),
            fileStem:id.tokenize('_').take(4).join('_').replaceAll('[^A-Za-z0-9_-]','_')]
    }
    static List<Map> scenarioRows(Map result,Map spec,String details,String expected,String verdict,String actual) {
        if(result.steps instanceof List && !result.steps.isEmpty()) {
            List<Map> visible=[]
            for(Map row in (List<Map>)result.steps) {
                String outcome=status(row.status,row.actual)
                visible.add([number:row.number,plannedNumber:row.plannedNumber,details:clean(row.details),expected:clean(row.expected),status:outcome,
                    actual:outcome=='Pass' ? 'Như mong đợi' : outcome=='Not Executed' ? clean(row.actual ?: 'Chưa thực hiện.') : (failureSummary(row.actual) ?: 'Chưa ghi nhận nguyên nhân.'),
                    durationMs:row.durationMs])
                if(outcome!='Pass') break
            }
            return visible
        }
        // Legacy runs contain only a TC verdict. Preserve that evidence, never fabricate step outcomes.
        [[number:1,details:clean(details),expected:clean(expected),status:verdict,actual:actual]]
    }
    static List<List> grid(Map item) {
        List<List> rows=(0..<(17+item.steps.size())).collect { (0..<11).collect { '' } }
        def put={int row,int col,Object value -> rows[row-1][col-1]=value}
        put(1,1,'Test Case ID');put(1,3,item.id);put(1,4,'Test Case Description');put(1,6,item.title)
        put(2,1,'Created By');put(2,3,item.createdBy);put(2,4,'Reviewed By');put(2,6,item.reviewedBy);put(2,8,'Version');put(2,10,item.version)
        put(4,1,'QA Tester’s Log')
        put(6,1,"Tester's Name");put(6,3,item.tester);put(6,4,'Date Tested');put(6,6,item.date);put(6,8,HEADERS[7]);put(6,10,item.status)
        put(8,1,'S #');put(8,2,'Prerequisites:');put(8,6,'S #');put(8,7,'Test Data')
        (0..<4).each { i ->
            put(9+i,1,i+1);put(9+i,6,i+1)
            put(9+i,2,i<3 ? (i<item.prerequisites.size() ? item.prerequisites[i] : '') : item.prerequisites.drop(3).join('\n'))
            put(9+i,7,i<3 ? (i<item.data.size() ? item.data[i] : '') : item.data.drop(3).join('\n'))
        }
        put(14,1,'Test Scenario');put(16,1,'Step #');put(16,2,'Step Details');put(16,4,'Expected Results');put(16,6,'Actual Results');put(16,9,HEADERS[14])
        (0..<item.steps.size()).each { int index ->
            put(18+index,1,index+1)
            if(index<item.steps.size()) {
                Map step=item.steps[index]
                put(18+index,2,step.details);put(18+index,4,step.expected);put(18+index,6,step.actual);put(18+index,9,step.status)
            }
        }
        rows
    }
    static void writeCsv(File file,List<List> rows) {
        String text='\uFEFF'+rows.collect { row -> row.collect { value ->
            String cell=value==null ? '' : value.toString()
            if(cell.startsWith('=') || cell.startsWith('+') || cell.startsWith('@')) cell="'"+cell
            '"'+cell.replace('"','""')+'"'
        }.join(',') }.join('\r\n')+'\r\n'
        file.setText(text,'UTF-8')
    }
    static PdfPCell cell(String text,Font font,Color fill=null,int span=1) {
        PdfPCell value=new PdfPCell(new Phrase(text ?: '',font))
        value.setColspan(span);value.setPadding(5f);value.setLeading(0f,1.2f)
        value.setVerticalAlignment(Element.ALIGN_MIDDLE);value.setBorderColor(BORDER);value.setBorderWidth(0.5f)
        if(fill!=null) value.setBackgroundColor(fill)
        value
    }
    static PdfPTable table(int columns) {
        PdfPTable table=new PdfPTable(columns)
        table.setWidthPercentage(100f);table.setSpacingAfter(9f);table.setSplitLate(false)
        table
    }
    static void section(Document document,String title,Font bold) {
        PdfPTable heading=table(1);heading.setSpacingBefore(4f);heading.setSpacingAfter(5f)
        Font white=new Font(bold);white.setColor(Color.WHITE)
        heading.addCell(cell(title,white,NAVY));document.add(heading)
    }
    static PdfPCell verdictCell(String verdict,Font font,int span=1) {
        Map<String,List<Color>> palette=[
            'Pass':[new Color(229,244,235),new Color(29,103,61)],
            'Fail':[new Color(253,232,232),new Color(153,39,39)],
            'Suspended':[new Color(255,244,220),new Color(128,91,20)],
            'Crashed':[new Color(246,231,241),new Color(110,41,84)],
            'Not Executed':[new Color(237,240,244),new Color(83,97,116)]]
        List<Color> colors=palette[verdict] ?: palette['Not Executed']
        Font highlighted=new Font(font);highlighted.setColor(colors[1])
        cell(verdict,highlighted,colors[0],span)
    }
    static String pdfData(Object value) {
        String text=value==null ? '' : value.toString()
        // Keep boundary-test payloads from pushing the scenario onto another page.
        // CSV cards and the per-UC JSON retain the complete test data.
        text.size()>600 ? text.take(600)+'… [PDF rút gọn; đầy đủ '+text.size()+' ký tự trong Test Data CSV/JSON TC.]' : text
    }
    static List<Map> acceptanceCoverage(List<Map> results) {
        Map<String,Map> observed=results.collectEntries { result -> [(result.id.toString()):result] }
        File matrix=new File(Support.projectDir(),'Include/traceability/acceptance-criteria.json')
        List criteria=Support.readJson(matrix).criteria
        return criteria.collect { row ->
            List cases=row.cases.collect { id ->
                Map result=observed[id] ?: [:]
                String verdict=status(result.status,result.detail)
                int executedSteps=(result.steps ?: []).count { step ->
                    status(step.status,step.actual) in ['Pass','Fail','Crashed']
                }
                [id:id,verdict:verdict,executedSteps:executedSteps,resultPresent:!result.isEmpty()]
            }
            boolean complete=cases.every { it.executedSteps > 0 && it.verdict in ['Pass','Fail','Crashed'] }
            boolean passing=complete && cases.every { it.verdict == 'Pass' }
            [ac:row.ac,expected:row.expected,cases:cases,complete:complete,passing:passing]
        }
    }

    static void writeAcceptanceIndex(Document document,List<Map> coverage,Font normal,Font strong) {
        section(document,'Truy vết kết quả kiểm thử theo tiêu chí chấp nhận',strong)
        int completed=coverage.count { it.complete }
        int passed=coverage.count { it.passing }
        int testCount=coverage.collectMany { row -> row.cases.collect { it.id } }.toSet().size()
        Paragraph summary=new Paragraph(
            "Tiêu chí có kết quả thực thi: ${completed}/${coverage.size()}. Tiêu chí có tất cả ca Pass: ${passed}/${coverage.size()}. " +
            "Tổng số test case API và WebUI: ${testCount}. Báo cáo sử dụng kết quả của cùng một lượt chạy Katalon.",normal)
        summary.setSpacingAfter(8f)
        document.add(summary)
        PdfPTable index=table(4)
        index.setWidths([11f,29f,47f,13f] as float[])
        ['Tiêu chí','Kết quả mong đợi','Test case và kết quả','Đối chiếu'].each { title ->
            index.addCell(cell(title,strong,LABEL))
        }
        index.setHeaderRows(1)
        coverage.each { Map row ->
            index.addCell(cell(row.ac.toString(),strong))
            index.addCell(cell(row.expected?.toString() ?: '',normal))
            index.addCell(cell(row.cases.collect { tc -> tc.id+' ['+tc.verdict+']' }.join('\n'),normal))
            String verdict=row.passing ? 'Pass' : row.complete ? 'Fail' : 'Not Executed'
            index.addCell(verdictCell(verdict,strong))
        }
        document.add(index)
    }

    static void writePdf(File file,String suiteId,List<Map> cards,Map config,List<Map> coverage=[]) {
        String regular=(config.fontPath ?: 'C:/Windows/Fonts/arial.ttf').toString()
        String bold=(config.boldFontPath ?: 'C:/Windows/Fonts/arialbd.ttf').toString()
        Support.check(new File(regular).isFile() && new File(bold).isFile(),'PDF font not found. Set fontPath and boldFontPath in report-template.json.')
        Font normal=new Font(BaseFont.createFont(regular,BaseFont.IDENTITY_H,BaseFont.EMBEDDED),8.4f)
        Font strong=new Font(BaseFont.createFont(bold,BaseFont.IDENTITY_H,BaseFont.EMBEDDED),8.4f)
        Font small=new Font(normal.getBaseFont(),7f)
        strong.setColor(NAVY)
        small.setColor(new Color(92,105,124))
        Document document=new Document(PageSize.A4.rotate(),24f,24f,23f,28f)
        file.withOutputStream { stream ->
            PdfWriter writer=PdfWriter.getInstance(document,stream)
            writer.setPageEvent(new TemplateReportPageEvent(small,suiteId))
            document.addTitle('Test Case Report - '+suiteId.tokenize('/').last())
            document.addAuthor(config.createdBy ?: 'Katalon Studio')
            document.open()
            try {
                if(coverage) writeAcceptanceIndex(document,coverage,normal,strong)
                cards.eachWithIndex { Map item,int index ->
                    if(index>0 || coverage) document.newPage()
                    PdfPTable metadata=table(12)
                    metadata.addCell(cell('Test Case ID',strong,LABEL,2));metadata.addCell(cell(item.id,normal,null,4))
                    metadata.addCell(cell('Test Case Description',strong,LABEL,2));metadata.addCell(cell(item.title,normal,null,4))
                    metadata.addCell(cell('Created By',strong,LABEL,2));metadata.addCell(cell(item.createdBy,normal,null,2))
                    metadata.addCell(cell('Reviewed By',strong,LABEL,2));metadata.addCell(cell(item.reviewedBy,normal,null,2))
                    metadata.addCell(cell('Version',strong,LABEL,2));metadata.addCell(cell(item.version,normal,null,2))
                    document.add(metadata)
                    section(document,'QA Tester’s Log',strong)
                    PdfPTable log=table(12)
                    log.addCell(cell("Tester's Name",strong,LABEL,2));log.addCell(cell(item.tester,normal,ACTUAL,2))
                    log.addCell(cell('Date Tested',strong,LABEL,2));log.addCell(cell(item.date,normal,ACTUAL,2))
                    log.addCell(cell('Test Case Status',strong,LABEL,2));log.addCell(verdictCell(item.status,strong,2))
                    document.add(log)
                    PdfPTable inputs=table(12)
                    inputs.addCell(cell('S #',strong,LABEL));inputs.addCell(cell('Prerequisites:',strong,LABEL,5))
                    inputs.addCell(cell('S #',strong,LABEL));inputs.addCell(cell('Test Data',strong,LABEL,5))
                    int count=Math.max(4,Math.max(item.prerequisites.size(),item.data.size()))
                    for(int i=0;i<count;i++) {
                        inputs.addCell(cell((i+1).toString(),normal));inputs.addCell(cell(i<item.prerequisites.size() ? item.prerequisites[i] : '',normal,null,5))
                        inputs.addCell(cell((i+1).toString(),normal));inputs.addCell(cell(i<item.data.size() ? pdfData(item.data[i]) : '',normal,null,5))
                    }
                    document.add(inputs)
                    section(document,'Test Scenario',strong)
                    PdfPTable scenario=table(5)
                    scenario.setWidths([5f,27f,25f,30f,13f] as float[])
                    ['Step #','Step Details','Expected Results','Actual Results',HEADERS[14]].each { text ->scenario.addCell(cell(text,strong,LABEL)) }
                    scenario.setHeaderRows(1)
                    scenario.setSplitRows(true);scenario.setSplitLate(true)
                    (0..<item.steps.size()).each { int number ->
                        Map step=number<item.steps.size() ? item.steps[number] : [:]
                        scenario.addCell(cell((number+1).toString(),normal));scenario.addCell(cell(step.details ?: '',normal));scenario.addCell(cell(step.expected ?: '',normal))
                        scenario.addCell(cell(step.actual ?: '',normal,ACTUAL));scenario.addCell(step.status ? verdictCell(step.status,strong) : cell('',normal,ACTUAL))
                    }
                    document.add(scenario)
                }
            } finally { document.close() }
        }
    }
}

class TemplateReportPageEvent extends PdfPageEventHelper {
    final Font font
    final String suite
    TemplateReportPageEvent(Font font,String suite) { this.font=font;this.suite=suite }
    @Override
    void onEndPage(PdfWriter writer,Document document) {
        ColumnText.showTextAligned(writer.getDirectContent(),Element.ALIGN_RIGHT,
            new Phrase('Trang '+writer.pageNumber,font),document.right(),14f,0f)
    }
}
