import com.kms.katalon.core.ast.GroovyParser
import com.google.gson.GsonBuilder
import org.codehaus.groovy.ast.*
import org.codehaus.groovy.ast.expr.*
import org.codehaus.groovy.ast.stmt.*

// Read-only Script/Manual structural check. Does not execute any TC or request.
class OperatorShape extends CodeVisitorSupport {
    List shapes=[]
    void visitAssertStatement(AssertStatement s) { s.booleanExpression.visit(this) }
    static String simple(String name) { name?.tokenize('.')?.last() }
    static Object shape(Expression e) {
        if(e==null) return null
        if(e instanceof NotExpression) return ['not',shape(e.expression)]
        if(e instanceof BooleanExpression) return shape(e.expression)
        if(e instanceof DeclarationExpression || e instanceof BinaryExpression) return ['binary',e.operation.text,shape(e.leftExpression),shape(e.rightExpression)]
        if(e instanceof ElvisOperatorExpression) return ['elvis',shape(e.booleanExpression),shape(e.falseExpression)]
        if(e instanceof TernaryExpression) return ['ternary',shape(e.booleanExpression),shape(e.trueExpression),shape(e.falseExpression)]
        if(e instanceof CastExpression) return ['cast',simple(e.type.name),shape(e.expression)]
        if(e instanceof VariableExpression) return ['atom',simple(e.name)]
        if(e instanceof ClassExpression) return ['atom',simple(e.type.name)]
        if(e instanceof ConstantExpression) return ['constant',e.value?.toString()]
        if(e instanceof MethodCallExpression) return ['call',shape(e.objectExpression),shape(e.method),shape(e.arguments),e.safe,e.spreadSafe]
        if(e instanceof PropertyExpression) return ['property',shape(e.objectExpression),shape(e.property),e.safe,e.spreadSafe]
        if(e instanceof ConstructorCallExpression) return ['new',simple(e.type.name),shape(e.arguments)]
        if(e instanceof TupleExpression) return ['args',e.expressions.collect { shape(it) }]
        if(e instanceof ListExpression) return ['list',e.expressions.collect { shape(it) }]
        if(e instanceof MapExpression) return ['map',e.mapEntryExpressions.collect { [shape(it.keyExpression),shape(it.valueExpression)] }]
        if(e instanceof GStringExpression) return ['gstring',e.strings.collect { shape(it) },e.values.collect { shape(it) }]
        if(e instanceof ClosureExpression) return ['closure']
        if(e instanceof RangeExpression) return ['range',shape(e.from),shape(e.to),e.inclusive]
        if(e instanceof PrefixExpression || e instanceof PostfixExpression) return [e.class.simpleName,e.operation.text,shape(e.expression)]
        if(e instanceof UnaryMinusExpression || e instanceof UnaryPlusExpression) return [e.class.simpleName,shape(e.expression)]
        if(e instanceof EmptyExpression) return ['empty']
        return [e.class.simpleName,e.text]
    }
    void visitBinaryExpression(BinaryExpression e) { shapes.add(shape(e));super.visitBinaryExpression(e) }
    void visitMethodCallExpression(MethodCallExpression e) { shapes.add(shape(e));super.visitMethodCallExpression(e) }
    void visitTernaryExpression(TernaryExpression e) { shapes.add(shape(e));super.visitTernaryExpression(e) }
    void visitNotExpression(NotExpression e) { shapes.add(shape(e));super.visitNotExpression(e) }
}



File project=new File(System.getProperty('qa.projectDir')).canonicalFile
def json=new GsonBuilder().setPrettyPrinting().create()
List<File> scripts=[]
new File(project,'Scripts/UseCases').eachFileRecurse { File file -> if(file.name.endsWith('.groovy')) scripts.add(file) }
assert scripts : 'No native scripts found.'
List<Map> results=[]
scripts.sort { it.path }.each { File file ->
    String source=file.getText('UTF-8')
    def id=source =~ /NativeContext\.begin\('([^']+)'\)/
    assert id.find() : 'Missing native context in '+file.name
    String caseId=id.group(1)
    assert !source.contains('qa.Automation.runCase') : 'Legacy dispatcher in '+caseId
    List nodes=GroovyParser.parseGroovyScriptIntoAstNodes(source)
    StringBuilder out=new StringBuilder()
    new GroovyParser(out).parseGroovyAstIntoScript(nodes)
    String roundTrip=out.toString()
    List again=GroovyParser.parseGroovyScriptIntoAstNodes(roundTrip)
    OperatorShape before=new OperatorShape(),after=new OperatorShape()
    nodes.findAll { it instanceof Statement }.each { it.visit(before) }
    again.findAll { it instanceof Statement }.each { it.visit(after) }
    assert json.toJson(before.shapes)==json.toJson(after.shapes) : 'Manual changes operator/receiver structure: '+caseId
    ['WS.sendRequest','WS.verifyResponseStatusCode','WS.verifyElementPropertyValue','WebUI.click','WebUI.sendKeys','WebUI.navigateToUrl','WebUI.verifyTextPresent'].each { String keyword ->
        assert source.count(keyword)==roundTrip.count(keyword) : 'Manual loses '+keyword+' in '+caseId
    }
    assert source.count('assert ')==roundTrip.count('assert ') : 'Manual loses an assertion in '+caseId
    ['qa.StepTrace.start','qa.StepTrace.passed'].each { String marker ->
        assert source.count(marker)==roundTrip.count(marker) : 'Manual loses step marker '+marker+' in '+caseId
    }
    String uc=caseId.tokenize('_')[1]
    Map plans=(Map)json.fromJson(new File(project,'Include/steps/'+uc+'.json').getText('UTF-8'),Map)
    List<Map> plan=(List<Map>)plans[caseId]
    assert plan && plan.size()==source.count('qa.StepTrace.start') && plan.size()==source.count('qa.StepTrace.passed') : 'Step plan/Script count mismatch: '+caseId
    assert plan.withIndex().every { Map row,int index -> ((Number)row.number).intValue()==index+1 && row.details && row.expected } : 'Invalid step plan: '+caseId
    assert plan.every { Map row -> !(row.details =~ /(?i)Thao tác kiểm thử bước|theo định nghĩa TC|nội dung, control|^Thực hiện /) } : 'Step must describe a concrete action: '+caseId

    source.readLines().collect { it.trim() }.findAll { it.startsWith('import qa.') }.each { String statement ->
        assert roundTrip.contains(statement.replaceFirst(/;$/, '')) : 'Manual loses import '+statement+' in '+caseId
    }
    results.add([id:caseId,script:project.toPath().relativize(file.toPath()).toString().replace('\\','/'),status:'PASSED'])
}
File output=new File(project,'.local/migration/native-script-validation.json')
output.parentFile.mkdirs()
output.setText(json.toJson([checkedAt:java.time.Instant.now().toString(),method:'Katalon AST/Manual structural round-trip; no functional execution',cases:results]),'UTF-8')
println('PASS: '+results.size()+' native scripts preserve keyword counts, assertions and operator/receiver structure through Manual.')
println('This is a static check. Run Test Suites in Katalon Studio to verify application behavior.')
