# Kết quả kiểm chứng UC11 đến UC20 và kiểm tra lại UC01 đến UC10

Cập nhật: 2026-11-29T14:16:53+07:00. Múi giờ Asia/Saigon.

Phương thức: chạy cùng keyword của dự án bằng SDK Java/Groovy Katalon 11.7.0, gọi API/Keycloak local thật và dùng Chrome/Selenium thật. Đây là kết quả **SDK ngoài Studio Test Suite Executor**. Native `.tc`, `.ts`, script, listener vẫn được dựng để chạy trong Studio; không tạo JUnit giả hoặc nhận các kết quả này là report native Studio.

## UC01 đến UC10 sau khi FE được khởi động lại

Đã chạy lại 144/144 TC: {'PASSED': 135, 'FAILED': 5, 'BLOCKED': 4}. UI đạt 26/26. Những ca trước đây bị chặn chỉ vì FE tắt đã chạy được sau phục hồi. FE dùng bản build/preview, gọi API local trực tiếp; lỗi API còn lại được giữ nguyên.

| UC | TC | PASSED | FAILED | BLOCKED | ERROR |
| --- | ---: | ---: | ---: | ---: | ---: |
| UC01 | 21 | 20 | 1 | 0 | 0 |
| UC02 | 14 | 14 | 0 | 0 | 0 |
| UC03 | 16 | 15 | 1 | 0 | 0 |
| UC04 | 13 | 13 | 0 | 0 | 0 |
| UC05 | 12 | 11 | 1 | 0 | 0 |
| UC06 | 10 | 9 | 1 | 0 | 0 |
| UC07 | 15 | 13 | 1 | 1 | 0 |
| UC08 | 17 | 16 | 0 | 1 | 0 |
| UC09 | 12 | 11 | 0 | 1 | 0 |
| UC10 | 14 | 13 | 0 | 1 | 0 |

Bằng chứng gốc: `execution.json` trong `Reports/KeywordSDK/<lượt UC01_UC10>/` sau khi chép vào project; kết quả kiểm tra lần đầu cũng được giữ trong `.local/backups/uc11-uc20/` và thư mục authoring. Lỗi API đã tái hiện gồm cập nhật/disable account trả 404 dù vẫn đọc được, và tạo bãi trả 500. Các scenario phụ thuộc tạo bãi bị BLOCKED; thiếu readyEmployeeId cũng được giữ là tiền điều kiện thiếu.

## Lượt chạy sạch UC11 đến UC20

Lượt: `20261129_140319525_UC11_UC20_ALL`. Đủ 182 kết quả và 182 attempts; không trộn kết quả qua các phiên sửa test. Tổng: {'PASSED': 166, 'BLOCKED': 9, 'FAILED': 7}. UI đạt 29/29. Số phục hồi FE trong lượt này: 0; không có ca bị chặn vì FE.

Hash source trong plan: `a8f3d4446a4d26bb9f072120ead08c3b568a558892bdbccc3eb2752e97ce3ed0`. Kết quả, log và hash được giữ cùng thư mục lượt chạy. Các lượt chẩn đoán/thử lại trước đó được giữ riêng; không dùng để thay trạng thái trong lượt sạch.

| UC | TC | PASSED | FAILED | BLOCKED | ERROR |
| --- | ---: | ---: | ---: | ---: | ---: |
| UC11 | 21 | 21 | 0 | 0 | 0 |
| UC12 | 20 | 20 | 0 | 0 | 0 |
| UC13 | 21 | 21 | 0 | 0 | 0 |
| UC14 | 17 | 17 | 0 | 0 | 0 |
| UC15 | 15 | 15 | 0 | 0 | 0 |
| UC16 | 14 | 12 | 0 | 2 | 0 |
| UC17 | 18 | 14 | 1 | 3 | 0 |
| UC18 | 19 | 15 | 3 | 1 | 0 |
| UC19 | 16 | 12 | 2 | 2 | 0 |
| UC20 | 21 | 19 | 1 | 1 | 0 |

## Các ca chưa đạt hoặc bị chặn

