# Chạy automation UC01 đến UC10

## 1. Nội dung đã được dựng

Project có 144 test case gốc Katalon, gồm 118 ca API/nghiệp vụ và 26 ca Web UI. Bốn test suite tổng hợp trong `Test Suites/UC01_UC10` chạy tuần tự và không dùng data binding ở cấp suite:

| Suite | Mục đích |
| --- | --- |
| `TS_UC01_UC10_Smoke` | 10 kiểm tra nhanh, đại diện cho 10 use case |
| `TS_UC01_UC10_All` | Toàn bộ 144 TC thuộc UC01–UC10 (API và WebUI) |
| `TS_UC01_UC10_API` | Toàn bộ 118 ca API, kiểm tra dữ liệu, phân quyền và vòng đời nghiệp vụ |
| `TS_UC01_UC10_WebUI` | 26 ca trình duyệt: form, xác thực 5 vai trò, danh sách, tìm kiếm và trang quản trị |

Một số ca nghiệp vụ gồm nhiều bước tạo/đọc/cập nhật và xác nhận dữ liệu được lưu. Danh sách chi tiết nằm trong [TEST_CASE_CATALOG.md](TEST_CASE_CATALOG.md); phạm vi và phần còn thiếu nằm trong [UC01_UC10_TEST_PLAN.md](UC01_UC10_TEST_PLAN.md).

Mỗi UC01–UC10 còn có thư mục suite riêng ngay trong `Test Suites/UC01_UC10/UCxx_...`, giống nhóm UC11–UC30. Trong mỗi thư mục: `TS_UCxx_All` chạy tất cả TC của UC, `TS_UCxx_API` chỉ chạy API, `TS_UCxx_WebUI` chỉ chạy UI. Các suite mới tham chiếu đúng TC/Script hiện có; không sao chép TC. Sau khi cập nhật file, chọn **Project → Refresh (Ctrl+F5)** trong Studio.

## 2. Chuẩn bị dịch vụ local

Các URL mặc định:

| Dịch vụ | URL |
| --- | --- |
| Web | `http://localhost:5173` |
| API | `http://localhost:8080/vehicle-management/api` |
| Keycloak | `http://localhost:8081/realms/vehicle-management` |

Khởi động backend cùng các dịch vụ mà ứng dụng cần. Kiểm tra frontend truy cập được trước khi chạy suite UI.

Dev server Vite trên máy đã xuất hiện lỗi `Unhandled error: ECONNRESET` và bị dừng trong lúc chạy trình duyệt. Bản frontend production build gọi API local trực tiếp được dùng để kiểm chứng lại UI. Để chuẩn bị cách chạy này, mở PowerShell tại thư mục project automation và chạy:

```powershell
.\tools\Start-TestFrontend.ps1 -FrontendPath "C:\DiskD\VehicleManagementProject\vehicle-management-frontend\vehicle_management_react"
```

Script build frontend vào `.local/frontend-dist` rồi phục vụ ở cổng 5173. Script chỉ đặt biến môi trường trong tiến trình đang chạy, không sửa `.env` hoặc source ứng dụng. Nếu cổng đã có dịch vụ, script dừng và thông báo để người chạy chọn môi trường phù hợp. Giữ terminal này hoạt động trong lúc chạy test.

## 3. Cấu hình tài khoản và trình duyệt

Thông tin đăng nhập được đọc từ `.local/accounts.json`, một file nằm ngoài Git. Bản cục bộ đã được cấu hình bằng các tài khoản được cung cấp. Khi chuyển project sang máy khác, sao chép `Include/config/accounts.example.json` thành `.local/accounts.json` và điền dữ liệu tại máy đó.

Các vai trò hỗ trợ: `customer`, `employee`, `parking_manager`, `partner_admin`, `system_admin`.

Có thể dùng biến môi trường để ghi đè từng tài khoản, ví dụ `QA_CUSTOMER_USERNAME`, `QA_CUSTOMER_PASSWORD`. Khi chạy trong Katalon, cũng hỗ trợ global variable `CUSTOMER_USERNAME`, `CUSTOMER_PASSWORD` và các biến tương ứng cho các vai trò còn lại; đặt biến mật khẩu là **Protected**.

File `.local/config.json` chứa cấu hình chạy:

```json
{
  "webBaseUrl": "http://localhost:5173",
  "apiBaseUrl": "http://localhost:8080/vehicle-management/api",
  "oidcAuthority": "http://localhost:8081/realms/vehicle-management",
  "oidcClientId": "vehicle-management-frontend",
  "timeoutSeconds": 30,
  "headless": true,
  "readyEmployeeId": null
}
```

`WEB_BASE_URL`, `API_BASE_URL`, `TIMEOUT` trong execution profile đang chọn được ưu tiên khi Katalon cung cấp các biến đó. Bộ helper nhận được cả TIMEOUT dạng số và chuỗi số trong profile local hiện có.

UI dùng Chrome và Selenium trong Katalon. Mỗi TC tạo một phiên với một tab, sau đó đóng trình duyệt trong `finally`; có kiểm tra giới hạn 10 tab. Chạy lần lượt các suite để duy trì giới hạn này.

