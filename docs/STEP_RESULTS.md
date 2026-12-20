# Kết quả từng step và quy tắc dừng

Áp dụng cho 521 native test case UC01–UC30. Có 4.891 step logic dự kiến; số này không phải kết quả chạy ứng dụng. Mỗi step là một hành động hoặc một phép kiểm tra cụ thể: mở Chrome, truy cập URL, nhập một trường, nhấn một nút, kiểm tra một HTTP status hoặc một trường response. Lệnh chờ và thao tác chọn giá trị cũ có thể đi cùng một lần nhập trường; các vòng polling giữ nguyên trong điều kiện mà chúng chờ.

## Hành vi khi chạy

| Step | Ví dụ thao tác | Expected Results | Actual Results | Trạng thái |
|---|---|---|---|---|
| 1 | Mở trình duyệt, đăng nhập đúng vai trò | Phiên đúng vai trò sẵn sàng | Như mong đợi | Pass |
| 2 | Truy cập route của TC | Mở đúng trang | Lý do lỗi được ghi nhận | Fail |

Bảng trên chỉ minh họa, không phải kết quả một TC đã chạy. Khi step 2 Pass, step 3 mới được chạy. PreconditionMissing ghi Suspended; lỗi assertion/StepFailed ghi Fail; exception khác ghi Crashed. Step chưa chạy ghi Not Executed. Suite tiếp tục TC tiếp theo, không tự thử lại TC đã lỗi. Cấu hình rerun do người chạy tự chọn trong Katalon vẫn thuộc quyền người chạy. Trong TC, keyword bắt buộc dùng mặc định STOP_ON_FAILURE; cấu hình trước đó được khôi phục khi kết thúc TC. OPTIONAL chỉ dùng cho phần hướng dẫn giao diện không bắt buộc.

`finally` vẫn đóng browser, khôi phục và dọn tài nguyên QA. Cleanup không được xem là bước nghiệp vụ tiếp tục sau lỗi. Nếu cleanup thất bại giữa hai bước hoặc sau bước cuối, báo cáo chèn một dòng lỗi hạ tầng/dọn QA tại đúng vị trí. Step chưa bắt đầu vẫn Not Executed; metadata plannedNumber giữ số bước gốc khi số dòng báo cáo thay đổi.

## Xem trên Katalon và báo cáo

1. Refresh project sau khi cập nhật file (chọn project rồi F5; đóng/mở lại editor TC nếu đang giữ nội dung cũ).
2. Chọn profile `local`, mở đúng TC hoặc Test Suite và Run. API không mở trình duyệt. UI theo cấu hình `headless` trong `.local/config.json`; đặt `false` để nhìn cửa sổ Chrome.
3. Script có mốc `CustomKeywords.'qa.StepTrace.start'(n)` trước nhóm thao tác và `CustomKeywords.'qa.StepTrace.passed'(n)` sau các assertion. Manual vẫn hiển thị các keyword `WebUI`, `WS` và nhóm điều khiển tương ứng; mở rộng Try/If/For để xem.
4. Sau suite, mở `TemplateReport/TestCases.pdf` hoặc `TestCases.csv` trong thư mục lượt chạy. Mỗi step là một dòng có đủ 5 cột kịch bản. Bảng kết thúc tại step đầu tiên không Pass (kể cả Not Executed), không thêm step trống đánh số. TC nhiều step có thể sang trang tiếp, giữ header cột.
5. Step Pass chỉ ghi **Như mong đợi**. Lỗi ghi lý do và `Log đầy đủ: details/TC_...txt`; các step sau không xuất hiện trong PDF/CSV hay danh sách bước của bug report. Metadata và full log vẫn được giữ ngoài ô Actual Results.

`TemplateReport/execution-results.json` là chứng cứ của chính lượt chạy. Khi xuất lại từ JUnit, bộ xuất chỉ lấy step từ sidecar cùng thư mục lượt chạy, cùng TC và verdict. Không lấy `.local/native-results` từ các lượt chạy khác. Lịch sử chỉ có verdict TC giữ một dòng tổng hợp; muốn có kết quả theo step cần một lượt chạy mới sau cập nhật.

## Nơi sửa khi bảo trì

| File | Vai trò |
|---|---|
| `Scripts/UseCases/.../Script*.groovy` | Thao tác và assertion thực; vị trí bắt đầu/kết thúc mỗi step |
| `Include/steps/UCxx.json` | Danh sách đánh số, Step Details, Expected Results theo UC |
| `Keywords/qa/StepTrace.groovy` | Kiểm soát thứ tự và ghi trạng thái; không thực thi nghiệp vụ thay Script |
| `Keywords/qa/NativeContext.groovy` | Đóng ngữ cảnh, luôn cleanup, lưu kết quả thực |
| `Test Listeners/TemplateReportListener.groovy` | Lấy kết quả TC, giữ step cùng lượt chạy và tiếp tục suite |
| `Keywords/qa/TemplateReport.groovy` | CSV/PDF/manifest nhiều dòng step |

Khi thêm/sửa step, cập nhật cả Script và JSON của UC đó. Số step liên tục từ 1; mỗi `start(n)` có đúng một `passed(n)` sau các phép kiểm tra. Không đặt `passed` trong `finally`, không bắt lỗi rồi bỏ qua, không gán tất cả step Pass từ verdict TC. Expected phải phản ánh điều kiện được kiểm tra trong nhóm keyword đó; không sửa expected để khớp lỗi ứng dụng.

## Kiểm tra hạ tầng mà không chạy nghiệp vụ

```powershell
.\tools\Validate-NativeScripts.ps1
.\tools\Validate-StepResults.ps1
```

Lệnh đầu kiểm tra 521 Script/Manual và kế hoạch step. Lệnh sau biên dịch keyword bằng SDK, dùng fixture không gọi mạng để kiểm tra Pass/Fail/Suspended/Crashed, dừng TC, cleanup, TC kế tiếp, bug evidence và PDF/CSV nhiều dòng. Không đăng nhập, không mở browser, không thay đổi dữ liệu ứng dụng. File tạm được dọn sau kiểm tra; bằng chứng kiểm tra nhỏ được lưu dưới `.local/validation`.

Footer góc trái của PDF không còn tên suite/múi giờ; số trang góc phải vẫn giữ. Mẫu bug report và bộ xuất loại bỏ dòng ghi công getmarker ở footer. Các thay đổi áp dụng cho lần xuất mới; các báo cáo lịch sử thiếu trace không được suy diễn thành kết quả của từng hành động mới.

Báo cáo Word trong `TemplateReport/BugReports` được tạo cho TC Fail, Not Executed, Suspended và Crashed. Mỗi file có ô Test Case Status đúng với kết quả nguồn; Pass không tạo báo cáo. Xem [BUG_REPORTS.md](BUG_REPORTS.md).
