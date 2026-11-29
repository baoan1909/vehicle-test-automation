# Phát hiện khi kiểm thử UC11 đến UC20

Đây là lỗi tái hiện trên ứng dụng local và tiền điều kiện còn thiếu. Bộ test không sửa code backend/frontend trong đợt này. Đối chiếu mã TC và log trong báo cáo để tái hiện bằng native Studio hoặc SDK.

## BUG-UC17-HEADER Thiếu header guest trả 500

`TC_UC17_API_011_TokenGuestBatBuoc`: GET `/public/parking/reservations/<UUID>` không có `X-Reservation-Access`. Expected 400 do thiếu request header bắt buộc; actual 500. Đây là lỗi xử lý request, không phải kết luận đọc được dữ liệu đặt chỗ người khác.

Controller yêu cầu `@RequestHeader("X-Reservation-Access")`. `shared/advice/GlobalExceptionHandler.java` không có handler riêng cho missing request header; exception đi vào handler tổng quát trả 500. Cần đối chiếu stack backend trước khi sửa.

## BUG-MULTIPART-MISSING Thiếu request hoặc ảnh trả 500

Các TC `UC18_API_010`, `UC18_API_011`, `UC19_API_008`, `UC19_API_011`: gửi multipart thiếu `request` hoặc ảnh bằng chứng bắt buộc. Expected 400; actual 500. Request JSON hỏng và file rỗng đã có các kiểm tra riêng. Không bỏ bước ảnh hoặc đổi expected thành 500 để làm xanh test.

`ParkingSessionController` dùng `@RequestPart` bắt buộc. Handler tổng quát hiện không ánh xạ rõ `MissingServletRequestPartException` thành 400. Bằng chứng là response thực tế và đường khai báo request part; nguyên nhân sau cùng cần xác nhận với backend log.

## BUG-UC18-HOLD Preview hợp lệ nhưng chỗ được phân bổ không tạo hold được

`TC_UC18_API_016_GiuChoVaoVaHuy`: vé FREE QA đang ACTIVE, đã chọn chỗ, QR hợp lệ, preview trả đúng zone và một chỗ RESERVED. POST `/parking/parking-sessions/check-in/space-holds` trả 409 `Allocated parking space is no longer eligible for check-in hold`; expected tạo hold hợp lệ.

Đọc chỗ qua `/parking/spaces/<id>` xác nhận status RESERVED, zone trùng preview nhưng `vehicleTypeId` của chỗ là null. `CheckInSpaceHoldUseCaseImpl.selectSpace` so sánh `preview.vehicleTypeId().equals(space.getVehicleTypeId())` bắt buộc bằng nhau, trong khi chỗ có loại xe null được dùng như chỗ đa loại ở các nhánh lựa chọn khác. Đây là giả thuyết nguyên nhân có bằng chứng code và trạng thái local; cần thống nhất rule chỗ đa loại trước khi sửa.

Ca check-in trùng, checkout, biển số ra không khớp và lịch sử OPEN/CLOSED phụ thuộc vào hold được đánh dấu BLOCKED và trỏ về lỗi này, tránh tính chúng thành nhiều lỗi gốc độc lập.

## BUG-UC20-DATE Khoảng ngày đảo vẫn trả 200

`TC_UC20_API_013_KhoangNgayNguoc`: GET `/parking/parking-sessions/me?fromDate=2026-12-31&toDate=2026-01-01`. Đặc tả UC20 yêu cầu điều kiện thời gian không hợp lệ phải được yêu cầu nhập lại. Expected 400; actual 200. `ParkingSessionUseCaseImpl.findOwnSessions` chuyển đổi hai mốc ngày mà chưa kiểm tra thứ tự.

## ENV-UC11-20-FEE Chưa có cấu hình phí hiệu lực

Endpoint `/billing/admin/platform-fees/preview` trả 200 nhưng `configurationFound=false`, `feeLines=[]` cho RESERVATION_PREPAYMENT và SUBSCRIPTION_RENEWAL. Lần thử ghi CASH trên invoice QA trả 409 `No effective platform fee configuration was found for the transaction`. Ca stateful cần phí được BLOCKED ngay từ preflight ở bộ cuối; không gửi yêu cầu payment khi tiền điều kiện thiếu.

Preview HTTP 200 không đồng nghĩa đã có cấu hình; bộ test kiểm tra cả cờ configurationFound. Không tự tạo fee GLOBAL vì có thể tác động mọi giao dịch.

## ENV-UC11-20-PRICE Chưa có giá cho kỳ gia hạn tiếp theo

Vé FREE QA kết thúc ngày 27/05/2027; kỳ mới bắt đầu 28/05/2027. Các price plan hiện công bố chỉ hiệu lực đến 31/12/2026. Quote không tìm được active subscription price rule là hệ quả thiếu giá tương lai; ca quote thành công được BLOCKED, không báo đây là lỗi đăng ký vé tháng.

## ENV-UC11-20-SEPAY và ca trực

Guest reservation cần SePay đang bật theo code và trả 409 `SePay integration is disabled` trên local hiện tại. Không bật hoặc giả lập gateway trong đợt test. Các workflow vận hành dùng parking_manager đã có scope; employee vẫn được kiểm tra quyền và UI. Employee chưa có ca OPEN nên API vận hành phụ thuộc ca sẽ bị chặn theo policy; không nới quyền để vượt qua.

## Những điều chỉnh ở bộ test, không ghi thành lỗi sản phẩm

- Health check HTTP/2 mặc định của Java không phù hợp với FE preview: đổi sang HTTP/1.1 loopback và xác minh HTTP 200 bằng Java, PowerShell và trình duyệt.
- Customer vehicle dùng ID loại xe canonical từ public catalogue không gắn parkingLotId, không dùng ID catalogue riêng partner cho quan hệ canonical.
- Control ký tự điều khiển được đặt giữa biển số để kiểm tra ký tự unsupported; ký tự ở cuối có thể bị Java trim loại trước validation. Không kết luận lỗ hổng từ case trim này.
- Các form đăng ký vé, bảng xét duyệt và menu gia hạn phải được mở đúng thao tác trước khi lấy control. Xử lý tour hướng dẫn bằng nút Bỏ qua; dùng thao tác click thật, không ép JavaScript click để vượt che phủ.
- `limit=0` được code chuẩn hóa thành 1 có chủ đích. TC kiểm tra HTTP 200 và tối đa một dòng; đây là sửa kỳ vọng theo hợp đồng query có bằng chứng code, không chấp nhận lỗi 500 hoặc bỏ assertion.

Các phiên chẩn đoán trước được giữ riêng. Kết luận cuối dựa trên lượt sạch đủ 182 ca, không tổng hợp xanh từ nhiều phiên.
