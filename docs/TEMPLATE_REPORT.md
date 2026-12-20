# Báo cáo CSV và PDF theo mẫu test case

## Bố cục và dữ liệu báo cáo

Bộ xuất này dựa trên mẫu `TestCase Quản lý Bãi Gửi Xe.xlsx` được cung cấp: mỗi phiếu có Test Case ID, mô tả, người tạo/duyệt, phiên bản, QA Tester’s Log, điều kiện tiên quyết, dữ liệu test và bảng Test Scenario.

Kết quả được lấy từ chính lượt chạy Katalon. Các mã BA_001... và kết quả trong workbook mẫu chỉ dùng để tham chiếu bố cục; không được chép thành kết quả của bộ automation.

Mỗi lượt xuất tạo:

| File | Nội dung |
| --- | --- |
| `TestCases.csv` | CSV tổng hợp có đủ 15 cột tương ứng nội dung mẫu; mỗi dòng là một step của TC; lặp metadata TC để dễ lọc |
| `TestCases.pdf` | Phiếu báo cáo cho từng TC giữ bố cục các khối theo mẫu; dùng xanh/xám dễ đọc và màu trạng thái riêng; bắt đầu mỗi TC ở một trang mới |
| `csv/TC_UCxx_UI_001.csv` | CSV riêng cho từng TC, giữ vị trí các khối dữ liệu theo lưới 11 cột của mẫu; số hàng đúng bằng các step được hiển thị, kết thúc ở step đầu tiên không Pass |
| `manifest.json` | Suite, thời điểm xuất, số ca, thống kê trạng thái và danh sách file |
| `details/*.txt` | Log lỗi đầy đủ của TC; PDF/CSV chỉ hiển thị thông báo ngắn để giữ phiếu dễ đọc |

CSV dùng UTF-8 có BOM để Excel đọc tiếng Việt. CSV chỉ lưu dữ liệu và vị trí hàng/cột; màu, font, ô gộp và độ rộng cột thuộc bản PDF. Có thể mở CSV tổng hợp trong Excel hoặc nhập bằng Data → From Text/CSV và chọn dấu phẩy nếu máy dùng dấu phân cách khác.

Các nhãn được giữ theo mẫu:

```text
Test Case ID
Test Case Description
Created By / Reviewed By / Version
QA Tester’s Log
Tester's Name / Date Tested / Test Case Status
Prerequisites: / Test Data
Step # / Step Details / Expected Results / Actual Results / trạng thái
```

## Tự xuất sau khi chạy Test Suite

1. Đóng và mở lại project để Katalon nhận listener và thư viện PDF trong `Drivers`.
2. Chọn execution profile `local` và chạy một Test Suite như bình thường.
3. Sau khi suite hoàn tất, listener tạo thư mục `TemplateReport` bên trong thư mục report của lần chạy đó.
4. Tìm đường dẫn `Template CSV:` và `Template PDF:` trong Console/Log Viewer, hoặc mở `Reports` để lấy file.

Không cần cài thêm Basic Report để dùng bộ xuất tùy chỉnh này. Báo cáo chuẩn của Katalon vẫn được giữ lại.

### Mở đúng PDF có layout mẫu

Nút **Result → Export report → PDF** thuộc bộ xuất chuẩn của Katalon, nên vẫn tạo bố cục mặc định. Listener không thay thế nút này.

Sau mỗi lần xuất theo mẫu, mở **`Reports/Latest_TemplateReport.pdf`** để xem bản xuất gần nhất. CSV tương ứng là **`Reports/Latest_TemplateReport.csv`**. File **`Reports/Latest_TemplateReport.json`** ghi suite và đường dẫn bản lưu của lần xuất đó.

Bản lưu đầy đủ vẫn nằm trong **`TemplateReport/TestCases.pdf`** của từng lần chạy. Trong Console có dòng **`OPEN CUSTOM LAYOUT PDF:`** chỉ đúng file PDF mẫu. Nếu đang mở file Latest và ứng dụng xem PDF khóa file, đóng file đó rồi xuất lại; bản lưu theo lần chạy vẫn được giữ.

Thư viện `Drivers/openpdf-1.3.43.jar` được lấy nguyên bản từ bộ cài Katalon 11.7.0, kèm thông tin giấy phép. Katalon nạp thư viện trong Drivers khi mở lại project; không cần tải thư viện qua mạng để xuất báo cáo.

Listener chỉ thu thập kết quả trong suite hiện tại. Lỗi xuất báo cáo được ghi warning riêng; không được chuyển kết quả chức năng của TC từ thất bại sang đạt.

## Xuất lại từ một lượt chạy đã có

Mở PowerShell tại thư mục project automation:

```powershell
.\tools\Export-TemplateReport.ps1
```

Lệnh chọn `JUnit_Report.xml` mới nhất và xuất vào `TemplateReport` cạnh file đó. Có thể chỉ định lượt chạy khác:

```powershell
.\tools\Export-TemplateReport.ps1 -ReportDirectory "C:\duong-dan\thu-muc-chua-JUnit_Report.xml"
```

