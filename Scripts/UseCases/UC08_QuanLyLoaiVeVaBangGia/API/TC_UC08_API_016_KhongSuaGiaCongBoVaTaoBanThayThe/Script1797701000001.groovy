import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import qa.NativeContext
import qa.Support
import qa.Workflows
import qa.UseCaseScenarios
import qa.Fixtures
import qa.LastFixtures
import qa.PreconditionMissing
import qa.FrontendRecovery
import qa.LocalAcceptanceDb

def state = NativeContext.begin('TC_UC08_API_016_KhongSuaGiaCongBoVaTaoBanThayThe')
Throwable failure = null
String revisionPath = null
String revisionLot = null
Object revisionVersion = null
String revisions = '/catalog/revisions/PRICE_RULE'
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    Map lot = state.fixtures.newLot()
    Map seed = Support.list('partner_admin','/catalog/price-rules').find { it.lifecycleStatus == 'ACTIVE' }
    assert seed.pricePlanId && seed.vehicleTypeId && seed.ticketTypeId
    String root = '/catalog/price-rules'
    Map body = [parkingLotId:lot.id,pricePlanId:seed.pricePlanId,vehicleTypeId:seed.vehicleTypeId,ticketTypeId:seed.ticketTypeId,
        ruleName:'QA isolated published pricing',timeFrom:seed.timeFrom,timeTo:seed.timeTo,basePrice:12345,unit:seed.unit,lostCardFee:0,priority:0]
    Map draft = UseCaseScenarios.expect('partner_admin','POST',root,body,201)
    state.fixtures.track('rule',draft.priceRuleId)
    String path = root + '/' + draft.priceRuleId
    Map active = UseCaseScenarios.expect('partner_admin','PATCH',path + '/activate')
    assert active.lifecycleStatus == 'ACTIVE' && active.basePrice == 12345
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    Map changed = [ruleName:body.ruleName,timeFrom:body.timeFrom,timeTo:body.timeTo,basePrice:23456,
        unit:body.unit,lostCardFee:body.lostCardFee,priority:body.priority]
    def direct = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/PUT'),'partner_admin','PUT',path,changed))
    WS.verifyResponseStatusCode(direct,409)
    String message = Support.parse(direct.responseBodyContent).message
    assert message.contains('tạo bản nháp mới')
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def copy = WS.sendRequest(NativeContext.request(findTestObject('API/Shared/POST'),'partner_admin','POST',revisions,
        [sourceId:draft.priceRuleId,parkingLotId:lot.id]))
    WS.verifyResponseStatusCode(copy,200)
    Map proposed = NativeContext.data(copy)
    revisionPath = revisions + '/' + proposed.revisionId
    revisionVersion = proposed.revision
    revisionLot = lot.id
    assert proposed.state == 'DRAFT' && proposed.sourceId == draft.priceRuleId
    Map persisted = UseCaseScenarios.expect('partner_admin','GET',path)
    assert persisted.lifecycleStatus == 'ACTIVE' && persisted.basePrice == 12345
    CustomKeywords.'qa.StepTrace.passed'(3)
} catch (Throwable problem) {
    failure = problem
    throw NativeContext.failure(problem)
} finally {
    try {
        if (revisionPath != null) UseCaseScenarios.expect('partner_admin','POST',
            revisionPath + '/cancel?parkingLotId=' + revisionLot,[expectedRevision:revisionVersion,note:'QA cleanup'])
    } finally {
        NativeContext.finish(state, failure)
    }
}
