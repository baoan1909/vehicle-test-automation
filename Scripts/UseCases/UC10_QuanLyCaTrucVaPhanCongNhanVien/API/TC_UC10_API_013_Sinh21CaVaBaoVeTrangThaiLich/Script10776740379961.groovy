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
// Sinh đủ 21 ca DRAFT, chặn trùng tuần, chặn duyệt thiếu người và mở ca DRAFT
// Native Script/Manual: each business action/assertion is explicit.
'Khởi tạo ngữ cảnh và dữ liệu kiểm thử'
def nativeState = NativeContext.begin('TC_UC10_API_013_Sinh21CaVaBaoVeTrangThaiLich')
def spec = nativeState.spec
def fixtures = nativeState.fixtures
def f = fixtures
Throwable nativeFailure = null
try {
    Map lot = f.newLot()
    String monday = Support.nextMonday()
    Map schedule = ['parkingLotId' : lot.id, 'weekStartDate' : monday]
    def _native1 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/operations/work-schedules/generate-week', schedule, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native2 = WS.sendRequest(_native1)
    def _native3 = NativeContext.wrap(_native2, '/operations/work-schedules/generate-week')
    def _native4 = NativeContext.original(_native3)
    WS.verifyResponseStatusCode(_native4, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native4, 'success', true)
        assert _native3.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native4, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native4, 'success', false)
        assert _native3.body.message : 'Error response must have message.'
    }
    _native3.body.data
    [['MORNING', '00:00:00', '08:00:00'], ['AFTERNOON', '08:00:00', '16:00:00'], ['NIGHT', '16:00:00', '00:00:00']].each({ def values ->
    def _native5 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/operations/shift-templates', ['parkingLotId' : lot.id, 'shiftType' : values [ 0], 'name' : 'QA ' + values [ 0], 'startLocalTime' : values [ 1], 'endLocalTime' : values [ 2]], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native6 = WS.sendRequest(_native5)
    def _native7 = NativeContext.wrap(_native6, '/operations/shift-templates')
    def _native8 = NativeContext.original(_native7)
    WS.verifyResponseStatusCode(_native8, 201)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        WS.verifyElementPropertyValue(_native8, 'success', true)
        assert _native7.body.timestamp : 'Successful response must have timestamp.'
    }
    if (201 == 401) {
        assert NativeContext.header(_native8, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native8, 'success', false)
        assert _native7.body.message : 'Error response must have message.'
    }
    Map template = _native7.body.data?.asType(Map)
    f.track('template', template.shiftTemplateId)
    })
    def _native9 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/operations/work-schedules/generate-week', schedule, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native10 = WS.sendRequest(_native9)
    def _native11 = NativeContext.wrap(_native10, '/operations/work-schedules/generate-week')
    def _native12 = NativeContext.original(_native11)
    WS.verifyResponseStatusCode(_native12, 201)
    if (201 >= 200 && 201 < 300 && 201 != 204) {
        WS.verifyElementPropertyValue(_native12, 'success', true)
        assert _native11.body.timestamp : 'Successful response must have timestamp.'
    }
    if (201 == 401) {
        assert NativeContext.header(_native12, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (201 >= 400) {
        WS.verifyElementPropertyValue(_native12, 'success', false)
        assert _native11.body.message : 'Error response must have message.'
    }
    List shifts = _native11.body.data?.asType(List)
    shifts.each({ def it ->
    f.track('shift', it.shiftId)
    })
    assert shifts.size() == 21 : 'Generation must produce 21 shifts across seven days.'
    assert shifts.every({ def it ->
    def _native13 = !(!(it.status == 'DRAFT'))
    if (_native13) {
        _native13 = !(!(it.parkingLotId == lot.id))
    }
    _native13
    }) : 'Generated shifts must remain DRAFT in the selected lot.'
    assert shifts.collect({ def it ->
    it.shiftDate
    }).toSet().size() == 7 : 'Generated shifts must cover exactly seven days.'
    def _native14 = NativeContext.request(findTestObject('API/Shared/' + 'POST'), 'partner_admin', 'POST', '/operations/work-schedules/generate-week', schedule, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native15 = WS.sendRequest(_native14)
    def _native16 = NativeContext.wrap(_native15, '/operations/work-schedules/generate-week')
    def _native17 = NativeContext.original(_native16)
    WS.verifyResponseStatusCode(_native17, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native17, 'success', true)
        assert _native16.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native17, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native17, 'success', false)
        assert _native16.body.message : 'Error response must have message.'
    }
    _native16.body.data
    def _native18 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', '/operations/work-schedules/approve-week', schedule, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native19 = WS.sendRequest(_native18)
    def _native20 = NativeContext.wrap(_native19, '/operations/work-schedules/approve-week')
    def _native21 = NativeContext.original(_native20)
    WS.verifyResponseStatusCode(_native21, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native21, 'success', true)
        assert _native20.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native21, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native21, 'success', false)
        assert _native20.body.message : 'Error response must have message.'
    }
    _native20.body.data
    def _native22 = NativeContext.request(findTestObject('API/Shared/' + 'PATCH'), 'partner_admin', 'PATCH', '/operations/shifts/' + shifts [ 0].shiftId + '/open', ['openingCash' : 0, 'note' : 'QA invalid draft opening'], null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native23 = WS.sendRequest(_native22)
    def _native24 = NativeContext.wrap(_native23, '/operations/shifts/' + shifts [ 0].shiftId + '/open')
    def _native25 = NativeContext.original(_native24)
    WS.verifyResponseStatusCode(_native25, 409)
    if (409 >= 200 && 409 < 300 && 409 != 204) {
        WS.verifyElementPropertyValue(_native25, 'success', true)
        assert _native24.body.timestamp : 'Successful response must have timestamp.'
    }
    if (409 == 401) {
        assert NativeContext.header(_native25, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (409 >= 400) {
        WS.verifyElementPropertyValue(_native25, 'success', false)
        assert _native24.body.message : 'Error response must have message.'
    }
    _native24.body.data
    def _native26 = NativeContext.request(findTestObject('API/Shared/' + 'GET'), 'partner_admin', 'GET', '/operations/shifts/' + shifts [ 0].shiftId, null, null, [:])
    'G\u1EEDi HTTP b\u1EB1ng keyword chu\u1EA9n; gi\u1EEF nguy\u00EAn vai tr\u00F2, URL v\u00E0 d\u1EEF li\u1EC7u.'
    def _native27 = WS.sendRequest(_native26)
    def _native28 = NativeContext.wrap(_native27, '/operations/shifts/' + shifts [ 0].shiftId)
    def _native29 = NativeContext.original(_native28)
    WS.verifyResponseStatusCode(_native29, 200)
    if (200 >= 200 && 200 < 300 && 200 != 204) {
        WS.verifyElementPropertyValue(_native29, 'success', true)
        assert _native28.body.timestamp : 'Successful response must have timestamp.'
    }
    if (200 == 401) {
        assert NativeContext.header(_native29, 'WWW-Authenticate')?.toLowerCase(Locale.ROOT)?.contains('bearer') : '401 must include a Bearer challenge.'
    } else if (200 >= 400) {
        WS.verifyElementPropertyValue(_native29, 'success', false)
        assert _native28.body.message : 'Error response must have message.'
    }
    Map persisted = _native28.body.data?.asType(Map)
    assert persisted.status == 'DRAFT' : 'Rejected operation must preserve shift state.'
} catch (Throwable problem) {
    nativeFailure = problem
    throw NativeContext.failure(problem)
} finally {
    NativeContext.finish(nativeState, nativeFailure)
}
