# Script và Manual với keyword chuẩn

Các test giữ nguyên tên, TC ID, GUID, thư mục UC và các suite nghiệp vụ cũ. Script chứa từng hành động nghiệp vụ và assertion. Không còn dùng một dòng `CustomKeywords.'qa.Automation.runCase'(...)` để chạy cả ca.

## Cách xem và chạy

1. Mở đúng project `C:\DiskD\test_automation\VehicleManagement_Automation`.
2. Chọn **Project → Refresh (Ctrl+F5)** sau khi cập nhật file từ bên ngoài Studio. Lệnh này nạp và biên dịch lại Keywords; F5 riêng Tests Explorer có thể chỉ nạp lại danh sách file.
3. Mở TC dưới `Test Cases/UseCases/UCxx.../API` hoặc `WebUI`.
4. Trong **Script**, xem các lệnh `WebUI...`, `WS...` và `assert`. Chuyển sang **Manual**, mở rộng các nhóm `Try`, `For`, `If`, `Finally` để thấy các dòng tương ứng. Các nhóm điều khiển giữ kiểm tra điều kiện và cleanup; step không Pass dừng TC hiện tại.
5. Chọn profile `local`, chạy một TC hoặc suite hiện có bằng Chrome. Mỗi TC UI mở trình duyệt riêng và đóng trong `finally`; mặc định cấu hình local chạy headless. Suite chạy tuần tự.
6. Suite kỹ thuật `Test Suites/NativeMigration/TS_NativeMigration_Pilot` kiểm tra các dạng bước tiêu biểu. `TS_NativeMigration_All` chạy toàn bộ 521 TC.

## Trách nhiệm của các file

- `Scripts/UseCases/.../Script*.groovy`: luồng thực thi chính; sửa thứ tự thao tác, dữ liệu đầu vào và assertion tại đây.
- `Object Repository/WebUI/UCxx/.../*.rs`: locator CSS/XPath; có thể mở và chỉnh trong Studio như object được Spy/Record.
- `Object Repository/API/UCxx/*.rs`: request template của ca API đơn. `API/Shared/{GET,POST,PUT,PATCH,DELETE}` dùng cho các luồng nhiều request.
- `Include/data/UCxx_*.json`: danh mục, dữ liệu và nội dung mô tả cho báo cáo. Khi đổi nội dung nghiệp vụ trong Script, cập nhật mô tả/expected ở JSON để báo cáo đúng với test. JSON không còn tự điều khiển toàn bộ thao tác của TC.
- `Keywords/qa/NativeContext.groovy`: ngữ cảnh dữ liệu, đăng nhập HTTP dùng chung, che thông tin xác thực, cấu hình request/driver, khôi phục FE và cleanup. Helper chuẩn bị fixture vẫn dùng chung; các request và kiểm tra của luồng chính hiện trong Script.
- `Test Listeners/TemplateReportListener.groovy`: lấy kết quả TC từ Studio và xuất PDF/CSV theo template cũ, phân loại theo UC. Không suy diễn từng bước đều Pass từ kết quả chung của TC.

## Quy tắc giữ tính đúng đắn

- Giữ assertion và mã HTTP mong đợi. Lỗi sản phẩm tiếp tục là Failed; thiếu fixture vẫn là Blocked/Suspended trong báo cáo template.
- Tiền kiểm được phép phục hồi FE trước TC mới. Không retry TC đã có step không Pass; suite tiếp tục các TC khác.
- Dữ liệu tạo ra dùng tiền tố QA và cleanup trong `finally`. Không xóa các account người dùng cung cấp; UC30 chỉ chấp nhận tài khoản disposable theo điều kiện an toàn sẵn có.
- Giữ tài khoản/mật khẩu ở `.local` hoặc biến môi trường, không đặt trong Script, `.rs`, Git hay tài liệu.
- Dùng import tường minh. Bộ chuyển đổi Manual của Studio bỏ import wildcard; closure dùng tham số tường minh. Ép kiểu Groovy dùng `?.asType(Map/List)` khi cần để tránh lỗi cú pháp của bộ phân tích Studio.

## Runner và báo cáo

Các suite nghiệp vụ cũ vẫn chạy các TC có ID cũ, nhưng thực thi Script mới. Runner metadata cũ `tools/Run-UseCaseTests.groovy` từ chối ca đã chuyển đổi, vì chạy dispatcher cũ không chứng minh Script mới hoạt động. Dùng Katalon Studio để chạy native; không dùng kết quả SDK cũ thay cho kết quả Studio.

Xem PDF/CSV template ở thư mục `TemplateReport` của lần chạy và `Reports/Latest_ByUseCase/UCxx`. CSV giữ cấu trúc ô/dữ liệu; định dạng màu và gộp ô chỉ thể hiện trong PDF. Nhật ký kỹ thuật Katalon ghi kết quả từng keyword.

Các báo cáo lịch sử SDK giữ nguyên nguồn và thời điểm. Báo cáo native mới chỉ chứa kết quả của đúng lần chạy Studio đó.

## Kiểm tra Script/Manual khi bảo trì

Chạy `powershell -File .\tools\Validate-NativeScripts.ps1` ở thư mục project để kiểm tra vòng chuyển Script/Manual, số keyword, assertion và cấu trúc toán tử. Công cụ chỉ phân tích mã; không chạy test và không gọi web/API. Kết quả gọn được ghi vào `.local/migration/native-script-validation.json`.

Khi kiểm tra hành vi ứng dụng, chạy TC/suite bằng Studio. Các dòng **Binary Statement**, **Method Call Statement**, **Try**, **For**, **If** là các dòng điều khiển/ngữ cảnh hợp lệ; mở rộng nhóm để xem keyword WebUI/WS. API response và dữ liệu kiểm thử được khai báo bằng biến để các bước sau có thể kiểm tra riêng.
