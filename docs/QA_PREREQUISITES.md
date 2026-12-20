# Dữ liệu QA và chạy lại các test thiếu điều kiện

## Phạm vi local

Ba tài khoản được cung cấp nằm trong `.local/accounts.json` với alias `qa_employee_001` đến `qa_employee_003`. Không ghi mật khẩu vào test, báo cáo hoặc Git. `.local/qa-fixture-pool.json` lưu ID được ghim và quyền sở hữu dữ liệu; cần giữ file này để tái sử dụng đúng account. Cả thư mục `.local` phải được Git ignore.

Không thay đổi permission mapping của SYSTEM_ADMIN, PARTNER_ADMIN, PARKING_MANAGER, EMPLOYEE, CUSTOMER. Runtime chặn request sửa mapping các role này. Các test gán quyền dùng role QA riêng và cleanup role sau test.

## Chuẩn bị điều kiện

Chạy `tools/Prepare-QaPrerequisites.ps1 -BackendEnvFile <đường dẫn .env backend local>`. Công cụ chỉ dùng API và Keycloak trên loopback; đọc service credential từ file được chỉ định, không ghi credential vào source hoặc log. Chỉ đặt mật khẩu/hoàn thành xác thực cho account `.invalid` do bộ QA sở hữu. Không reset mật khẩu tài khoản được cung cấp.

Luồng chuẩn bị tái sử dụng pool: kiểm tra 3 employee được cung cấp; tạo thêm 4 employee QA khi thiếu để đủ 7 người; tạo CUSTOMER QA riêng cho yêu cầu xóa rồi hủy; chuẩn bị vé QA có thẻ vật lý qua CASH giả lập local. Onboarding các employee được cung cấp phải được hoàn tất và phê duyệt trước. Vé QA sử dụng fixture UC11–20 hiện có, không tự lấy vé bất kỳ của khách.

## Test giao diện tạo điều kiện

`Test Cases/UseCases/UC09_QuanLyNhanVien/WebUI/TC_UC09_UI_002_ChuanBiHoSoNhanVienQa`: đăng nhập đối tác, tìm QA EMP 001, mở cập nhật, điền mã QA_EMP_001, lưu, đọc API xác nhận lưu đúng account. Các thao tác dùng keyword WebUI/WS chuẩn để hiển thị ở Manual.

## Lịch trực UC10

TC tạo bãi QA riêng, 3 template ca, cấu trúc khu/cổng, 6 quy tắc FIXED và 1 RELIEF. Bảy nhân viên được phân công TEMPORARY có ngày bắt đầu/kết thúc đúng tuần test; không chuyển khỏi bãi sẵn có. Có đủ người thay ngày nghỉ để sinh 21 ca DRAFT. Kiểm tra chặn sinh trùng tuần, chặn duyệt tuần kế tiếp chưa đủ 21 ca, chặn mở ca DRAFT và xác nhận trạng thái không đổi.

Cleanup hủy ca, vô hiệu roster, đóng cổng/khu/tầng/bãi QA. API hiện chưa có thao tác kết thúc trực tiếp employee-lot assignment; bản ghi TEMPORARY có hạn được giữ làm lịch sử trong bãi QA đã đóng. Không chỉnh database để xóa lịch sử.

## Suite chạy lại

Mở `Test Suites/QA_Setup/TS_QA_Prerequisites_Regression`, chọn profile `local`, Chrome thường và Run. Suite chạy tuần tự, mỗi TC dừng khi step không Pass, các TC khác vẫn tiếp tục; finally vẫn cleanup. Kết quả kiểm thử lấy từ Katalon, không từ công cụ bootstrap.

Ba TC UC17_API_013, UC17_API_014, UC17_API_015 được đánh dấu `requiresSepay`. Khi `.local/config.json` có `skipSepayTests: true` (mặc định), listener bỏ qua trước khi chạy và báo **Not Executed**, nêu lý do TEMP-SKIP-SEPAY. Không báo Pass giả và không thay đổi cấu hình SePay. Chỉ đặt false khi chủ động muốn chạy lại các luồng thanh toán tích hợp.

UC22 dùng `qaLostCardSubscriptionId`; UC30 dùng CUSTOMER QA riêng, ID được ghim và `qaDisposableDeletionAllowed`. Không dùng 3 account employee hoặc tài khoản vai trò gốc cho kịch bản xóa account.

## Các hợp đồng đã đối chiếu khi chạy hồi quy

- Báo mất thẻ trả về `data.lostCardReport`, cùng subscription/invoice; không đọc ID trực tiếp từ `data`.
- Account đang GRACE_PERIOD chỉ giữ quyền ACCOUNT_DELETION_READ_SELF và ACCOUNT_DELETION_CANCEL_SELF theo EffectiveAccountAccessPolicy. Tạo thêm yêu cầu bị chặn HTTP 403 tại tầng phân quyền; test xác nhận policy này, không giả định đi đến conflict 409 trong use case.
- Test từ chối gán quyền dùng ID role QA tạo mới trong URL trực tiếp. Token `${role}` cũ lấy CUSTOMER trong Support.expand, nên không dùng token đó cho thao tác ghi permission.
- Các ô React của test setup nhập bằng sendKeys để phát sinh sự kiện bàn phím và cập nhật state.
## Lần xác nhận 02/12/2026

Chạy thật bằng Katalon Studio 11.7.0, profile local, Chrome thường: suite QA_Setup/TS_QA_Prerequisites_Regression đạt 6 Pass, 0 Fail, 3 Not Executed do SePay. Cả sáu test không phụ thuộc SePay đều qua; không ghi nhận cleanup failure. Đã đọc lại API xác nhận thẻ vật lý được khôi phục ASSIGNED và yêu cầu xóa CUSTOMER QA đã CANCELLED.

Báo cáo: Reports/20261202_164313/QA_Setup/TS_QA_Prerequisites_Regression/20261202_164313/TemplateReport. Thư mục BugReports có đúng 3 báo cáo Not Executed cho các ca tạm bỏ qua. Kết quả này là suite hồi quy 9 TC; không phải một lần chạy lại toàn bộ 522 TC. Toàn bộ 522 script đã qua kiểm tra tĩnh Script/Manual.