import qa.*
import java.util.zip.ZipFile
import java.time.Instant

// Local export regression. No network, browser, business test or application mutation.
File project=Support.projectDir()
Map spec=Automation.cases().find { it.id.toString().startsWith('TC_UC01_API_001') }
List<Map> matrix=[
 [raw:'FAILED',expected:'Fail'],[raw:'FAIL',expected:'Fail'],
 [raw:'NOT_EXECUTED',expected:'Not Executed'],[raw:'SKIPPED',expected:'Not Executed'],
 [raw:'SUSPENDED',expected:'Suspended'],[raw:'BLOCKED',expected:'Suspended'],
 [raw:'FAILED',detail:'BLOCKED: missing QA fixture.',expected:'Suspended'],
 [raw:'FAILED',observedStatus:'BLOCKED',expected:'Suspended'],
 [raw:'ERROR',expected:'Crashed'],[raw:'CRASHED',expected:'Crashed'],
 [raw:'PASSED',expected:'Pass'],[raw:'PASS',expected:'Pass']]
File output=new File(project,'matrix')
matrix.each { Map sample ->
 Map result=[id:spec.id,testCaseId:spec.testCaseId,status:sample.raw,observedStatus:sample.observedStatus,
   detail:sample.detail ?: 'Isolated '+sample.expected+' exporter check.',finishedAt:Instant.now().toString(),source:'Isolated regression']
 assert BugReport.reportStatus(result)==sample.expected
 assert BugReport.shouldExport(result)==(sample.expected!='Pass')
 Map exported=BugReport.exportResults('NONPASS_EXPORT_CHECK',[result],output)
 assert exported.count==(sample.expected=='Pass' ? 0:1)
 Map index=Support.readJson(new File(output,'index.json'))
 assert index.reports.size()==exported.count
 if(sample.expected!='Pass') {
  Map row=index.reports[0]
  assert row.status==sample.expected && index.statusCounts[sample.expected]==1
  Map evidence=Support.readJson(new File(output,row.evidence))
  assert evidence.status==sample.expected && evidence.result.status==sample.raw
  new ZipFile(new File(output,row.docx)).withCloseable { ZipFile zip ->
   def doc=BugReport.xml(zip.getInputStream(zip.getEntry('word/document.xml')).bytes)
   String text=BugReport.descendants(doc,'t').collect { it.textContent }.join('\n')
   assert text.contains('Test Case Status') && text.contains(sample.expected)
   assert text.contains('kết thúc '+sample.expected+'.')
   assert !text.contains('{{STATUS}}') && !text.contains('getmarker.io')
   if(sample.expected!='Fail') assert !text.contains('kết thúc Failed.')
  }
 } else assert !new File(output,'UC01/BUG_UC01_API_001.docx').exists() : 'Pass must remove the managed prior document.'
}
List<Map> statuses=['Fail','Not Executed','Suspended','Crashed'].collect { String verdict ->
 [number:1,details:'Gửi GET /public/parking/parking-lots.',expected:'Nhận response HTTP 200.',status:verdict,actual:'Isolated '+verdict+' condition.']
}
statuses.each { Map stopped ->
 Map result=[id:spec.id,testCaseId:spec.testCaseId,status:stopped.status,detail:stopped.actual,steps:[stopped,
  [number:2,details:'Không chạy bước sau.',expected:'Không thực hiện.',status:'NOT_EXECUTED',actual:'Not run']]]
 Map model=BugReport.model(spec,result,[:],'isolated')
 assert model.slots.STATUS==stopped.status && model.steps.size()==1
 assert model.slots.ACTUAL.startsWith('Step 1:') && model.slots.EXPECTED==stopped.expected
}
new File(project,'nonpass-validation.json').setText(Support.JSON.toJson([method:'Isolated four-status exporter regression; no application execution',matrix:matrix,checks:['canonical status','Pass exclusion','source status preservation','Word status field','index/evidence agreement','idempotent status changes','managed Pass cleanup','first non-Pass step only']]),'UTF-8')
println('PASS: four-status selection, Word/index/evidence status, Pass exclusion, repeat export and stopped-step checks.')
