import com.google.gson.GsonBuilder
import javax.xml.parsers.DocumentBuilderFactory
import java.security.MessageDigest
File project=new File(System.getProperty('qa.projectDir')).canonicalFile
def gson=new GsonBuilder().setPrettyPrinting().create()
def json=[parse:{ File file,String encoding -> gson.fromJson(file.getText(encoding),Object) }]
Map manifest=(Map)json.parse(new File(project,'Include/checklists/webui-checklist-manifest.json'),'UTF-8')
List principles=(List)json.parse(new File(project,'Include/checklists/web-testing-principles.json'),'UTF-8')
Set ids=manifest.cases.collect {it.id}.toSet()
Set rules=principles.collect {it.id}.toSet()
assert ids.size()==manifest.newWebUICases && ids.size()==92
assert principles.size()==187 && rules.size()==187
assert manifest.cases.collect {it.uc}.toSet().size()==30
List definitions=[]
new File(project,'Include/data').listFiles().findAll {it.name==~ /UC\d{2}_.+\.json/}.each {definitions.addAll((List)json.parse(it,'UTF-8'))}
assert definitions.findAll {it.id in ids}.size()==ids.size()
assert definitions.findAll {it.id in ids}.every {it.type=='UI' && it.checklist.every {rule -> rule in rules}}
manifest.cases.each {Map item ->
 File file=new File(project,item.script.toString())
 String source=file.getText('UTF-8')
 assert !(source =~ /WS\.|Support\.(api|http|list|lot|employee|role)\s*\(|Automation\.runCase|UseCaseData\.|LastUseCaseData\./) : 'API/legacy helper in '+item.id
 assert source.contains('WebUI.closeBrowser') && source.contains('NativeContext.finish') : 'Missing teardown '+item.id
 assert new File(project,item.path+'.tc').isFile()
 (source =~ /findTestObject\('([^']+)'/).each {match ->assert new File(project,'Object Repository/'+match[1]+'.rs').isFile():match[1]}
 Map plan=(Map)json.parse(new File(project,'Include/steps/'+item.uc+'.json'),'UTF-8')
 assert plan[item.id].size()==source.count('qa.StepTrace.start')
}
int suiteCount=0
new File(project,'Test Suites/WebUI_Checklist').eachFileRecurse {File file ->
 if(!file.name.endsWith('.ts'))return
 def factory=DocumentBuilderFactory.newInstance()
 factory.setFeature('http://apache.org/xml/features/disallow-doctype-decl',true)
 def suite=factory.newDocumentBuilder().parse(file)
 assert suite.getElementsByTagName('maxConcurrentInstances').item(0).textContent=='1'
 def links=suite.getElementsByTagName('testCaseId')
 assert links.length>0
 assert (0..<links.length).every {links.item(it).textContent.tokenize('/').last() in ids}
 assert new File(file.parentFile,file.name.replace('.ts','.groovy')).length()>0
 suiteCount++
}
int preserved=0
List changedSuites=[]
File baselineFile=new File(project,'.local/validation/webui-checklist-preexisting-files.json')
if(baselineFile.isFile()){
 Map baseline=(Map)json.parse(baselineFile,'UTF-8')
 baseline.each {String path,String expected ->
  File original=new File(project,path)
  boolean unchanged=original.isFile() && MessageDigest.getInstance('SHA-256').digest(original.bytes).encodeHex().toString()==expected
  if(!unchanged && path.startsWith('Test Suites/') && path.endsWith('.ts')) {changedSuites.add(path);return}
  assert unchanged : 'Preexisting source file changed: '+path
  preserved++
 }
}
File reference=new File(manifest.source.toString())
if(reference.isFile())assert MessageDigest.getInstance('SHA-256').digest(reference.bytes).encodeHex().toString()==manifest.sourceSha256
GroovyClassLoader compiler=new GroovyClassLoader(this.class.classLoader)
compiler.addClasspath(new File(project,'Keywords').absolutePath)
new File(project,'Drivers').listFiles()?.findAll {it.name.endsWith('.jar')}?.each {compiler.addClasspath(it.absolutePath)}
manifest.cases.each {entry -> compiler.parseClass(new File(project,entry.script.toString()))}
compiler.close()
println('PASS: '+ids.size()+' scripts compiled with variable scopes and referenced types checked; no TC executed.')
Map proof=[method:'Compilation, WebUI-only, repository, suite and preservation checks; not a functional execution',checkedAt:java.time.Instant.now().toString(),newWebUICases:ids.size(),newApiCases:0,useCases:30,principles:187,suites:suiteCount,preexistingFilesUnchanged:preserved,preexistingSuiteFilesResavedByStudio:changedSuites]
File output=new File(project,'.local/validation/webui-checklist-policy.json');output.parentFile.mkdirs();output.setText(gson.toJson(proof),'UTF-8')
println('PASS: '+ids.size()+' WebUI-only cases, 30 UC, 187 traceability rules, '+suiteCount+' sequential suites; '+preserved+' preexisting files unchanged.')
