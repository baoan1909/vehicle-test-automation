import qa.BugReport
import qa.Support
import qa.TemplateReport

File source=new File(System.getProperty('qa.bugs.results')).canonicalFile
File output=new File(System.getProperty('qa.bugs.output')).canonicalFile
List<Map> results=[]
if(source.name.toLowerCase(Locale.ROOT).endsWith('.json')) {
    Object data=Support.JSON.fromJson(source.getText('UTF-8'),Object)
    Object rows=data instanceof List ? data : data.cases ?: data.results
    Support.check(rows instanceof List,'Results JSON must contain a cases/results array, or be an array.')
    results=(List<Map>)rows
} else {
    def document=BugReport.xml(source.bytes)
    def cases=document.getElementsByTagName('testcase')
    for(int i=0;i<cases.length;i++) {
        def tc=cases.item(i)
        String name=tc.getAttribute('name')
        String id=name.tokenize('/').last()
        if(!(id==~ /TC_UC\d{2}_(?:UI|API)_\d{3}_[A-Za-z0-9_]+/)) continue
        def failures=tc.getElementsByTagName('failure'),errors=tc.getElementsByTagName('error'),skips=tc.getElementsByTagName('skipped')
        def problem=failures.length ? failures.item(0) : errors.length ? errors.item(0) : null
        String detail=problem ? problem.getAttribute('message')+'\n'+problem.textContent : skips.length ? skips.item(0).getAttribute('message')+'\n'+skips.item(0).textContent : ''
        String timestamp=tc.parentNode.getAttribute('timestamp')
        // Katalon suite timestamps can lack an offset. Record unknown explicitly.
        String finishedAt=''
        try { finishedAt=java.time.Instant.parse(timestamp).toString() } catch(Exception ignored) {
            try { finishedAt=java.time.LocalDateTime.parse(timestamp).atZone(BugReport.ZONE).toInstant().toString() } catch(Exception unknown) { }
        }
        results.add([id:id,testCaseId:name,status:tc.getAttribute('status') ?: (failures.length ? 'FAILED':errors.length ? 'ERROR':skips.length ? 'SKIPPED':'PASSED'),detail:detail,
            finishedAt:finishedAt,durationMs:Math.round((tc.getAttribute('time') ?: '0').toDouble()*1000),
            source:'Native JUnit import; original suite timestamp: '+timestamp,sourceRun:BugReport.relative(Support.projectDir(),source)])
    }
    File sidecar=new File(source.parentFile,'TemplateReport/execution-results.json')
    if(sidecar.isFile()) TemplateReport.attachStepEvidence(results,Support.readJson(sidecar))
    def suites=document.getElementsByTagName('testsuite')
    String suiteId=suites.length ? (suites.item(0).getAttribute('id') ?: suites.item(0).getAttribute('name')) : ''
    File plan=new File(Support.projectDir(),suiteId+'.ts')
    if(suiteId && plan.isFile()) {
        Set<String> observed=results.collect { it.testCaseId } as Set
        def links=BugReport.xml(plan.bytes).getElementsByTagName('testCaseLink')
        for(int i=0;i<links.length;i++) {
            def link=links.item(i),enabled=link.getElementsByTagName('isRun'),paths=link.getElementsByTagName('testCaseId')
            if(!paths.length || (enabled.length && enabled.item(0).textContent.trim().equalsIgnoreCase('false'))) continue
            String path=paths.item(0).textContent.trim()
            if(!observed.contains(path)) results.add([id:path.tokenize('/').last(),testCaseId:path,status:'NOT_EXECUTED',
                detail:'Không có bản ghi thực thi TC được bật trong kế hoạch suite của lượt này.',source:'Native suite plan; omitted from JUnit',sourceRun:BugReport.relative(Support.projectDir(),source)])
        }
    }
}
Support.check(!results.isEmpty(),'No TC results found in the source file.')
Map result=BugReport.exportResults('Imported results: '+BugReport.relative(Support.projectDir(),source),results,output)
println('Exported '+result.count+' report(s); Pass excluded. Status counts: '+Support.JSON.toJson(result.statusCounts ?: [:]))
if(result.index) println('Index: '+result.index)