| TC | Trạng thái | Bằng chứng thực tế |
| --- | --- | --- |
| `TC_UC16_API_010_QuoteKhongThayDoiThoiHan` | BLOCKED | ENV-UC11-20-PRICE: no published subscription price applies on the renewal start date 2027-05-28. Existing plans expire before this QA ticket renews. |
| `TC_UC16_API_011_ChiGiaHanSauThanhToan` | BLOCKED | ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for SUBSCRIPTION_RENEWAL. No payment was attempted. |
| `TC_UC17_API_011_TokenGuestBatBuoc` | FAILED | TC_UC17_API_011_TokenGuestBatBuoc /public/parking/reservations/a7e6a579-b27a-439c-8448-c74ddab3aac3: expected HTTP 400, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC17_API_013_DatChoKhachHangThanhToanVaHuy` | BLOCKED | ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for RESERVATION_PREPAYMENT. No payment was attempted. |
| `TC_UC17_API_014_DatChoGuestBaoVeToken` | BLOCKED | ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for RESERVATION_PREPAYMENT. No payment was attempted. |
| `TC_UC17_API_015_KhongDatTrungBienSo` | BLOCKED | ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for RESERVATION_PREPAYMENT. No payment was attempted. |
| `TC_UC18_API_010_ThieuTatCaAnh` | FAILED | TC_UC18_API_010_ThieuTatCaAnh /parking/parking-sessions/check-in: expected HTTP 400, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC18_API_011_ThieuRequest` | FAILED | TC_UC18_API_011_ThieuRequest /parking/parking-sessions/check-in: expected HTTP 400, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC18_API_015_GhiNhanVaChanXeVaoTrung` | BLOCKED | BUG-UC18-HOLD: valid allocated QA space is rejected by check-in hold. See the dedicated hold test; dependent check-in/check-out/history scenario cannot proceed. |
| `TC_UC18_API_016_GiuChoVaoVaHuy` | FAILED |  /parking/parking-sessions/check-in/space-holds: expected HTTP 200, actual 409. Allocated parking space is no longer eligible for check-in hold |
| `TC_UC19_API_008_ThieuAnh` | FAILED | TC_UC19_API_008_ThieuAnh /parking/parking-sessions/check-out: expected HTTP 400, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC19_API_011_ThieuRequest` | FAILED | TC_UC19_API_011_ThieuRequest /parking/parking-sessions/check-out: expected HTTP 400, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC19_API_012_DongPhienGuiXe` | BLOCKED | BUG-UC18-HOLD: valid allocated QA space is rejected by check-in hold. See the dedicated hold test; dependent check-in/check-out/history scenario cannot proceed. |
| `TC_UC19_API_013_BienSoRaKhongKhop` | BLOCKED | BUG-UC18-HOLD: valid allocated QA space is rejected by check-in hold. See the dedicated hold test; dependent check-in/check-out/history scenario cannot proceed. |
| `TC_UC20_API_013_KhoangNgayNguoc` | FAILED | TC_UC20_API_013_KhoangNgayNguoc /parking/parking-sessions/me?fromDate=2026-12-31&toDate=2026-01-01: expected HTTP 400, actual 200. Fetched customer parking sessions successfully |
| `TC_UC20_API_016_LichSuOpenSangClosed` | BLOCKED | BUG-UC18-HOLD: valid allocated QA space is rejected by check-in hold. See the dedicated hold test; dependent check-in/check-out/history scenario cannot proceed. |

## Kết luận có thể xác nhận

- 20 file dữ liệu theo UC, 326 ID TC duy nhất trong toàn dự án; 182 TC mới có metadata/script gốc, 34 suite mới được chia đúng UC/API/WebUI.
- Keyword, listener và hook suite biên dịch được bằng cả parser Groovy legacy và parser mới đi kèm Katalon.
- UC11 có cập nhật và chuyển trạng thái đúng customer kiểm thử, sau đó khôi phục hồ sơ ban đầu và đọc lại xác minh.
- UC14 tạo/đọc/hủy đăng ký; UC15 duyệt, từ chối, bảo vệ trạng thái và chặn cấp QR/thẻ trước thanh toán đã được chạy. Không suy ra luồng cấp thẻ vật lý cuối cùng đã đạt.
- API thiếu request part/ảnh/header trả 500 được giữ là lỗi, không đổi expected thành 500. Khoảng ngày đảo trả 200 cũng được giữ là lỗi theo yêu cầu validation.
- Bãi/loại xe/vé/QR hợp lệ cho preview, nhưng hold chỗ đã phân bổ bị từ chối; checkout và lịch sử cần phiên OPEN vì vậy chưa thể xác nhận end-to-end.
- Phí sàn local không có version hiệu lực; bảng giá kỳ gia hạn năm 2027 chưa có; guest SePay đang tắt. Bộ test không đổi cấu hình toàn hệ thống để vượt tiền điều kiện.
- Một xe QA và một vé FREE ACTIVE được giữ có chủ đích làm dataset chạy lại. Vé đã giữ một chỗ, được ghi trong `.local/fixtures-uc11-uc20.json`. Không ép xóa ACTIVE trái policy; user có thể dùng dataset này để tái hiện lỗi hold. Các yêu cầu vé PENDING/PENDING_PAYMENT được hủy và xe QA tạm bị xóa mềm.

## Xác minh báo cáo và chạy lại

PDF/CSV giữ phiếu mẫu: Test Case ID/Description, người tạo/duyệt/version, QA Tester’s Log, prerequisites/test data, scenario/expected/actual/status. Mỗi TC là một scenario tích hợp; không tạo các kết quả thao tác nhỏ không có bằng chứng. Có báo cáo gộp và thư mục `ByUseCase/UCxx/` cùng manifest/status thực tế.

Chạy lại native: chọn profile local, mở `Test Suites/UC11_UC20/UCxx_TenUC/TS_UCxx_All` hoặc `TS_UC11_UC20_All`. Xem hướng dẫn đầy đủ tại `UC11_UC20_TEST_PLAN.md`. Muốn phân biệt lỗi FE: xem `.local/frontend-recovery` và trường `frontendRecoveries`/`uiAttempts`, không xóa kết quả lần đầu.

Các nhánh payment/card, renewal thành công và checkout end-to-end chỉ được công nhận khi tiền điều kiện hoặc lỗi gốc được xử lý rồi chạy lại TC; kết quả BLOCKED không phải PASSED.

## Kiểm tra bàn giao

Đã render và kiểm tra 182 trang của bộ mới, 10 báo cáo riêng UC, CSV gộp 183 dòng × 15 cột và CSV phiếu từng TC. Không phát hiện credentials thật hoặc JWT trong source dùng chung/PDF/CSV/log chi tiết của báo cáo. `.local` và `Reports` được Git bỏ qua; `git diff --check` đạt. Không commit hoặc push.

Đã dọn đúng một xe QA được tạo ngoài dự kiến trong lần chẩn đoán input cũ bằng xóa mềm; bốn đặt chỗ QA đã EXPIRED. Không còn checkpoint phiên OPEN, đặt chỗ hoặc khôi phục hồ sơ đang chờ. Dataset FREE và xe QA được giữ để tái hiện, có ghi rõ trong checkpoint riêng. Các log/screenshot/kết quả chẩn đoán được giữ trong `.local/evidence/uc11-uc20`, không xóa bằng chứng.
