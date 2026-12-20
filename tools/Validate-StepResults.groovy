import qa.*
import java.time.Instant
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling

// Isolated regression check: no browser, account login, HTTP request or application data mutation.
class NoNetworkFixtures extends Fixtures {
    boolean closed=false
    boolean failCleanup=false
    void close() {
        closed=true
        if(failCleanup) cleanupFailures.add('QA cleanup verification failed (isolated test).')
    }
}
File project=new File(System.getProperty('qa.projectDir'))
File output=new File(project,'proof');output.mkdirs()
List<Map> definitions=Automation.cases()
List<Map> ui=definitions.findAll { it.kind=='uiScenario' && it.uc=='UC30' }
assert ui.size()>=3
StepTrace recorder=new StepTrace()
List<Map> evidence=[]
RunConfiguration.setExecutionSetting([execution:[general:[defaultFailureHandling:'CONTINUE_ON_FAILURE']]])
def execute={ Map spec,int failAt,Throwable issue,boolean cleanupBad=false ->
    Map state=NativeContext.begin(spec.id.toString())
    assert RunConfiguration.getDefaultFailureHandling()==FailureHandling.STOP_ON_FAILURE
    NoNetworkFixtures fixture=new NoNetworkFixtures(failCleanup:cleanupBad)
    state.fixtures=fixture
    Throwable failure=null
    List<Integer> ran=[]
    try {
        for(int number=1;number<=state.steps.size();number++) {
            recorder.start(number);ran.add(number)
            if(number==failAt) throw issue
            recorder.passed(number)
        }
    } catch(Throwable problem) {
        failure=problem
        NativeContext.failure(problem)
        try { recorder.start(failAt+1);assert false : 'Failed step allowed the next step.' }
        catch(AssertionError expected) { assert expected.message!='Failed step allowed the next step.' }
    } finally {
        try { NativeContext.finish(state,failure) }
        catch(Throwable expectedCleanup) { assert cleanupBad }
    }
    assert fixture.closed
    Map result=NativeContext.LAST_RESULTS[spec.testCaseId]
    assert result && NativeContext.ACTIVE.get()==null
    assert RunConfiguration.getDefaultFailureHandling()==FailureHandling.CONTINUE_ON_FAILURE
    assert ran.size()==(failAt>0 ? failAt : state.steps.count { it.status=='PASSED' })
    result
}
Map passed=execute(ui[0],0,null)
assert passed.steps.size()>3 && passed.steps*.status.every { it=='PASSED' }
assert passed.steps*.actual.every { it=='Như mong đợi' }
Map failed=execute(ui[1],2,new AssertionError((Object)'Expected HTTP 200; actual 500 (isolated test).'))
assert failed.steps.take(2)*.status==['PASSED','FAILED'] && failed.steps.drop(2)*.status.every { it=='NOT_EXECUTED' }
assert failed.steps[2].actual.contains('step 2')
Map next=execute(ui[2],0,null)
assert next.status=='PASSED' : 'Next TC must remain runnable after a failed TC.'
Map suspended=execute(ui[0],1,new PreconditionMissing('Configure authenticated disposable QA account (isolated test).'))
assert suspended.steps[0].status=='SUSPENDED' && suspended.steps.drop(1)*.status.every { it=='NOT_EXECUTED' }
Map crashed=execute(ui[1],2,new IllegalStateException('Browser process disconnected (isolated test).'))
assert crashed.steps.take(2)*.status==['PASSED','CRASHED'] && crashed.steps.drop(2)*.status.every { it=='NOT_EXECUTED' }
Map cleanup=execute(ui[2],0,null,true)
assert cleanup.steps[-1].status=='FAILED' && cleanup.steps.take(cleanup.steps.size()-1)*.status.every { it=='PASSED' }
assert cleanup.steps[-1].details.contains('dọn tài nguyên')
Map unfinished=NativeContext.begin(ui[0].id.toString())
unfinished.fixtures=new NoNetworkFixtures()
recorder.start(1)
try { NativeContext.finish(unfinished,null);assert false : 'Incomplete step passed the TC.' }
catch(AssertionError expected) { assert expected.message.contains('BLOCKED:') }
assert unfinished.steps[0].status=='SUSPENDED' && unfinished.steps.drop(1)*.status.every { it=='NOT_EXECUTED' }
Map between=NativeContext.begin(ui[0].id.toString())
between.fixtures=new NoNetworkFixtures()
recorder.start(1);recorder.passed(1)
Throwable restoreFailure=new AssertionError((Object)'QA restoration failed between steps (isolated test).')
StepTrace.failed(between,restoreFailure)
NativeContext.finish(between,restoreFailure)
assert between.steps.take(2)*.status==['PASSED','FAILED'] && between.steps.drop(2)*.status.every { it=='NOT_EXECUTED' }
assert between.steps[2].plannedNumber==2 && between.steps[2].number==3
assert between.steps[1].details.contains('hạ tầng')

