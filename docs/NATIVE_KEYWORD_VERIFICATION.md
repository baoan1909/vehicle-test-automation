# Kiểm chứng chuyển đổi keyword chuẩn

Ngày kiểm tra: 30/11/2026, môi trường local, Katalon Studio 11.7.0.

## Kết quả và nguồn

Kết quả hợp nhất: **521 TC; 492 Pass, 13 Fail, 16 Suspended; 83/83 UI Pass**. Trạng thái từng TC khớp baseline SDK trước chuyển đổi. Đây là kết quả từ **một lượt native đầy đủ và một lượt native hồi quy có mục tiêu**, không phải một lượt duy nhất đạt 492 Pass.

| Lượt Studio | TC | Pass | Fail sản phẩm/test cũ | Suspended | Ghi chú |
|---|---:|---:|---:|---:|---|
| Full `20261130_094748` | 521 | 490 | 15 | 16 | Có hai regression được phát hiện và sửa sau lượt này |
| Regression `20261130_101232` | 75 | 48 | 11 | 16 | Chạy lại toàn bộ 60 workflow, UI gia hạn và các dạng API tiêu biểu; 0 Error |
| Hợp nhất theo TC ID | 521 | 492 | 13 | 16 | Kết quả mới nhất của 75 ca thay thế bản full tương ứng; 0 thay đổi verdict so với baseline |

JUnit gốc nằm dưới `Reports/<mã lượt>/NativeMigration/<tên suite>/<mã thực thi>/JUnit_Report.xml`. Studio hiển thị các ca thiếu tiền điều kiện là Failed với thông báo `BLOCKED:`; báo cáo template phân loại chúng là Suspended. Không đổi kỳ vọng HTTP hay bỏ assertion để tăng số Pass.

## Kiểm tra bảo toàn

- 521 TC ID, GUID và đường dẫn Script giữ nguyên; 30 JSON đặc tả và 71 suite nghiệp vụ cũ không thay đổi byte.
- 83 UI, 378 API đơn và 60 workflow đều có Script native; tổng cộng 3.726 dòng gọi keyword WebUI/WS, 547 object được tham chiếu.
- Toàn bộ 521 Script biên dịch được; cả 521 bản sau khi chuyển qua bộ ghi Manual cũng biên dịch được.
- So sánh cấu trúc toán tử, receiver, nhánh điều kiện và short-circuit của 60 workflow trước/sau ghi Script, cùng cả 521 Script trước/sau vòng chuyển Manual. Kiểm tra assertion không dựa vào số lượng dòng đơn thuần.
- Kiểm tra trực tiếp Manual trong Studio đã thấy các bước Open Browser, Navigate To URL, Get Text, Verify Text Present, Wait For Element Visible và Verify Element Visible riêng biệt trong các nhóm điều khiển.
- `git diff --check` đạt. Thông tin tài khoản cục bộ và driver nằm ngoài Git.

## Hai lỗi chuyển đổi đã sửa

1. UC11 khôi phục hồ sơ: bộ ghi AST làm mất ngoặc trong URL chứa toán tử ba ngôi. Tách tính giá trị điều kiện thành biến và If/Else để giữ đúng thứ tự đánh giá; ca hồi quy đạt Pass và journal khôi phục được xóa sau khi xác nhận đúng trạng thái.
2. UI UC16: dữ liệu QA tăng làm vé cần kiểm tra nằm ngoài trang đầu của lịch sử. Tìm đúng biển số fixture bằng WebUI trước khi mở vé và kiểm tra thao tác gia hạn; ca hồi quy đạt Pass.

Đã xử lý thêm import wildcard bị bộ ghi Manual bỏ, closure implicit `it`, ép kiểu lồng nhau không tương thích và driver Chrome khác phiên bản. Cấu trúc điều kiện/Elvis được viết rõ để Manual không đổi nghĩa khi lưu.

## Các hạn chế sản phẩm/môi trường giữ nguyên

13 ca Fail và 16 ca Suspended đã có trong baseline. Xem `FINDINGS.md`, `UC11_UC20_FINDINGS.md`, `UC21_UC30_FINDINGS.md` và chi tiết theo TC trong báo cáo.

Bốn ca cleanup account vẫn gặp BUG-002: API báo 404 khi khóa account QA trong khi account còn tồn tại. Chúng tiếp tục bị đánh Fail; không tuyên bố cleanup toàn bộ dữ liệu thành công. Các ca thiếu cấu hình phí, bảng giá gia hạn, thẻ vật lý hoặc account disposable vẫn được giữ Suspended. Không có account người dùng cung cấp bị xóa.

## Báo cáo hiện tại

- `Reports/NativeMigration/Verified/TestCases.pdf` và `.csv`: 521 TC, có manifest nguồn của hai lượt chạy.
- `Reports/Latest_ByUseCase/UCxx`: phân loại theo 30 UC.
- `Reports/Latest_UC01_UC10`, `Latest_UC11_UC20`, `Latest_UC21_UC30` với đuôi PDF/CSV: ba nhóm báo cáo giữ layout cũ.
- `.local/migration/verification.json`: số liệu, kiểm tra baseline và các ca cleanup chưa thành công. Kết quả đầy đủ/hồi quy được lưu riêng; dữ liệu này không đưa vào Git.

Công cụ `tools/Validate-NativeScripts.ps1` đã chạy đạt trên 521 Script thực tế sau khi áp dụng. Nó kiểm tra vòng chuyển qua Manual mà không gọi ứng dụng. PDF đã được kiểm tra đủ 521 TC theo từng trang và render mẫu Pass/Fail/Suspended; quét 3.840 file text trong báo cáo/log native và kết quả hợp nhất không phát hiện username/password được cung cấp hoặc JWT.

Các report thử nghiệm pilot và thư mục authoring/biên dịch tạm được dọn sau khi lưu chứng cứ gọn. Giữ report native đầy đủ và hồi quy để truy lại kết quả. 14 object sinh trong quá trình thử nhưng không được dùng đã được xóa.

Sau khi mở project, chọn **Project → Refresh (Ctrl+F5)**, mở TC và mở rộng **Try → For → Try** trong Manual để xem từng thao tác UI. Các suite cũ sử dụng ngay Script mới. Các suite kỹ thuật All, Pilot và Regression nằm trong `Test Suites/NativeMigration`.
