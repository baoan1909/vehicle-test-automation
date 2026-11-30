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
            }
            flat.add([item.id,item.title,item.createdBy,item.reviewedBy,item.version,item.tester,item.date,item.status,
                item.prerequisites.join('\n'),item.data.join('\n'),'1',item.step,item.expected,item.actual,item.status])
            writeCsv(new File(perCase,item.fileStem+'.csv'),grid(item))
        }
        writeCsv(summary,flat)
        File pdf=new File(output,'TestCases.pdf')
        writePdf(pdf,suiteId,cards,config)
        Map manifest=[suiteId:suiteId,generatedAt:Instant.now().toString(),timezone:'Asia/Saigon',
            source:System.getProperty('qa.executionSource','Katalon Studio execution results'),testCases:cards.size(),
            statusCounts:cards.countBy { it.status },
            useCases:results.groupBy { it.uc ?: (it.id.toString() =~ /TC_(UC\d{2})_/)[0][1] }.collectEntries { uc,rows -> [(uc):rows.size()] },
            granularity:'One integrated scenario row per TC; individual action outcomes are not inferred from the overall result.',
            files:[csv:summary.name,pdf:pdf.name,perCaseCsv:'csv/'],
            cases:cards.collect { [id:it.id,status:it.status,csv:'csv/'+it.fileStem+'.csv',detail:it.detailFile] }]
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
            lines.find { it.contains('expected HTTP') } ?:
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
        String actual=verdict=='Pass' ? 'Bộ chạy ghi nhận PASSED: các phép kiểm tra của toàn bộ TC đã đạt.' : failureSummary(result.detail) ?: 'Bộ chạy ghi nhận trạng thái '+result.status+'.'
        if(result.source) actual+='\nNguồn thực thi: '+clean(result.source)+'.'
        if(result.frontendRecoveries) actual+='\nSố lần phục hồi FE: '+result.frontendRecoveries.size()+'. Lỗi lần đầu được giữ trong log.'
        actual+='\nThời gian thực thi: '+new BigDecimal((result.durationMs ?: 0).toString()).divide(1000).stripTrailingZeros().toPlainString()+' giây.'
        actual+='\nBáo cáo tổng hợp kết quả ở mức TC; chi tiết từng keyword xem trong log của bộ chạy.'
        [id:id,title:clean(spec.title ?: result.title ?: id),createdBy:clean(config.createdBy) ?: 'Chưa khai báo',
            reviewedBy:clean(config.reviewedBy) ?: 'Chưa khai báo',version:clean(config.version ?: '1.0'),
            tester:clean(config.testerName ?: 'Katalon Studio'),date:testedDate(result.finishedAt),status:verdict,
            prerequisites:prerequisites.collect { clean(it) },data:data.collect { clean(it) },
            step:clean(steps),expected:clean(expectations.join('\n')),actual:actual,
            fullDetail:verdict=='Pass' ? '' : clean(result.detail),
            fileStem:id.tokenize('_').take(4).join('_').replaceAll('[^A-Za-z0-9_-]','_')]
    }
    static List<List> grid(Map item) {
        List<List> rows=(0..<23).collect { (0..<11).collect { '' } }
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
        put(18,1,'1');put(18,2,item.step);put(18,4,item.expected);put(18,6,item.actual);put(18,9,item.status)
        (2..4).each { number -> put(17+number,1,number) }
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
    static void writePdf(File file,String suiteId,List<Map> cards,Map config) {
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
                cards.eachWithIndex { Map item,int index ->
                    if(index>0) document.newPage()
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
                    scenario.addCell(cell('1',normal));scenario.addCell(cell(item.step,normal));scenario.addCell(cell(item.expected,normal))
                    scenario.addCell(cell(item.actual,normal,ACTUAL));scenario.addCell(verdictCell(item.status,strong))
                    (2..4).each { number ->
                        scenario.addCell(cell(number.toString(),normal));scenario.addCell(cell('',normal));scenario.addCell(cell('',normal))
                        scenario.addCell(cell('',normal,ACTUAL));scenario.addCell(cell('',normal,ACTUAL))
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
        ColumnText.showTextAligned(writer.getDirectContent(),Element.ALIGN_LEFT,
            new Phrase(suite+' | Asia/Saigon',font),document.left(),14f,0f)
        ColumnText.showTextAligned(writer.getDirectContent(),Element.ALIGN_RIGHT,
            new Phrase('Trang '+writer.pageNumber,font),document.right(),14f,0f)
    }
}
