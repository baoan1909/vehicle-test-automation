# Phát hiện và giới hạn UC21–UC30

## BUG-UC27-001 — SYSTEM_ADMIN không tự nhận được phiếu hỗ trợ

Mức ưu tiên P2. Tái hiện bằng `TC_UC27_API_013_TiepNhanTraLoiVaGiaiQuyet` trên ticket QA mới: POST ticket 201 OPEN; SYSTEM_ADMIN PATCH `/operations/support-tickets/{id}/claim` mong đợi 200 nhưng trả 403. Tái hiện ở các lượt độc lập. Ticket QA vẫn được dọn đóng qua assign/reply/resolve/close; không sửa quyền để làm test xanh.

GET `/iam/accounts/current-access` của role SYSTEM_ADMIN có SUPPORT_TICKET_ASSIGN, SUPPORT_TICKET_PROCESS_ALL, SUPPORT_TICKET_RESPOND_ASSIGNED nhưng thiếu SUPPORT_TICKET_CLAIM_OWN. `SupportTicketAccessGuard.resolveAccountIdForClaim()` yêu cầu cả CLAIM_OWN và PROCESS_ALL. Migration `V20261117100000__account_owned_support_workflow.sql` dòng 340–355 dự định cấp CLAIM_OWN cho SYSTEM_ADMIN. Bằng chứng cho thấy lệch quyền hiệu lực ở dữ liệu/cấu hình local so với migration; chưa khẳng định nguyên nhân gốc là migration chưa chạy, seed thiếu permission hay dữ liệu bị thay đổi. Cần kiểm tra iam.permissions/role_permissions và cache quyền bằng quy trình quản trị của dự án. Không thay đổi database/app trong đợt viết test.

## ENV-UC22-001 — Chưa có fixture QA thẻ vật lý hợp lệ

`TC_UC22_API_015_BaoMatVaHuyNham` BLOCKED trước báo mất. Cần subscription QA có thẻ vật lý đã trả phí và đúng chủ sở hữu; cấu hình qaLostCardSubscriptionId. Phụ thuộc phí sàn/hold của bộ trước chưa được giải quyết. Không lấy thẻ đang dùng của khách hàng thật thay thế. Danh sách/preview/validation/quyền và UI vẫn chạy độc lập; thay thẻ và thu phí mất thẻ chưa được xác minh end-to-end.

## ENV-UC23-001 — Thiếu phí sàn hiệu lực MANUAL

`TC_UC23_API_014_GhiNhanCashVaChanThuTrung` BLOCKED vì preview xác nhận configurationFound=false. Test không thử ghi payment khi thiếu điều kiện; không tạo phí hiện hành để che điều kiện này. Hóa đơn test ở luồng amount/cancel/ownership vẫn được tạo/hủy có kiểm soát. Chưa chứng minh thanh toán CASH end-to-end hoặc callback gateway tiền thật.

## ENV-UC30-001 — Chưa có tài khoản disposable được ghim ID

`TC_UC30_API_018_DisposableTaoTrungVaHuy` BLOCKED. Chỉ chạy trên role riêng qa*, domain .invalid, ID ghim và opt-in rõ; không dùng năm account phân quyền đã cấp. Khi đủ điều kiện, workflow tạo GRACE_PERIOD, kiểm tra request trùng và hủy trong finally. Purge dữ liệu/account không đảo ngược chưa được kiểm chứng.

## Các điều chỉnh test được xác nhận từ code

- Loại thẻ không tồn tại ở luồng cấp thẻ được policy trả 400; sửa kỳ vọng ban đầu 404. Generic PUT đổi UID/mã/loại thẻ chủ động bị cấm 400; đọc lại xác minh định danh không đổi. Batch có kiểm tra mã/UID duy nhất.
- Danh mục support phải lấy `/support-ticket-categories/available` bằng đúng role; category public không mặc nhiên dùng được cho employee. reopenCount chỉ có trong AdminResponse; UserResponse kiểm tra trạng thái còn counter kiểm tra bằng admin.
- AI status của message chưa có job chủ động trả 200 DISABLED/terminal theo AssistantStatusService; không coi disabled là xử lý AI thành công. Ca live phải COMPLETED, không chỉ terminal.
- Request xóa dùng đủ hai boolean để kiểm tra authorization thay vì body không đủ creator fields. Guard xác nhận SYS thiếu authority trước denial-only POST.
- UI dùng label/selector thật, textarea lý do audit, chờ đúng redirect VNPay về subscriptions; dialog xóa chỉ xem và quay lại. Không đổi kỳ vọng quyền hoặc trạng thái nghiệp vụ để bỏ qua lỗi sản phẩm.

## Giới hạn phạm vi

Đây là bộ chức năng/quyền/validation/luồng trạng thái cho 10 UC, chưa phải kiểm thử mọi nhánh hoặc hiệu năng. Báo cáo thống kê chưa đối soát toàn bộ sổ cái. Ba câu hỏi AI mỗi lượt chỉ kiểm tra contract, safe fallback, trạng thái hoàn tất và không chứa credentials đã biết; chưa là bộ đánh giá chất lượng, mọi PII hay prompt injection. Ngân hàng, CAPTCHA thực và purge không bị giả thành thành công. Các khoảng trống có điều kiện được ghi rõ trong kế hoạch và kết quả.
