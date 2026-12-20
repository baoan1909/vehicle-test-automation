import com.kms.katalon.core.annotation.BeforeTestSuite
import com.kms.katalon.core.annotation.BeforeTestCase
import com.kms.katalon.core.annotation.AfterTestCase
import com.kms.katalon.core.annotation.AfterTestSuite
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.context.TestCaseContext
import com.kms.katalon.core.context.TestSuiteContext
import com.kms.katalon.core.util.KeywordUtil
import qa.Support
import qa.TemplateReport
import qa.Automation
import qa.NativeContext
import qa.BugReport
import java.time.Instant

/** Creates a template report from this exact suite run, never mixing historical results. */
class TemplateReportListener {
    private List<Map> results=[]
    private Map<String,Long> starts=[:]
    private String suiteId=''
    private Map<String,String> skippedReasons=[:]

    @BeforeTestSuite
    def startSuite(TestSuiteContext context) {
        suiteId=context.testSuiteId
        results=[]
        starts=[:]
        skippedReasons=[:]
        Automation.LAST_RESULTS.clear()
        NativeContext.LAST_RESULTS.clear()
    }
    @BeforeTestCase
    def startCase(TestCaseContext context) {
        starts[context.testCaseId]=System.nanoTime()
        NativeContext.LAST_RESULTS.remove(context.testCaseId)
        Automation.LAST_RESULTS.remove(context.testCaseId)
        Map spec=(Map)Automation.cases().find { it.testCaseId==context.testCaseId }
        if (suiteId == TemplateReport.ACCEPTANCE_SUITE && spec?.requiresSepay == true) {
            spec = spec + [requiresSepay:false,requiresLocalSepay:true]
        }
        String skip=spec ? qa.QaPrerequisites.skipReason(spec) : null
        if(skip) {
            skippedReasons[context.testCaseId]=skip
            context.skipThisTestCase()
            KeywordUtil.logInfo(skip)
        }
    }
    @AfterTestCase
    def finishCase(TestCaseContext context) {
        String path=context.testCaseId
        long started=starts.remove(path) ?: System.nanoTime()
        Map observed=NativeContext.LAST_RESULTS[path] ?: Automation.LAST_RESULTS[path] ?: [:]
        String skipped=skippedReasons[path]
        Map result=[id:path.tokenize('/').last(),testCaseId:path,status:skipped ? 'NOT_EXECUTED' : context.testCaseStatus,
            detail:Support.redact(skipped ?: context.message ?: observed.detail ?: ''),observedDetail:observed.detail,
            observedStatus:observed.status,finishedAt:Instant.now().toString(),
            durationMs:Math.round((System.nanoTime()-started)/1_000_000d),source:'Katalon Studio',
            frontendRecoveries:observed.frontendRecoveries ?: [],uiAttempts:observed.uiAttempts ?: [],
            cleanupFailures:observed.cleanupFailures ?: [],screenshots:observed.screenshots ?: [],
            steps:observed.steps ?: [],stepGranularity:observed.stepGranularity,
            environment:[os:System.getProperty('os.name')+' '+System.getProperty('os.version'),browser:RunConfiguration.getDriverSystemProperty('WebUI','browserType','Không ghi nhận')]]
        results.add(result)
        try {
            String reportPath=RunConfiguration.getReportFolder()
            Support.check(reportPath?.trim(),'Katalon has not supplied a report folder for this execution.')
            File reportRoot=new File(reportPath)
            File evidence=new File(reportRoot,'TemplateReport/execution-results.json')
            evidence.parentFile.mkdirs()
            evidence.setText(Support.JSON.toJson([suiteId:suiteId,cases:results]),'UTF-8')
            Map exported=BugReport.exportResults(path,[result],new File(reportRoot,'TemplateReport/BugReports'))
            if(BugReport.shouldExport(result) && exported.count) KeywordUtil.logInfo('Bug reports: '+exported.index)
        } catch(Throwable failure) {
            KeywordUtil.markWarning('Bug report export failed: '+Support.redact(failure.class.simpleName+': '+failure.message))
        }
    }
    @AfterTestSuite
    def exportTemplate(TestSuiteContext context) {
        skippedReasons.each { String path,String reason ->
            if(!results.any { it.testCaseId==path }) results.add([id:path.tokenize('/').last(),testCaseId:path,status:'NOT_EXECUTED',detail:reason,finishedAt:Instant.now().toString(),durationMs:0,source:'Katalon BeforeTestCase skip policy'])
        }
        if(TemplateReport.settings().enabled == false || results.isEmpty()) return
        try {
            File output=new File(RunConfiguration.getReportFolder(),'TemplateReport')
            boolean classify=context.testSuiteId != TemplateReport.ACCEPTANCE_SUITE
            Map exported=TemplateReport.exportResults(context.testSuiteId,results,output,classify)
            KeywordUtil.logInfo('Template CSV: '+exported.csv)
            KeywordUtil.logInfo('Template PDF: '+exported.pdf)
            if(exported.latestPdf) KeywordUtil.logInfo('OPEN CUSTOM LAYOUT PDF: '+exported.latestPdf)
        } catch(Throwable failure) {
            // Reporting errors are visible and must not rewrite the functional TC verdicts.
            KeywordUtil.markWarning('Template export failed: '+Support.redact(failure.class.simpleName+': '+failure.message))
        }
    }
}
