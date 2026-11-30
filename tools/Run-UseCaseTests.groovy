import qa.Automation
import qa.Support
import qa.TemplateReport
import java.time.Instant
import java.security.MessageDigest

int first=Integer.parseInt(System.getProperty('qa.fromUc','11'))
int last=Integer.parseInt(System.getProperty('qa.toUc','20'))
String channel=System.getProperty('qa.channel','ALL').toUpperCase(Locale.ROOT)
String mode=System.getProperty('qa.resume','none')
Set selectedIds=System.getProperty('qa.caseIds','').split(',').findAll { it } as Set
List<Map> selected=Automation.cases().findAll {
    int number=it.uc.substring(2).toInteger()
    number>=first && number<=last && (channel=='ALL' || it.type==channel) && (!selectedIds || selectedIds.contains(it.id))
}
Support.check(selected,'No cases match the requested UC range/channel/IDs.')
List nativeOnly=selected.findAll { Map definition ->
    File directory=new File(Support.projectDir(),'Scripts/'+definition.testCaseId.toString().substring('Test Cases/'.length()))
    File script=directory.listFiles()?.find { it.name.endsWith('.groovy') }
    script && script.getText('UTF-8').contains('NativeContext.begin(')
}
Support.check(nativeOnly.isEmpty(),'These cases now execute native Script steps. The legacy SDK dispatcher must not claim to verify them: '+nativeOnly.collect { it.id }.join(', ')+'. Run the native suite in Katalon Studio.')

File output=new File(System.getProperty('qa.runFolder'))
output.mkdirs()
File checkpoint=new File(output,'execution.json')
Map state=checkpoint.exists() ? Support.readJson(checkpoint) : [startedAt:Instant.now().toString(),results:[],attempts:[]]
Support.check(mode=='none' ? !checkpoint.exists() : true,'Execution folder already exists; use resume=all or failed to preserve previous evidence.')
List<Map> results=(List<Map>)state.results
List<Map> attempts=(List<Map>)state.attempts
String suiteId=String.format('KeywordSDK/UC%02d_UC%02d_%s',first,last,channel)
List<File> sources=[]
sources.addAll(new File(Support.projectDir(),'Keywords/qa').listFiles().findAll { it.name.endsWith('.groovy') }.sort { it.name })
sources.addAll(new File(Support.projectDir(),'Include/data').listFiles().findAll { it.name.endsWith('.json') }.sort { it.name })
MessageDigest digest=MessageDigest.getInstance('SHA-256')
sources.each { digest.update(it.bytes) }
String sourceHash=digest.digest().encodeHex().toString()
Map plan=[suiteId:suiteId,source:'Katalon keyword SDK + Selenium/HTTP, outside Studio runner',
    sourceHash:sourceHash,fromUc:first,toUc:last,channel:channel,testCases:selected.collect { it.id },
    browserConcurrency:1,tabLimit:10,localCashOnly:true,externalPaymentGateways:false]
new File(output,'plan.json').setText(Support.JSON.toJson(plan),'UTF-8')
String currentUc=''
selected.each { spec ->
    Map old=(Map)results.find { it.id==spec.id }
    if(old && (mode=='all' || mode=='failed' && old.status=='PASSED')) return
    if(currentUc && currentUc!=spec.uc && results) {
        TemplateReport.exportResults(suiteId,results,new File(output,'TemplateReport'))
    }
    currentUc=spec.uc.toString()
    try { new Automation().runCase(spec.id.toString()) }
    catch(Throwable failure) { println('RECORDED_NON_PASS '+spec.id+' '+Support.redact(failure.message ?: failure.class.simpleName)) }
    Map result=Automation.LAST_RESULTS[spec.testCaseId.toString()]
    if(!result) result=[id:spec.id,testCaseId:spec.testCaseId,uc:spec.uc,type:spec.type,status:'ERROR',detail:'Runner did not receive a test result.',finishedAt:Instant.now().toString(),durationMs:0]
    result=new LinkedHashMap(result)
    result.source='Katalon keyword SDK (Selenium/HTTP)'
    result.sourceHash=sourceHash
    attempts.add(result)
    results.removeAll { it.id==result.id };results.add(result)
    state.finishedAt=Instant.now().toString();state.results=results;state.attempts=attempts
    checkpoint.setText(Support.JSON.toJson(state),'UTF-8')
}
List<Map> ordered=selected.collect { spec -> (Map)results.find { it.id==spec.id } }.findAll { it }
Map report=TemplateReport.exportResults(suiteId,ordered,new File(output,'TemplateReport'))
println('EXECUTION_COMPLETE total='+ordered.size()+' statuses='+ordered.countBy { it.status }+' attempts='+attempts.size())
println('CUSTOM_LAYOUT_PDF='+report.pdf)
println('CUSTOM_LAYOUT_CSV='+report.csv)
println('PER_UC_REPORTS='+new File(output,'TemplateReport/ByUseCase').absolutePath)
