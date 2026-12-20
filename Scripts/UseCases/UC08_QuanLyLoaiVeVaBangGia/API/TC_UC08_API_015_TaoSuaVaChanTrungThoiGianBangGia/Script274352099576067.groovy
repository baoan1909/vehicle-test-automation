import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling
import qa.NativeContext
import qa.Support
import qa.Automation
import qa.LastUseCaseScenarios
import qa.Workflows
import qa.UseCaseScenarios
import qa.UseCaseData
import qa.LastUseCaseData
import qa.Fixtures
import qa.LastFixtures
import qa.FrontendRecovery
import qa.PreconditionMissing
import org.openqa.selenium.Keys
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.TimeUnit
// Tạo/sửa/ngưng kế hoạch giá, chặn mã trùng và kỳ hiệu lực chồng lấn
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC08_API_015_TaoSuaVaChanTrungThoiGianBangGia')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-rules', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/catalog/price-rules')
    def _native5 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    WS.verifyResponseStatusCode(_native5, 200)
    CustomKeywords.'qa.StepTrace.passed'(3)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(4)
        WS.verifyElementPropertyValue(_native5, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(4)
        CustomKeywords.'qa.StepTrace.start'(5)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(5)
    }
    if (200 == 401) {
        assert NativeContext.header(_native5, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native5, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(6)
    def _native4 = _native3.body.data
    assert _native4 instanceof List : 'Response data must be a list.'
    CustomKeywords.'qa.StepTrace.passed'(6)
    CustomKeywords.'qa.StepTrace.start'(7)
    Map seed = _native4.find({ def it ->
    it.lifecycleStatus == 'ACTIVE'
    })
    if (!(seed)) {
        throw new PreconditionMissing('No active price rule available as an input template.')
    }
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    def _native6 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-plans/' + seed.pricePlanId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native7 = WS.sendRequest(_native6)
    def _native8 = NativeContext.wrap(_native7, '/catalog/price-plans/' + seed.pricePlanId)
    def _native9 = NativeContext.original(_native8)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WS.verifyResponseStatusCode(_native9, 200)
    CustomKeywords.'qa.StepTrace.passed'(10)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(11)
        WS.verifyElementPropertyValue(_native9, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(11)
        CustomKeywords.'qa.StepTrace.start'(12)
        assert _native8.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(12)
    }
    if (200 == 401) {
        assert NativeContext.header(_native9, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native9, 'success', false)
        assert _native8.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(13)
    Map oldPlan = _native8.body.data?.asType(Map)
    Map plan = f.newPlan(oldPlan)
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    assert plan.data.lifecycleStatus == 'DRAFT' : 'New price plan must begin in DRAFT.'
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    Map planBody = plan.payload + ['name' : 'QA Updated Price Plan']
    planBody.remove('appliesTo')
    def _native10 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', '/catalog/price-plans/' + plan.id, planBody, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    def _native11 = WS.sendRequest(_native10)
    def _native12 = NativeContext.wrap(_native11, '/catalog/price-plans/' + plan.id)
    def _native13 = NativeContext.original(_native12)
    CustomKeywords.'qa.StepTrace.passed'(16)
    CustomKeywords.'qa.StepTrace.start'(17)
    WS.verifyResponseStatusCode(_native13, 200)
    CustomKeywords.'qa.StepTrace.passed'(17)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(18)
        WS.verifyElementPropertyValue(_native13, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(18)
        CustomKeywords.'qa.StepTrace.start'(19)
        assert _native12.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(19)
    }
    if (200 == 401) {
        assert NativeContext.header(_native13, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native13, 'success', false)
        assert _native12.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(20)
    Map updated = _native12.body.data?.asType(Map)
    assert updated.name == planBody.name : 'Price plan update must persist.'
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    def _native14 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/catalog/price-plans', plan.payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(21)
    CustomKeywords.'qa.StepTrace.start'(22)
    def _native15 = WS.sendRequest(_native14)
    def _native16 = NativeContext.wrap(_native15, '/catalog/price-plans')
    def _native17 = NativeContext.original(_native16)
    CustomKeywords.'qa.StepTrace.passed'(22)
    CustomKeywords.'qa.StepTrace.start'(23)
    WS.verifyResponseStatusCode(_native17, 409)
    CustomKeywords.'qa.StepTrace.passed'(23)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native17, 'success', true)
        assert _native16.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native17, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(24)
        WS.verifyElementPropertyValue(_native17, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(24)
        CustomKeywords.'qa.StepTrace.start'(25)
        assert _native16.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(25)
    }
    CustomKeywords.'qa.StepTrace.start'(26)
    _native16.body.data
    def today = java.time.LocalDate.now(java.time.ZoneId.of('Asia/Ho_Chi_Minh'))
    def _native18 = !(!(oldPlan.lifecycleStatus == 'ACTIVE'))
    if (_native18) {
        _native18 = !(!(java.time.LocalDate.parse(oldPlan.effectiveFrom.toString()) <= today))
    }
    def _native20 = !(!(_native18))
    if (_native20) {
        def _native19 = !(!(!(oldPlan.effectiveTo)))
        if (!(_native19)) {
            _native19 = !(!(java.time.LocalDate.parse(oldPlan.effectiveTo.toString()) >= today))
        }
        _native20 = !(!(_native19))
    }
    if (!(_native20)) {
        throw new PreconditionMissing('The plan-overlap scenario requires an active plan whose effective period includes today.')
    }
    CustomKeywords.'qa.StepTrace.passed'(26)
    CustomKeywords.'qa.StepTrace.start'(27)
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', '/catalog/price-plans/' + plan.id + '/activate', null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(27)
    CustomKeywords.'qa.StepTrace.start'(28)
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, '/catalog/price-plans/' + plan.id + '/activate')
    def _native24 = NativeContext.original(_native23)
    CustomKeywords.'qa.StepTrace.passed'(28)
    CustomKeywords.'qa.StepTrace.start'(29)
    WS.verifyResponseStatusCode(_native24, 409)
    CustomKeywords.'qa.StepTrace.passed'(29)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native24, 'success', true)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(30)
        WS.verifyElementPropertyValue(_native24, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(30)
        CustomKeywords.'qa.StepTrace.start'(31)
        assert _native23.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(31)
    }
    CustomKeywords.'qa.StepTrace.start'(32)
    _native23.body.data
    def _native25 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-plans/' + plan.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(32)
    CustomKeywords.'qa.StepTrace.start'(33)
    def _native26 = WS.sendRequest(_native25)
    def _native27 = NativeContext.wrap(_native26, '/catalog/price-plans/' + plan.id)
    def _native28 = NativeContext.original(_native27)
    CustomKeywords.'qa.StepTrace.passed'(33)
    CustomKeywords.'qa.StepTrace.start'(34)
    WS.verifyResponseStatusCode(_native28, 200)
    CustomKeywords.'qa.StepTrace.passed'(34)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(35)
        WS.verifyElementPropertyValue(_native28, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(35)
        CustomKeywords.'qa.StepTrace.start'(36)
        assert _native27.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(36)
    }
    if (200 == 401) {
        assert NativeContext.header(_native28, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native28, 'success', false)
        assert _native27.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(37)
    Map preserved = _native27.body.data?.asType(Map)
    assert preserved.lifecycleStatus == 'DRAFT' : 'Rejected activation must preserve DRAFT state.'
    CustomKeywords.'qa.StepTrace.passed'(37)
    CustomKeywords.'qa.StepTrace.start'(38)
    def _native29 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'partner_admin', 'DELETE', '/catalog/price-plans/' + plan.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(38)
    CustomKeywords.'qa.StepTrace.start'(39)
    def _native30 = WS.sendRequest(_native29)
    def _native31 = NativeContext.wrap(_native30, '/catalog/price-plans/' + plan.id)
    def _native32 = NativeContext.original(_native31)
    CustomKeywords.'qa.StepTrace.passed'(39)
    CustomKeywords.'qa.StepTrace.start'(40)
    WS.verifyResponseStatusCode(_native32, 200)
    CustomKeywords.'qa.StepTrace.passed'(40)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(41)
        WS.verifyElementPropertyValue(_native32, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(41)
        CustomKeywords.'qa.StepTrace.start'(42)
        assert _native31.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(42)
    }
    if (200 == 401) {
        assert NativeContext.header(_native32, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native32, 'success', false)
        assert _native31.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(43)
    _native31.body.data
    def _native33 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/catalog/price-plans/' + plan.id, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(43)
    CustomKeywords.'qa.StepTrace.start'(44)
    def _native34 = WS.sendRequest(_native33)
    def _native35 = NativeContext.wrap(_native34, '/catalog/price-plans/' + plan.id)
    def _native36 = NativeContext.original(_native35)
    CustomKeywords.'qa.StepTrace.passed'(44)
    CustomKeywords.'qa.StepTrace.start'(45)
    WS.verifyResponseStatusCode(_native36, 200)
    CustomKeywords.'qa.StepTrace.passed'(45)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(46)
        WS.verifyElementPropertyValue(_native36, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(46)
        CustomKeywords.'qa.StepTrace.start'(47)
        assert _native35.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(47)
    }
    if (200 == 401) {
        assert NativeContext.header(_native36, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native36, 'success', false)
        assert _native35.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(48)
    Map inactive = _native35.body.data?.asType(Map)
    assert inactive.lifecycleStatus == 'INACTIVE' : 'Price plan deactivation must persist.'
    CustomKeywords.'qa.StepTrace.passed'(48)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
