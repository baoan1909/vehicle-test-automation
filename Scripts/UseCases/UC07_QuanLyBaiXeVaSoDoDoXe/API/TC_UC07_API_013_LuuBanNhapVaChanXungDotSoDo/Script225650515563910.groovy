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
// Lưu draft, từ chối revision cũ, giữ dữ liệu và hủy bản nháp
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC07_API_013_LuuBanNhapVaChanXungDotSoDo')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    Map s = Workflows.structure(f)
    CustomKeywords.'qa.StepTrace.passed'(1)
    CustomKeywords.'qa.StepTrace.start'(2)
    String path = '/parking/zones/' + s.zone.zoneId + '/layout/draft'
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(2)
    CustomKeywords.'qa.StepTrace.start'(3)
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, path)
    def _native4 = NativeContext.original(_native3)
    CustomKeywords.'qa.StepTrace.passed'(3)
    CustomKeywords.'qa.StepTrace.start'(4)
    WS.verifyResponseStatusCode(_native4, 201)
    CustomKeywords.'qa.StepTrace.passed'(4)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        CustomKeywords.'qa.StepTrace.start'(5)
        WS.verifyElementPropertyValue(_native4, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(5)
        CustomKeywords.'qa.StepTrace.start'(6)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(6)
    }
    if (201 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(7)
    Map draft = _native3.body.data?.asType(Map)
    assert draft.draftRevision != null : 'Draft must expose its optimistic-lock revision.'
    CustomKeywords.'qa.StepTrace.passed'(7)
    CustomKeywords.'qa.StepTrace.start'(8)
    Map payload = ['expectedDraftRevision' : draft.draftRevision, 'items' : [], 'elements' : []]
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', path, payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(8)
    CustomKeywords.'qa.StepTrace.start'(9)
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, path)
    def _native8 = NativeContext.original(_native7)
    CustomKeywords.'qa.StepTrace.passed'(9)
    CustomKeywords.'qa.StepTrace.start'(10)
    WS.verifyResponseStatusCode(_native8, 200)
    CustomKeywords.'qa.StepTrace.passed'(10)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(11)
        WS.verifyElementPropertyValue(_native8, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(11)
        CustomKeywords.'qa.StepTrace.start'(12)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(12)
    }
    if (200 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native8, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(13)
    Map saved = _native7.body.data?.asType(Map)
    assert saved.draftRevision > draft.draftRevision : 'Saving a layout must advance its revision.'
    CustomKeywords.'qa.StepTrace.passed'(13)
    CustomKeywords.'qa.StepTrace.start'(14)
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'PUT'), 'partner_admin', 'PUT', path, payload, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(14)
    CustomKeywords.'qa.StepTrace.start'(15)
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, path)
    def _native12 = NativeContext.original(_native11)
    CustomKeywords.'qa.StepTrace.passed'(15)
    CustomKeywords.'qa.StepTrace.start'(16)
    WS.verifyResponseStatusCode(_native12, 409)
    CustomKeywords.'qa.StepTrace.passed'(16)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(17)
        WS.verifyElementPropertyValue(_native12, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(17)
        CustomKeywords.'qa.StepTrace.start'(18)
        assert _native11.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(18)
    }
    CustomKeywords.'qa.StepTrace.start'(19)
    _native11.body.data
    def _native13 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(19)
    CustomKeywords.'qa.StepTrace.start'(20)
    def _native14 = WS.sendRequest(_native13)
    def _native15 = NativeContext.wrap(_native14, path)
    def _native16 = NativeContext.original(_native15)
    CustomKeywords.'qa.StepTrace.passed'(20)
    CustomKeywords.'qa.StepTrace.start'(21)
    WS.verifyResponseStatusCode(_native16, 200)
    CustomKeywords.'qa.StepTrace.passed'(21)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(22)
        WS.verifyElementPropertyValue(_native16, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(22)
        CustomKeywords.'qa.StepTrace.start'(23)
        assert _native15.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(23)
    }
    if (200 == 401) {
        assert NativeContext.header(_native16, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native16, 'success', false)
        assert _native15.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(24)
    Map current = _native15.body.data?.asType(Map)
    assert current.draftRevision == saved.draftRevision : 'Rejected stale write must preserve the latest draft.'
    CustomKeywords.'qa.StepTrace.passed'(24)
    CustomKeywords.'qa.StepTrace.start'(25)
    long discardRevision = current.draftRevision.longValue()
    def _native17 = NativeContext.request(findTestObject('API/Shared/' + 'DELETE'), 'partner_admin', 'DELETE', path + '?expectedDraftRevision=' + discardRevision, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(25)
    CustomKeywords.'qa.StepTrace.start'(26)
    def _native18 = WS.sendRequest(_native17)
    def _native19 = NativeContext.wrap(_native18, path)
    def _native20 = NativeContext.original(_native19)
    CustomKeywords.'qa.StepTrace.passed'(26)
    CustomKeywords.'qa.StepTrace.start'(27)
    WS.verifyResponseStatusCode(_native20, 200)
    CustomKeywords.'qa.StepTrace.passed'(27)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        CustomKeywords.'qa.StepTrace.start'(28)
        WS.verifyElementPropertyValue(_native20, 'success', true)
        CustomKeywords.'qa.StepTrace.passed'(28)
        CustomKeywords.'qa.StepTrace.start'(29)
        assert _native19.body.timestamp : 'Successful response must have timestamp.'
        CustomKeywords.'qa.StepTrace.passed'(29)
    }
    if (200 == 401) {
        assert NativeContext.header(_native20, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native20, 'success', false)
        assert _native19.body.message : 'Error response must have message.'
    }
    CustomKeywords.'qa.StepTrace.start'(30)
    _native19.body.data
    def _native21 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', path, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    CustomKeywords.'qa.StepTrace.passed'(30)
    CustomKeywords.'qa.StepTrace.start'(31)
    def _native22 = WS.sendRequest(_native21)
    def _native23 = NativeContext.wrap(_native22, path)
    def _native24 = NativeContext.original(_native23)
    CustomKeywords.'qa.StepTrace.passed'(31)
    CustomKeywords.'qa.StepTrace.start'(32)
    WS.verifyResponseStatusCode(_native24, 404)
    CustomKeywords.'qa.StepTrace.passed'(32)
    if (404 >= 200 && 404 < 300 && 404 != 204) {
        WS.verifyElementPropertyValue(_native24, 'success', true)
        assert _native23.body.timestamp : 'Successful response must have timestamp.'
    }
    if (404 == 401) {
        assert NativeContext.header(_native24, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (404 >= 400) {
        CustomKeywords.'qa.StepTrace.start'(33)
        WS.verifyElementPropertyValue(_native24, 'success', false)
        CustomKeywords.'qa.StepTrace.passed'(33)
        CustomKeywords.'qa.StepTrace.start'(34)
        assert _native23.body.message : 'Error response must have message.'
        CustomKeywords.'qa.StepTrace.passed'(34)
    }
    CustomKeywords.'qa.StepTrace.start'(35)
    _native23.body.data
    CustomKeywords.'qa.StepTrace.passed'(35)
    CustomKeywords.'qa.StepTrace.start'(36)
    def reopened = WS.sendRequest(_native1)
    WS.verifyResponseStatusCode(reopened, 201)
    Map initial = NativeContext.data(reopened)
    Map a = ['spaceCode':'QA-A01','vehicleTypeId':s.vehicle.vehicleTypeId,'x':5,'y':5,'width':4,'height':8,'rotation':0]
    Map b = a + ['spaceCode':'QA-A02','x':17]
    Map baseDraft = ['expectedDraftRevision':initial.draftRevision,'elements':[]]
    CustomKeywords.'qa.StepTrace.passed'(36)
    CustomKeywords.'qa.StepTrace.start'(37)
    Map duplicates = baseDraft + ['items':[a,b + ['spaceCode':'QA-A01']]]
    def duplicate = NativeContext.request(findTestObject('API/Shared/PUT'), 'partner_admin', 'PUT', path, duplicates, null, [:])
    def duplicateResponse = WS.sendRequest(duplicate)
    WS.verifyResponseStatusCode(duplicateResponse, 400)
    assert Support.parse(duplicateResponse.responseBodyContent).message.contains('Duplicate space code')
    CustomKeywords.'qa.StepTrace.passed'(37)
    CustomKeywords.'qa.StepTrace.start'(38)
    Map overlapping = baseDraft + ['items':[a,b + ['x':6]]]
    def overlap = NativeContext.request(findTestObject('API/Shared/PUT'), 'partner_admin', 'PUT', path, overlapping, null, [:])
    def overlapResponse = WS.sendRequest(overlap)
    WS.verifyResponseStatusCode(overlapResponse, 400)
    assert Support.parse(overlapResponse.responseBodyContent).message.contains('overlaps with space')
    CustomKeywords.'qa.StepTrace.passed'(38)
    CustomKeywords.'qa.StepTrace.start'(39)
    Map outside = baseDraft + ['items':[a,b + ['x':55]]]
    def outOfBounds = NativeContext.request(findTestObject('API/Shared/PUT'), 'partner_admin', 'PUT', path, outside, null, [:])
    def outsideResponse = WS.sendRequest(outOfBounds)
    WS.verifyResponseStatusCode(outsideResponse, 400)
    assert Support.parse(outsideResponse.responseBodyContent).message.contains('outside the level canvas')
    CustomKeywords.'qa.StepTrace.passed'(39)
    CustomKeywords.'qa.StepTrace.start'(40)
    def draftQuery = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', path, null, null, [:])
    def draftResponse = WS.sendRequest(draftQuery)
    WS.verifyResponseStatusCode(draftResponse, 200)
    assert NativeContext.data(draftResponse).draftRevision == initial.draftRevision
    Map valid = baseDraft + ['items':[a,b]]
    def validDraft = NativeContext.request(findTestObject('API/Shared/PUT'), 'partner_admin', 'PUT', path, valid, null, [:])
    def savedResponse = WS.sendRequest(validDraft)
    WS.verifyResponseStatusCode(savedResponse, 200)
    Map draftSaved = NativeContext.data(savedResponse)
    assert draftSaved.items.size() == 2
    CustomKeywords.'qa.StepTrace.passed'(40)
    CustomKeywords.'qa.StepTrace.start'(41)
    String layoutPath = '/parking/zones/' + s.zone.zoneId + '/layout'
    def publish = NativeContext.request(findTestObject('API/Shared/POST'), 'partner_admin', 'POST', layoutPath + '/publish', ['expectedDraftRevision':draftSaved.draftRevision], null, [:])
    def publishedResponse = WS.sendRequest(publish)
    WS.verifyResponseStatusCode(publishedResponse, 200)
    WS.verifyElementPropertyValue(publishedResponse, 'data.status', 'PUBLISHED')
    def readPublished = NativeContext.request(findTestObject('API/Shared/GET'), 'partner_admin', 'GET', layoutPath + '/published', null, null, [:])
    def persistedResponse = WS.sendRequest(readPublished)
    WS.verifyResponseStatusCode(persistedResponse, 200)
    Map layout = NativeContext.data(persistedResponse)
    assert layout.layoutVersionId == NativeContext.data(publishedResponse).layoutVersionId
    assert layout.items.collect { it.spaceCode }.toSet() == ['QA-A01','QA-A02'].toSet()
    CustomKeywords.'qa.StepTrace.passed'(41)
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