Map card=TemplateReport.card(failed,ui[1],TemplateReport.settings())
assert card.steps*.status==['Pass','Fail']
assert card.steps[0].actual=='Như mong đợi'
assert card.steps[1].actual.contains('actual 500')
assert BugReport.isFailure(failed) && !BugReport.isFailure(passed) && !BugReport.isFailure(suspended)
assert BugReport.shouldExport(failed) && BugReport.shouldExport(suspended) && BugReport.shouldExport(crashed) && !BugReport.shouldExport(passed)
Map bug=BugReport.model(ui[1],failed,[:],'isolated check')
assert bug.slots.ACTUAL.startsWith('Step 2:') && bug.slots.EXPECTED.startsWith(card.steps[1].expected)
assert !bug.steps.any { it.contains('[Not Executed]') } && bug.steps.size()==2
Map old=TemplateReport.card(passed.findAll { k,v -> k!='steps' },ui[0],TemplateReport.settings())
assert old.steps.size()==1 : 'Historical TC verdicts must not be fabricated as step verdicts.'
List<Map> junitRows=[[testCaseId:failed.testCaseId,status:'FAILED',detail:''],[testCaseId:failed.testCaseId,status:'FAILED',detail:'']]
Map blockedCapture=new LinkedHashMap(suspended)
blockedCapture.testCaseId=failed.testCaseId
blockedCapture.detail='BLOCKED: missing isolated precondition'
TemplateReport.attachStepEvidence(junitRows,[cases:[failed,blockedCapture]])
assert junitRows[0].steps.take(2)*.status==['PASSED','FAILED']
assert junitRows[1].steps[0].status=='SUSPENDED'
assert TemplateReport.status(junitRows[1].status,junitRows[1].detail)=='Suspended'

// A real action plan exercises pagination; statuses here are simulated, never application results.
Map longSpec=definitions.findAll { it.kind=='workflow' || it.kind=='scenario' || it.kind=='lastScenario' }.max { StepTrace.plan(it).size() }
Map longCase=[id:longSpec.id,testCaseId:longSpec.testCaseId,status:'PASSED',source:'Isolated export regression; not application execution',finishedAt:Instant.now().toString()]
longCase.steps=StepTrace.plan(longSpec).collect { Map step -> step+[status:'PASSED',actual:'Như mong đợi'] }
assert longCase.steps.size()>20
Map skipped=new LinkedHashMap(failed)
skipped.id=failed.id+'_NOT_EXECUTED_CHECK'
skipped.steps=failed.steps.collect { new LinkedHashMap(it) }
skipped.steps[1].status='NOT_EXECUTED';skipped.steps[1].actual='Chưa thực hiện do thiếu dữ liệu kiểm thử.'
Map skippedCard=TemplateReport.card(skipped,ui[1],TemplateReport.settings())
assert skippedCard.steps*.status==['Pass','Not Executed']
List<Map> samples=[passed,failed,suspended,crashed,cleanup,skipped,longCase]
Map exported=TemplateReport.exportResults('ISOLATED_STEP_LAYOUT_CHECK',samples,output,false)
Map manifest=Support.readJson(new File(output,'manifest.json'))
assert manifest.cases*.steps*.size()==[passed.steps.size(),2,1,2,cleanup.steps.size(),2,longCase.steps.size()]
assert manifest.stepStatusCounts['Not Executed']==1
assert new File(output,'TestCases.csv').readLines('UTF-8').findAll { it.contains('Như mong đợi') }.size()>=1
assert new File(output,'details/'+card.fileStem+'.txt').isFile()

List<List> stoppedGrid=TemplateReport.grid(card)
assert stoppedGrid.size()==19 && stoppedGrid[-1][0]==2
assert TemplateReport.card(crashed,ui[1],TemplateReport.settings()).steps.size()==2
File template=new File(project,'Include/templates/BugReportTemplate.docx')
File bugSample=new File(output,'BugReport.docx')
BugReport.writeDocx(template,bugSample,(Map<String,String>)bug.slots,(List<String>)bug.steps)
new java.util.zip.ZipFile(bugSample).withCloseable { java.util.zip.ZipFile zip ->
    zip.entries().findAll { it.name==~ /word\/footer\d+\.xml/ }.each { entry ->
        String text=BugReport.descendants(BugReport.xml(zip.getInputStream(entry).bytes),'t').collect { it.textContent }.join('')
        assert !text.toLowerCase(Locale.ROOT).contains('getmarker.io') && !text.contains('Gary Gaspar')
    }
}
Map proof=[method:'Isolated recorder/export regression; no business tests executed',checks:['Pass continues','Fail stops only current TC','Suspended stops current TC','Crashed stops current TC','Cleanup always runs','Cleanup failure stays separate','Incomplete steps cannot Pass','Next TC can run','Bug uses failed step','Legacy runs remain aggregate','Multi-page PDF and dynamic CSV','Cut report at first non-Pass including Not Executed','No filler step rows','Removed PDF left footer and bug attribution','Concrete real action plans in layout check'],cases:manifest.cases.collect { [id:it.id,status:it.status,steps:it.steps*.status] }]
new File(output,'validation.json').setText(Support.JSON.toJson(proof),'UTF-8')
println('PASS: isolated step-stop, cleanup, next-TC, report, history and bug-evidence checks.')
println('PDF layout sample: '+exported.pdf)
