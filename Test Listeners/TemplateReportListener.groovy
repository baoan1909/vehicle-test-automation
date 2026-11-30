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
import java.time.Instant

/** Creates a template report from this exact suite run, never mixing historical results. */
class TemplateReportListener {
    private List<Map> results=[]
    private Map<String,Long> starts=[:]

    @BeforeTestSuite
    def startSuite(TestSuiteContext context) {
        results=[]
        starts=[:]
        Automation.LAST_RESULTS.clear()
        NativeContext.LAST_RESULTS.clear()
    }
    @BeforeTestCase
    def startCase(TestCaseContext context) {
        starts[context.testCaseId]=System.nanoTime()
    }
    @AfterTestCase
    def finishCase(TestCaseContext context) {
        String path=context.testCaseId
        long started=starts.remove(path) ?: System.nanoTime()
        Map observed=NativeContext.LAST_RESULTS[path] ?: Automation.LAST_RESULTS[path] ?: [:]
        results.add([id:path.tokenize('/').last(),testCaseId:path,status:context.testCaseStatus,
            detail:Support.redact(context.message ?: ''),finishedAt:Instant.now().toString(),
            durationMs:Math.round((System.nanoTime()-started)/1_000_000d),source:'Katalon Studio',
            frontendRecoveries:observed.frontendRecoveries ?: [],uiAttempts:observed.uiAttempts ?: []])
    }
    @AfterTestSuite
    def exportTemplate(TestSuiteContext context) {
        if(TemplateReport.settings().enabled == false || results.isEmpty()) return
        try {
            File output=new File(RunConfiguration.getReportFolder(),'TemplateReport')
            Map exported=TemplateReport.exportResults(context.testSuiteId,results,output)
            KeywordUtil.logInfo('Template CSV: '+exported.csv)
            KeywordUtil.logInfo('Template PDF: '+exported.pdf)
            if(exported.latestPdf) KeywordUtil.logInfo('OPEN CUSTOM LAYOUT PDF: '+exported.latestPdf)
        } catch(Throwable failure) {
            // Reporting errors are visible and must not rewrite the functional TC verdicts.
            KeywordUtil.markWarning('Template export failed: '+Support.redact(failure.class.simpleName+': '+failure.message))
        }
    }
}
