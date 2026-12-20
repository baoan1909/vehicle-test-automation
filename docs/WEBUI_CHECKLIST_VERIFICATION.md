# Kết quả xác minh bộ WebUI theo checklist

Ngày xác minh: 03/12/2026, Asia/Saigon. Katalon Studio 11.7.0, profile `local`, Chrome thường.

Bổ sung 92 TC WebUI cho đủ 30 UC, không thêm TC API. Tổng dự án có 614 script native. Kết quả mới nhất của 92 TC: **87 Pass, 5 Fail**, không có Error/Suspended/Not Executed trong kết quả tổng hợp này.

## Nguồn kết quả

| Lượt chạy native | Số TC | Kết quả |
|---|---:|---|
| All, 02/12 23:54 | 92 | 66 Pass, 25 Fail, 1 Error |
| Retest, 03/12 00:52 | 40 | 34 Pass, 6 Fail |
| Confirm, 03/12 01:08 | 6 | 1 Pass, 5 Fail |

Báo cáo tổng hợp dùng kết quả native mới nhất theo từng ID: 52 TC từ lượt All, 34 từ Retest, 6 từ Confirm. Đây không phải một lượt chạy lại 92 TC duy nhất. Truy vết được giữ ở `Reports/20261203_WebUI_Verified/TemplateReport/evidence/provenance.json`; kết quả chi tiết và từng bước ở `execution-results.json`.

## Các Fail đã tái hiện

Cả năm TC đều dừng tại bước kiểm tra tràn ngang. Năm TC tương ứng bốn màn hình; UC23 và UC24 dùng chung màn hình hóa đơn.

| UC | Route | Document width | Viewport thực tế | Tràn ngang |
|---|---|---:|---:|---:|
| UC07 | `/admin/parking-lots` | 523 px | 502 px | 21 px |
| UC10 | `/admin/shifts` | 1090 px | 502 px | 588 px |
| UC21 | `/admin/card` | 731 px | 502 px | 229 px |
| UC23 | `/admin/invoices` | 854 px | 502 px | 352 px |
| UC24 | `/admin/invoices` | 854 px | 502 px | 352 px |

Lệnh resize yêu cầu 390 × 844; Chrome thường trên máy này giới hạn cửa sổ nên `window.innerWidth` thực đo là 502 px. Assertion so sánh document với **viewport thực tế + 2 px**, không giả định viewport đã đạt 390 px. Vì vậy đây là lỗi tại cửa sổ nhỏ 502 px; chưa kết luận đã kiểm thử thiết bị di động thật hoặc viewport đúng 390 px.

Các Fail trên xuất hiện ở cả Retest và Confirm với cùng số đo. Giữ nguyên assertion; chưa sửa FE để che kết quả. Mỗi TC Fail có một bug report theo template, kèm ảnh và log, trong `TemplateReport/BugReports/`.

## Các lỗi test đã sửa

- Chọn tài khoản system_admin có sẵn CUSTOMER_UPDATE_ALL khi sửa khách hàng; không gán thêm quyền cho role gốc.
- Đối chiếu đúng cột Phương tiện của bảng duyệt vé; mở và lọc đúng bộ chọn thẻ UID.
- Chọn đúng nút Cấp hàng loạt và bộ lọc bãi xe có thể thao tác bằng bàn phím.
- Tra cứu mất thẻ kiểm tra thông báo UI tiếng Việt “Không tìm thấy dữ liệu được yêu cầu.” thay vì thông báo tiếng Anh nội bộ backend. Ca này đã Pass trong Confirm.
- Widget AI dùng đúng nút mở; dùng Shift+Enter để xuống dòng, tránh gửi ngoài ý muốn; loại bỏ khai báo biến trùng. Luồng nhận câu trả lời mới và mở lại lịch sử đã Pass.
- Chờ trạng thái ngưng dùng xe QA cập nhật trước khi xác nhận và đóng browser; cleanup chỉ nhắm dữ liệu có marker sở hữu.
- Chờ nội dung body đang hiển thị thay cho thẻ title ẩn; chờ ảnh tải tối đa 10 giây. Giữ ngưỡng tải trang 20 giây.

## Kiểm tra bảo toàn và layout

- 92 script mới biên dịch thành công; 614 script qua kiểm tra cấu trúc Script–Manual. 39 suite mới chạy tuần tự.
- 1807 file nguồn cũ giữ nguyên SHA-256. Một file suite QA cũ được Studio lưu lại định dạng; danh sách và thứ tự 9 TC không đổi.
- Báo cáo có đủ 30 nhóm UC, 87 Pass/5 Fail và đúng 5 bug report Fail. Actual Results của các bước Pass là “Như mong đợi”; hàng báo cáo kết thúc ở bước Fail và suite tiếp tục TC khác.
- PDF 179 trang giữ layout bảng, font tiếng Việt và số trang; đã render kiểm tra các trang đại diện, gồm hàng Fail và trang nối tiếp. Không có footer tác giả hoặc dòng bước kiểm thử chung chung bị yêu cầu bỏ.
- Không sửa mã FE/backend, không cấu hình SePay, không thay permission mapping role gốc. Credential và cấu hình local được giữ riêng.

## Phạm vi nguyên tắc Excel

Có 187 nguyên tắc được ghi nhận: OUTSIDE_WEBUI: 41, AUTOMATED_UI_PARTIAL: 43, MANUAL_OR_FUTURE_UI: 100, DEFERRED_DEPLOYED_TLS: 3.
AUTOMATED_UI_PARTIAL chỉ thể hiện phần được kiểm tra qua UI; không đồng nghĩa đã bao phủ toàn bộ 187 nguyên tắc. Các kiểm tra TLS triển khai, tải lớn, email client và xác minh bên trong database nằm ngoài kết luận đợt này.

## Báo cáo và cách chạy lại

- PDF/CSV chính: `Reports/20261203_WebUI_Verified/TemplateReport/TestCases.pdf` và `TestCases.csv`.
- Bản theo UC: `TemplateReport/ByUseCase/UCxx/`; CSV theo template từng TC: `TemplateReport/csv/`.
- Chạy lại toàn bộ: `Test Suites/WebUI_Checklist/TS_WebUI_Checklist_All`.
- Chạy xác minh các lỗi còn lại và ca mất thẻ: `TS_WebUI_Checklist_Confirm`; chọn `local` và Chrome.
- Công cụ tái sử dụng: `tools/Validate-WebUIChecklist.ps1` và `tools/Validate-NativeScripts.ps1`. Công cụ kiểm tra checklist tự xóa class biên dịch tạm.

## Dọn dẹp

Chi tiết file đã xóa, dung lượng và file bị khóa được ghi trong `.local/validation/cleanup-summary.json`. Giữ báo cáo tổng hợp mới nhất, bằng chứng Fail, bản báo cáo layout của bộ gốc và regression điều kiện QA; giữ `.local/accounts.json`, config, fixture pool, driver và FE runtime cần thiết.

Đã dọn khoảng 323.59 MiB trong dự án: xóa 676 kết quả native trùng, 35 ảnh không còn tham chiếu và 51 locator dư. Giữ đủ 614 kết quả native mới nhất. Không còn file bị khóa. Bộ dựng/probe/render dùng một lần ngoài dự án cũng đã được xóa.