Chrome trên máy là bản 158, khác driver 156 đi kèm Katalon. Driver 158 đã được đặt riêng ở `.local/drivers/chromedriver.exe`. Có thể đổi bằng biến `QA_CHROMEDRIVER` hoặc trường `chromeDriver` trong config. Khi Chrome đổi phiên bản lớn, cập nhật driver tương ứng.

Đặt `headless: false` để xem trình duyệt thao tác. Browser do keyword quản lý sử dụng Chrome theo config này; chọn Chrome khi chạy trong Studio.

## 4. Mở và chạy trong Katalon Studio

1. Mở `VehicleManagement_Automation.prj` tại thư mục project này.
2. Refresh Tests Explorer; nếu cây chưa cập nhật thì đóng và mở lại project. Mở lại editor đang có bản cũ trước khi chỉnh sửa TC đã được cập nhật.
3. Chọn execution profile `local`.
4. Mở `Test Suites/UC01_UC10/TS_UC01_UC10_Smoke`.
5. Nhấn Run, chọn Chrome và theo dõi Log Viewer.
6. Chạy suite API, sau đó suite WebUI.

Để chạy một TC, mở TC trong `Test Cases/UseCases/UCxx_.../API` hoặc `WebUI`, chuyển sang tab Script và nhấn Run. Script hiển thị từng thao tác bằng `WebUI`, `WS` và các assertion. Trong Manual, mở rộng các nhóm Try/For/If/Finally để xem bước tương ứng. Xem [hướng dẫn chuyển đổi](NATIVE_KEYWORD_MIGRATION.md).

## 5. Tìm và sửa logic kiểm thử

| File/thư mục | Nội dung |
| --- | --- |
| `Scripts/UseCases/.../Script*.groovy` | Luồng thực thi chính: từng keyword, dữ liệu và assertion |
| `Object Repository/WebUI` và `API` | Locator và request template chuẩn của Katalon |
| `Include/data/UCxx_*.json` | Danh mục TC, dữ liệu và nội dung mô tả cho báo cáo; cập nhật đồng bộ khi đổi nghiệp vụ trong Script |
| `Keywords/qa/NativeContext.groovy` | Ngữ cảnh, cấu hình, masking, chuẩn bị và cleanup; không điều phối toàn bộ luồng chính |
| `Keywords/qa/Automation.groovy` | Đọc danh mục JSON và logic dispatcher lịch sử; TC native không gọi runCase |
| `Keywords/qa/Authentication.groovy` | Xác thực API bằng Authorization Code + PKCE với Keycloak |
| `Keywords/qa/Support.groovy` | Cấu hình, HTTP, biến dữ liệu động và các phép kiểm tra dùng chung |
| `Keywords/qa/Fixtures.groovy` | Chuẩn bị và dọn dữ liệu QA |
| `Keywords/qa/Workflows.groovy` | Các luồng nhiều bước: tài khoản, vai trò, đối tác, sơ đồ, giá, nhân viên, ca trực |
| `Keywords/qa/Browser.groovy` | Chrome, bước chờ, locator, ảnh lỗi và đóng trình duyệt |

Các `${unique}`, `${uuid}`, `${lot}`, `${organization}` trong dữ liệu được thay bằng giá trị mới hoặc dữ liệu đọc từ API theo phạm vi cho phép. Mật khẩu thử nghiệm của tài khoản QA mới được tự sinh. Thông tin đăng nhập của 5 tài khoản chính không được viết vào script TC.

API không sử dụng password grant. Helper thực hiện PKCE và kiểm tra state, nguồn trang xác thực trước khi trao đổi code; token chỉ dùng trong bộ nhớ khi chạy.

### Dữ liệu được tách theo use case

Mỗi file trong `Include/data` chứa một mảng test case của đúng một use case. Tên file dùng cùng mã và tên thư mục UC trong Test Cases:

| File | Số test case |
| --- | ---: |
| [UC01_DangKyTaiKhoanKhachHang.json](../Include/data/UC01_DangKyTaiKhoanKhachHang.json) | 21 |
| [UC02_DangNhap.json](../Include/data/UC02_DangNhap.json) | 14 |
| [UC03_QuanLyTaiKhoanNguoiDung.json](../Include/data/UC03_QuanLyTaiKhoanNguoiDung.json) | 16 |
| [UC04_QuanLyVaiTroVaPhanQuyen.json](../Include/data/UC04_QuanLyVaiTroVaPhanQuyen.json) | 13 |
| [UC05_DangKyTroThanhDoiTac.json](../Include/data/UC05_DangKyTroThanhDoiTac.json) | 12 |
| [UC06_XetDuyetDangKyDoiTac.json](../Include/data/UC06_XetDuyetDangKyDoiTac.json) | 10 |
| [UC07_QuanLyBaiXeVaSoDoDoXe.json](../Include/data/UC07_QuanLyBaiXeVaSoDoDoXe.json) | 15 |
| [UC08_QuanLyLoaiVeVaBangGia.json](../Include/data/UC08_QuanLyLoaiVeVaBangGia.json) | 17 |
| [UC09_QuanLyNhanVien.json](../Include/data/UC09_QuanLyNhanVien.json) | 12 |
| [UC10_QuanLyCaTrucVaPhanCongNhanVien.json](../Include/data/UC10_QuanLyCaTrucVaPhanCongNhanVien.json) | 14 |

