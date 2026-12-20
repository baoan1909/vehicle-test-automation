# Báo cáo tự động cho TC không Pass

Katalon tự xuất **một file Word cho mỗi TC Fail, Not Executed, Suspended hoặc Crashed**, theo layout của file BugReportTemplate được cung cấp. Bảng gồm ID number, Test Case Status, Name, Reporter, Submit Date, Summary, URL, Screenshot, Platform, Operating System, Browser, Severity, Assigned to, Priority; bên dưới giữ Description, Steps to reproduce, Expected result, Actual result, Notes.

## Sau khi chạy test

1. Chọn **Project → Refresh (Ctrl+F5)** để Studio nạp lại Keywords và Test Listener.
2. Chạy TC riêng hoặc Test Suite như trước với profile `local`.
3. Với mỗi TC không Pass, mở `Reports/<lượt chạy>/.../<lần thực thi>/TemplateReport/BugReports/index.html`.
4. Chọn báo cáo theo UC, ví dụ `UC18/BUG_UC18_API_010.docx`. File `.evidence.json` cùng tên ghi TC nguồn, thời điểm, kết quả thực tế, bước tái hiện và log lỗi đã che thông tin xác thực.

Bug report được tạo ngay ở `AfterTestCase`, không cần chờ suite hoàn thành. Khi suite xuất báo cáo PDF/CSV, danh sách bug được đối chiếu lại. Không cần cài plugin Word/Basic Report và không cần mở Word để Katalon sinh DOCX.

## Quy tắc chọn kết quả

| Kết quả nguồn | Test Case Status trên Word / index |
|---|---|
| `FAILED`, `FAIL` | Fail |
| `NOT_EXECUTED`, `SKIPPED` hoặc TC bật trong suite nhưng không có bản ghi JUnit | Not Executed |
| `BLOCKED`, `SUSPENDED` hoặc lỗi có tiền tố `BLOCKED:` | Suspended |
| `ERROR`, `CRASHED` | Crashed |
| `PASSED`, `PASS` | Không tạo báo cáo |

Trạng thái chuẩn hóa nằm ở `status` của index/evidence và ô **Test Case Status** trong Word. Trạng thái gốc vẫn giữ trong `evidence.result.status` / `observedStatus`, không đổi Suspended thành Fail. Suspended/Not Executed/Crashed cần được triage; việc tạo tài liệu không tự khẳng định đó là lỗi chức năng ứng dụng.

- Một TC chỉ có một báo cáo trong mỗi thư mục lượt chạy. Xuất lặp không tạo bản trùng. Nếu cùng TC được cập nhật thành Pass trong chính thư mục đó, file bug do công cụ quản lý được xóa; lịch sử ở các lượt khác giữ nguyên.
- Hai TC cùng phát hiện một lỗi vẫn có hai báo cáo theo yêu cầu. Mã bug gắn với UC/kênh/số TC, ví dụ `BUG_UC18_API_010`; triage có thể gom chúng về cùng issue sau này.

## Dữ liệu báo cáo

Nội dung lấy từ verdict/log thực tế và định nghĩa TC tương ứng. Ngày Submit Date là thời điểm test nguồn; thời điểm tạo tài liệu được ghi riêng trong evidence/index. Chưa xác định được môi trường/URL cụ thể thì ghi rõ chưa ghi nhận hoặc chỉ ghi API base, không đoán. Với workflow lỗi cleanup, báo cáo nói rõ lỗi thuộc cleanup.

Severity mặc định **Chưa đánh giá**, Assigned to **Chưa phân công**. Priority giữ mã của TC (P1/P2/P3). Không tự khẳng định nguyên nhân gốc từ một assertion thất bại.

TC API không có ảnh UI; trường Screenshot ghi N/A và dẫn tới evidence. TC UI chỉ đính kèm ảnh mà đúng lần chạy đó đã ghi nhận; không tìm hoặc dùng lại ảnh cũ. Ảnh được lưu riêng cùng bug report, đường dẫn ở evidence; DOCX giữ trường Screenshot để tham chiếu file.

Mẫu sạch nằm ở `Include/templates/BugReportTemplate.docx`, đã loại nội dung và ảnh minh họa. Giữ nguyên font/style, bảng, page setup, numbering của mẫu; footer ghi công getmarker đã được bỏ. Trường Test Case Status giữ đúng verdict của TC, độc lập với Severity. Không đổi tên/xóa các placeholder `{{...}}` khi chỉnh mẫu.

Cấu hình tại `Include/config/bug-report.json`: bật/tắt bằng `enabled`, đổi `reporter`, `defaultSeverity`, `assignedTo`, hoặc đường dẫn `template`. Có thể đặt `bugSeverity`/`bugAssignedTo` trên định nghĩa TC để ghi đè từng ca sau khi triage.

## Xuất từ kết quả đã có

Không cần chạy lại nghiệp vụ chỉ để tạo bug report:

```powershell
.\tools\Export-BugReports.ps1 `
  -ReportDirectory 'Reports\20261201_233947\NativeMigration\TS_NativeMigration_All\20261201_233949' `
  -OutputDirectory 'Reports\20261201_233947\NativeMigration\TS_NativeMigration_All\20261201_233949\TemplateReport\BugReports'
```

Hoặc dùng `-ReportDirectory` trỏ tới thư mục chứa `JUnit_Report.xml` của Katalon. Có thể dùng `-KatalonHome` nếu Studio cài ở vị trí khác. Bộ xuất dùng SDK Java/Groovy đã đi kèm Katalon; cache biên dịch của lệnh này được dọn sau khi chạy.

Lượt `20261201_233947 / TS_NativeMigration_All / 20261201_233949` có 521 TC: **492 Pass, 13 Fail, 16 Suspended**. Bộ lọc mở rộng xuất **29 báo cáo** từ kết quả của lượt đó, không chạy lại nghiệp vụ. Lượt này không có Not Executed hoặc Crashed; hai trạng thái đó đã được kiểm tra bằng dữ liệu cô lập.

## Điểm tích hợp

- `Keywords/qa/BugReport.groovy`: lọc kết quả, điền mẫu OOXML, che dữ liệu nhạy cảm, quản lý index và báo cáo theo UC.
- `Test Listeners/TemplateReportListener.groovy`: xuất ngay sau TC, phân biệt Blocked và xóa quan sát cũ trước khi chạy.
- `Keywords/qa/TemplateReport.groovy`: xuất kèm khi tạo báo cáo test PDF/CSV; giữ layout báo cáo test hiện có.
- `Keywords/qa/NativeContext.groovy`: đặt tên ảnh UI theo đúng TC và runId, trả tham chiếu ảnh của lượt lỗi cho listener.

Lỗi xuất báo cáo được ghi Warning, giữ nguyên verdict test. Công cụ chỉ tạo báo cáo cục bộ, không gửi issue lên dịch vụ ngoài.

## Kiểm tra bộ xuất

```powershell
.\tools\Validate-BugReports.ps1
```

Lệnh dùng fixture cục bộ, không gọi ứng dụng. Kiểm tra alias trạng thái, trường trạng thái trong Word, index/evidence, xuất lặp, đổi trạng thái, xóa báo cáo do công cụ quản lý khi TC chuyển Pass và chỉ hiển thị bước đến non-Pass đầu tiên. File biên dịch/Word thử được dọn tự động; giữ bằng chứng nhỏ tại `.local/validation/bug-reports/validation.json`.
