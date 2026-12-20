import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.Keys
import qa.AcceptanceAdmissionLimits
import qa.AcceptanceCustomerData
import qa.AcceptanceDesktop
import qa.AcceptanceOcrReview
import qa.AcceptanceWorkforce
import qa.LocalAcceptanceDb
import qa.NativeContext
import qa.Support
import qa.UseCaseScenarios
import java.nio.file.Files
import java.time.Instant

def state = NativeContext.begin('TC_UC18_UI_004_XacNhanBienSoOcrTheoQuyen')
Throwable failure = null
List assignments = []
List bindings = []
Map shift = null
Map work = null
Map card = null
File media = null
boolean browserOpen = false
String plate = 'QA' + UUID.randomUUID().toString().replace('-','').substring(0,8).toUpperCase(Locale.ROOT)
String reason = 'QA: nhân viên xác nhận định dạng biển số qua OCR'
try {
    CustomKeywords.'qa.StepTrace.start'(1)
    LocalAcceptanceDb.requireLocal()
    File photo = AcceptanceOcrReview.sourcePhoto()
    NativeContext.frontend(state.id.toString())
    work = AcceptanceWorkforce.openingFixture(state.fixtures,Instant.now().plusSeconds(360),assignments)
    Map deny = work.staff[0]
    Map allow = work.staff[1]
    Instant starts = Instant.now().plusSeconds(10)
    shift = AcceptanceWorkforce.createScheduledShift(state.fixtures,work.lot,work.gate,deny,starts,allow,300)
    String shiftPath = '/operations/shifts/' + shift.shiftId
    long delay = java.time.Duration.between(Instant.now(),starts).toMillis()
    if (delay > 0) Thread.sleep(delay+500)
    Map opened = UseCaseScenarios.expect('partner_admin','PATCH',shiftPath+'/open',[openingCash:0,note:'QA OCR'])
    assert opened.status == 'OPEN'
    List operatorReads = ['PARKING_SCOPE_ASSIGNED','PARKING_LOT_READ_ALL','PARKING_SPACE_READ_ALL','DEVICE_READ_ALL']
    AcceptanceWorkforce.applyCheckInRole(state.fixtures,deny,false,bindings,operatorReads,false)
    AcceptanceWorkforce.applyCheckInRole(state.fixtures,allow,true,bindings,operatorReads,false)
    assert Support.list(deny.alias,'/parking/parking-lots?status=ACTIVE').any { it.parkingLotId == work.lot.parkingLotId }
    assert Support.list(allow.alias,'/parking/parking-lots?status=ACTIVE').any { it.parkingLotId == work.lot.parkingLotId }
    Map input = AcceptanceAdmissionLimits.request(state.fixtures,work.setup,work.setup.inbound.laneId)
    card = input.card
    media = AcceptanceOcrReview.cameraFromPhoto(photo)
    CustomKeywords.'qa.StepTrace.passed'(1)

    for (Map actor : [[worker:deny,permitted:false],[worker:allow,permitted:true]]) {
        if (actor.permitted) {
            CustomKeywords.'qa.StepTrace.start'(3)
        } else {
            CustomKeywords.'qa.StepTrace.start'(2)
        }
        Map account = NativeContext.account(actor.worker.alias)
        NativeContext.configureDriver()
        AcceptanceOcrReview.configureCamera(media)
        WebUI.openBrowser('')
        browserOpen = true
        NativeContext.setViewport(1440,1000)
        WebUI.navigateToUrl(Support.web()+'/login')
        WebUI.waitForElementVisible(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),Support.timeout())
        WebUI.setText(findTestObject('WebUI/UC02/login/input_EmailDangNhap'),account.username.toString())
        WebUI.sendKeys(findTestObject('WebUI/UC02/login/input_MatKhauDangNhap'),account.password.toString())
        WebUI.click(findTestObject('WebUI/UC02/login/btn_DangNhap'))
        assert AcceptanceCustomerData.awaitBrowserSession()
        WebUI.navigateToUrl(Support.web()+'/admin/swipe?mode=check-in')
        def lotButton = AcceptanceDesktop.css('Bãi xe vận hành','button[aria-label="Chọn bãi xe vận hành"]')
        WebUI.waitForElementVisible(lotButton,Support.timeout())
        WebUI.click(lotButton)
        def lot = AcceptanceDesktop.xpath('Bãi QA',AcceptanceOcrReview.buttonContaining(AcceptanceOcrReview.lotLabel(work.lot)))
        WebUI.waitForElementVisible(lot,Support.timeout())
        WebUI.click(lot)
        def laneButton = AcceptanceDesktop.css('Làn xe','button[aria-label="Chọn làn xe"]')
        WebUI.click(laneButton)
        def lane = AcceptanceDesktop.xpath('Làn vào QA',AcceptanceOcrReview.buttonContaining(AcceptanceOcrReview.laneLabel(work.setup.inbound)))
        WebUI.waitForElementVisible(lane,Support.timeout())
        WebUI.click(lane)
        def uid = AcceptanceDesktop.css('Thẻ QA','input[placeholder="Quẹt hoặc nhập UID thẻ"]')
        WebUI.setText(uid,card.uid.toString())
        assert AcceptanceOcrReview.awaitOcrReview() : 'Camera phải gửi ảnh thật và giao diện phải hiển thị kết quả OCR.'
        def license = AcceptanceDesktop.xpath('Biển số','//label[.//span[normalize-space(.)="Biển số"]]//input')
        assert WebUI.getAttribute(license,'value').trim() : 'OCR chưa nhận được biển số từ ảnh '+photo.name
        WebUI.sendKeys(license,Keys.chord(Keys.CONTROL,'a')+plate)
        assert WebUI.getAttribute(license,'value') == plate : 'Biển số QA phải thay thế toàn bộ kết quả OCR.'
        WebUI.sendKeys(license,Keys.chord(Keys.TAB))
        def review = AcceptanceDesktop.xpath('Đã hiệu chỉnh kết quả OCR',
            '//*[self::span or self::p][normalize-space(.)="Biển số đã được chỉnh sửa thủ công."]')
        assert WebUI.waitForElementVisible(review,Support.timeout())
        def note = AcceptanceDesktop.css('Ghi chú','textarea[placeholder="Nhập ghi chú nếu có..."]')
        WebUI.setText(note,reason)
        def confirm = AcceptanceDesktop.xpath('Xác nhận check-in','//button[normalize-space(.)="Xác nhận check-in"]')
        WebUI.waitForElementClickable(confirm,Support.timeout())
        WebUI.click(confirm)

        if (actor.permitted) {
            def accepted = AcceptanceDesktop.xpath('Thông báo tạo phiên', '//*[self::span or self::p or self::div][normalize-space(.)="Check-in thành công"]')
            assert WebUI.waitForElementVisible(accepted,Support.timeout())
        } else {
            def denied = AcceptanceDesktop.xpath('Thông báo thiếu quyền', '//*[self::span or self::p or self::div][normalize-space(.)="Bạn không có quyền thực hiện thao tác này"]')
            assert WebUI.waitForElementVisible(denied,Support.timeout())
            assert AcceptanceAdmissionLimits.openSessions('partner_admin',plate).isEmpty()
        }
        WebUI.closeBrowser()
        browserOpen = false
        if (actor.permitted) {
            CustomKeywords.'qa.StepTrace.passed'(3)
        } else {
            CustomKeywords.'qa.StepTrace.passed'(2)
        }
    }

    CustomKeywords.'qa.StepTrace.start'(4)
    List visits = AcceptanceAdmissionLimits.openSessions('partner_admin',plate)
    assert visits.size()==1
    Map visit = visits.first()
    assert visit.parkingLotId == work.lot.parkingLotId
    Map audit = LocalAcceptanceDb.readQaOcrCheckIn(visit.parkingSessionId,plate,work.lot.parkingLotId,card.cardId)
    assert audit.count == 1 && audit.actor == allow.accountId
    assert audit.eventTime && audit.note == reason && audit.allImages == true
    CustomKeywords.'qa.StepTrace.passed'(4)
} catch (Throwable problem) {
    failure=problem
    throw NativeContext.failure(problem)
} finally {
    try {
        try {
            if (browserOpen) WebUI.closeBrowser()
        } finally {
            try {
                if (media) Files.deleteIfExists(media.toPath())
            } catch (java.io.IOException cleanupProblem) {
                state.fixtures.cleanupFailures.add('Không dọn được khung camera tạm của ca QA.')
            }
        }
    } finally {
        try {
            if (card) {
                List visits = AcceptanceAdmissionLimits.openSessions('partner_admin',plate)
                visits.findAll { it.parkingLotId == work.lot.parkingLotId }.each { visit ->
                    LocalAcceptanceDb.closeSyntheticVisit(visit.parkingSessionId,plate,work.lot.parkingLotId,card.cardId)
                }
            }
            if (shift) {
                AcceptanceWorkforce.closeQaShift(state.fixtures,shift.shiftId)
            }
        } finally {
            try {
                bindings.each { LocalAcceptanceDb.restoreDisposableRole(it) }
            } finally {
                try {
                    assignments.each { LocalAcceptanceDb.endTemporaryQaAssignment(it) }
                } finally {
                    NativeContext.finish(state,failure)
                }
            }
        }
    }
}