Khi sửa một kịch bản, mở file UC tương ứng và tìm theo `id`. Mã TC, GUID, dữ liệu và các điều kiện kiểm tra được giữ nguyên sau khi tách.

Keyword tự tìm các file theo mẫu `UCxx_*.json`, sắp xếp theo tên và nạp định nghĩa. Khi thêm use case mới, tạo file theo cùng quy ước; khi thêm TC mới, tạo cả Test Case/Script tương ứng và chọn vào suite cần chạy.

Các kiểm tra khi nạp dữ liệu sẽ báo lỗi nếu nội dung không phải mảng JSON, UC trong bản ghi không khớp tên file hoặc có mã TC trùng. Lưu file rồi chạy lại để nạp dữ liệu mới.

## 6. Đọc kết quả và xử lý ca bị chặn

- **PASSED**: các kiểm tra của ca đã đạt.
- **FAILED**: sai khác so với kết quả mong đợi, hoặc dọn dữ liệu không đạt.
- **BLOCKED**: thiếu dữ liệu tiền điều kiện hoặc có lỗi ứng dụng khác ngăn thiết lập ca.
- **ERROR**: lỗi thực thi chưa phải kết luận về nghiệp vụ.

Helper ghi các trạng thái trên trong `.local/results/run-*.jsonl`. Khi ca BLOCKED ném lỗi để dừng, Studio có thể hiển thị Failed/Error; đọc thông báo có tiền tố BLOCKED để phân loại. Không tính các ca này là đạt.

Log chẩn đoán chi tiết nằm trong `.local/errors`; ảnh chụp khi UI lỗi nằm trong `.local/screenshots`. Các file này và tài khoản local không được commit. Katalon vẫn ghi Log Viewer và report theo khả năng/cấu hình của Studio.

Xem [FINDINGS.md](FINDINGS.md) trước khi chạy toàn bộ: lỗi tạo bãi xe hiện chặn một số luồng phụ thuộc; lỗi khóa/ngưng tài khoản có thể làm bước dọn dữ liệu trả lỗi. Các fixture dùng tiền tố QA và email `@example.invalid`, có thể còn lưu ở trạng thái audit hoặc chờ xử lý.

TC cập nhật hồ sơ nhân viên cần `readyEmployeeId` của một nhân viên QA đã hoàn tất onboarding và có mã bắt đầu bằng `QA`. TC khôi phục các trường đã đổi trong `finally`. Tài khoản vừa cấp chưa có bản ghi nhân viên đầy đủ nên không tự đáp ứng tiền điều kiện này.

## 7. Phạm vi kiểm chứng

[VERIFICATION.md](VERIFICATION.md) ghi kết quả thực tế, môi trường và phương thức chạy. Biên dịch và chạy helper với SDK Java/Groovy/Selenium đi kèm Katalon là bằng chứng kiểm chứng logic; chỉ ghi đã chạy trực tiếp trong Katalon Studio khi có kết quả thực thi từ Studio.

Không suy ra toàn bộ use case đã được kiểm chứng chỉ từ việc tạo đủ thư mục hoặc một TC đạt. Các khoảng trống như nhận email, xác thực link, hồ sơ đủ điều kiện duyệt và đóng/mở ca đủ nhân sự được ghi rõ trong test plan.

## 8. Xuất CSV và PDF theo mẫu riêng

Project có thêm `TemplateReportListener` để tạo báo cáo giữ bố cục phiếu test case của workbook được cung cấp. Sau suite, mở thư mục `TemplateReport` trong report của lần chạy. Xem [TEMPLATE_REPORT.md](TEMPLATE_REPORT.md) để cấu hình metadata, lấy CSV/PDF và xuất lại các kết quả đã có.

Đây là bản xuất tùy chỉnh, có thể dùng cùng báo cáo chuẩn Katalon. Kết quả mới được ghi theo từng step: chỉ Pass mới đi tiếp; lỗi dừng TC hiện tại, suite tiếp tục các TC khác. Cleanup vẫn chạy. Xem [STEP_RESULTS.md](STEP_RESULTS.md).

## UC11 đến UC20 và tự phục hồi FE

Xem [UC11_UC20_TEST_PLAN.md](UC11_UC20_TEST_PLAN.md) để chạy 182 TC mới và 34 suite (4 suite toàn nhóm, 3 suite cho từng UC). `qa.FrontendRecovery` áp dụng cho UI của cả UC01–UC10 và UC11–UC20: dò HTTP/1.1, phục hồi FE local bằng helper, giữ bằng chứng; tiền kiểm có thể phục hồi FE trước TC mới, không retry TC đã có step không Pass.

Sau chuyển đổi, chạy các suite trong Studio. Runner SDK metadata cũ `tools/Run-UseCaseTests.ps1` từ chối TC native để tránh báo kết quả từ dispatcher cũ thay cho Script mới.
