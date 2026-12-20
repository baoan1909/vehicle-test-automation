package qa

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.configuration.RunConfiguration

/** Records only completed execution. A failed TC never authorizes its next business step. */
class StepTrace {
    static List<Map> plan(Map spec) {
        File file=new File(Support.projectDir(),'Include/steps/'+spec.uc+'.json')
        if(!file.isFile()) return []
        Map plans=(Map)Support.JSON.fromJson(file.getText('UTF-8'),Map)
        List definitions=(List)plans[spec.id.toString()]
        (definitions ?: []).collect { Map row ->
            [number:((Number)row.number).intValue(),plannedNumber:((Number)row.number).intValue(),details:row.details,expected:row.expected,status:'NOT_EXECUTED',actual:'Chưa thực hiện.']
        }
    }
    static void initialize(Map state) {
        state.steps=plan((Map)state.spec)
        Support.check(!state.steps.isEmpty(),'Missing step plan for '+state.id)
        Support.check(state.steps.withIndex().every { Map row,int index -> row.number==index+1 && row.details && row.expected },'Invalid ordered step plan for '+state.id)
        state.activeStep=null
        state.stepStopped=false
    }
    static void forceStop(Map state) {
        Map execution=new LinkedHashMap(RunConfiguration.getExecutionProperties())
        Map general=new LinkedHashMap((Map)(execution.general ?: [:]))
        state.failureHandlingBefore=[present:general.containsKey('defaultFailureHandling'),value:general.defaultFailureHandling]
        general.defaultFailureHandling='STOP_ON_FAILURE'
        execution.general=general
        RunConfiguration.setExecutionSetting([execution:execution])
    }
    static void restoreDefault(Map state) {
        if(!state.failureHandlingBefore) return
        Map execution=new LinkedHashMap(RunConfiguration.getExecutionProperties())
        Map general=new LinkedHashMap((Map)(execution.general ?: [:]))
        if(state.failureHandlingBefore.present) general.defaultFailureHandling=state.failureHandlingBefore.value
        else general.remove('defaultFailureHandling')
        execution.general=general
        RunConfiguration.setExecutionSetting([execution:execution])
    }
    @Keyword
    void start(int number) {
        Map state=NativeContext.ACTIVE.get()
        Support.check(state!=null,'No active native test case.')
        Support.check(!state.stepStopped,'TC stopped; subsequent business steps cannot run.')
        List<Map> steps=(List<Map>)state.steps
        Support.check(number>0 && number<=steps.size(),'Unknown step '+number)
        Support.check(state.activeStep==null,'Previous step did not complete.')
        Support.check(steps.take(number-1).every { Map row -> row.status=='PASSED' },'Previous step is not Pass.')
        Map row=steps[number-1]
        Support.check(row.status=='NOT_EXECUTED','Step cannot be retried in the same TC.')
        row.status='RUNNING';row.actual='Đang thực hiện.';row.started=System.nanoTime()
        state.activeStep=number
        KeywordUtil.logInfo('STEP '+number+': '+Support.redact(row.details))
    }
    @Keyword
    void passed(int number) {
        Map state=NativeContext.ACTIVE.get()
        Support.check(state!=null && !state.stepStopped && state.activeStep==number,'Only the running step may pass.')
        Map row=state.steps[number-1]
        row.status='PASSED';row.actual='Như mong đợi'
        row.durationMs=Math.round((System.nanoTime()-(row.remove('started') as long))/1_000_000d)
        state.activeStep=null
    }
    static String failureStatus(Throwable problem) {
        if(problem instanceof PreconditionMissing || problem.message?.contains('BLOCKED:')) return 'SUSPENDED'
        if(problem instanceof AssertionError || problem.class.simpleName.contains('StepFailed')) return 'FAILED'
        'CRASHED'
    }
    static void failed(Map state,Throwable problem) {
        if(state==null || problem==null || state.stepStopped) return
        Integer active=(Integer)state.activeStep
        String detail=Support.redact(problem.message ?: problem.class.simpleName)
        if(active!=null) {
            Map row=state.steps[active-1]
            row.status=failureStatus(problem);row.actual=detail
            row.durationMs=Math.round((System.nanoTime()-(row.remove('started') as long))/1_000_000d)
        } else {
            // Cleanup may fail between two business steps or after the last one.
            // Insert its observed failure before pending steps; never fail a step that did not start.
            int pending=state.steps.findIndexOf { Map row -> row.status=='NOT_EXECUTED' }
            int index=pending<0 ? state.steps.size() : pending
            state.steps.add(index,[number:index+1,details:pending<0 ? 'Hoàn tất TC và dọn tài nguyên QA.' : 'Khôi phục / hoàn tất hạ tầng trước step kế tiếp.',
                expected:'Đóng trình duyệt, khôi phục và dọn dữ liệu QA thành công.',status:failureStatus(problem),actual:detail])
            state.steps.eachWithIndex { Map row,int position -> row.number=position+1 }
            active=index+1
        }
        state.stepStopped=true;state.activeStep=null
        state.steps.findAll { Map row -> row.status=='NOT_EXECUTED' }.each { Map row ->
            row.actual='Không thực hiện vì step '+active+' không Pass.'
        }
    }
    static Throwable complete(Map state,Throwable problem) {
        if(problem!=null) { failed(state,problem);return problem }
        if(!state.steps.every { Map row -> row.status=='PASSED' }) {
            Throwable incomplete=new PreconditionMissing('TC kết thúc khi còn step chưa hoàn tất; không suy diễn Pass từ kết quả TC.')
            failed(state,incomplete)
            return incomplete
        }
        null
    }
}