`ReportDirectory` là đường dẫn thư mục, không phải đường dẫn file XML. Nếu Katalon được cài ở nơi khác, thêm `-KatalonHome "C:\duong-dan\KS-11.7.0"`.

Cũng có thể tạo một TC phục vụ xuất báo cáo và gọi:

```groovy
CustomKeywords.'qa.TemplateReport.exportLatestSuite'()
```

Chạy TC xuất báo cáo riêng sau khi suite đã hoàn tất; không đưa TC này vào chính suite muốn xuất để tránh chọn nhầm báo cáo đang ghi dở.

## Điền thông tin người thực hiện

Sửa `Include/config/report-template.json`:

```json
{
  "enabled": true,
  "createdBy": "Tên người viết test",
  "reviewedBy": "Tên người duyệt đã xác nhận",
  "testerName": "Tên người chạy test",
  "version": "1.0",
  "fontPath": "C:/Windows/Fonts/arial.ttf",
  "boldFontPath": "C:/Windows/Fonts/arialbd.ttf"
}
```

Thông tin chưa được cung cấp sẽ hiển thị `Chưa khai báo`. Tên người tạo/duyệt trong workbook tham chiếu không tự được áp dụng cho các TC automation mới. Đặt `enabled` thành `false` để tắt tự xuất.

PDF nhúng font Arial để giữ tiếng Việt. Nếu máy dùng đường dẫn font khác, cập nhật hai trường font. Mật khẩu/token trong dữ liệu test được che; tài khoản cục bộ và các giá trị cấu hình nhạy cảm không được chèn vào báo cáo.

## Cách hiểu kết quả và mức chi tiết

| Trạng thái thực thi | Trạng thái trong mẫu |
| --- | --- |
| PASSED | Pass |
| FAILED | Fail |
| BLOCKED hoặc lỗi có thông báo BLOCKED | Suspended |
| ERROR | Crashed |
| SKIPPED, INCOMPLETE, chưa chạy | Not Executed |

Mỗi thao tác nghiệp vụ đã được chia thành một **step logic** trong Script. Mỗi step có dòng riêng gồm Step Details, Expected Results, Actual Results và trạng thái.

- Step Pass: Actual Results chỉ ghi **Như mong đợi**; chạy step kế tiếp.
- Step Fail / Suspended / Crashed: ghi lý do ngắn và đường dẫn log đầy đủ. Dừng các step nghiệp vụ sau của TC; báo cáo kết thúc tại dòng không Pass và không hiển thị các step phía sau. Full evidence vẫn giữ kế hoạch chưa chạy để truy vết.
- Cleanup trong `finally` vẫn chạy. Nếu mọi step nghiệp vụ đều Pass nhưng cleanup lỗi, báo cáo thêm một dòng lỗi hoàn tất/dọn QA riêng.
- Suite **tiếp tục TC khác**. Không retry TC đã lỗi; FE chỉ được kiểm tra/phục hồi ở tiền kiểm trước khi TC mới bắt đầu.

`Include/steps/UC01.json` … `UC30.json` lưu mô tả và mong đợi theo UC. Script đặt các mốc `qa.StepTrace.start(n)` / `passed(n)` quanh các thao tác và assertion thực. Kết quả của lần chạy được listener lưu vào `TemplateReport/execution-results.json`, đưa vào manifest và dùng lại khi xuất từ JUnit cùng thư mục lượt chạy.

Nhật ký cũ chỉ có kết quả toàn TC vẫn được xuất thành một dòng tổng hợp. Không thể khôi phục kết quả từng step nếu lượt chạy đó chưa ghi dữ liệu step. Xem [STEP_RESULTS.md](STEP_RESULTS.md) để biết cách chạy và bảo trì.

## Báo cáo riêng từng UC từ bộ mở rộng

Bộ xuất hiện tạo thêm `TemplateReport/ByUseCase/UCxx/TestCases.pdf` và `TestCases.csv`, với cùng phiếu/layout đã chọn. Bản dễ mở nằm tại `Reports/Latest_ByUseCase/UCxx/`; có cả CSV từng phiếu và log chi tiết liên quan. Báo cáo ghi nguồn thực thi Studio hoặc SDK; mỗi dòng Actual Results biểu diễn kết quả step thực tế trong lượt chạy mới; lịch sử thiếu dữ liệu step giữ nguyên kết quả tổng hợp.

Footer góc trái của PDF không còn tên suite/múi giờ; số trang góc phải vẫn giữ. Mẫu bug report và bộ xuất loại bỏ dòng ghi công getmarker ở footer. Các thay đổi áp dụng cho lần xuất mới; các báo cáo lịch sử thiếu trace không được suy diễn thành kết quả của từng hành động mới.

Báo cáo Word trong `TemplateReport/BugReports` được tạo cho TC Fail, Not Executed, Suspended và Crashed. Mỗi file có ô Test Case Status đúng với kết quả nguồn; Pass không tạo báo cáo. Xem [BUG_REPORTS.md](BUG_REPORTS.md).
