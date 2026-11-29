# Kết quả kiểm chứng UC21–UC30

Thời điểm lập biên bản: 2026-11-29T21:23:32+07:00 (Asia/Saigon). Chạy thật trên API local, Keycloak và Chrome headless qua bộ Groovy keyword của Katalon SDK; **ngoài runner TestSuiteExecutor của Studio**. Không gán kết quả này thành một lần native Studio đã chạy.

## Lượt bàn giao

- 195/195 TC được xử lý trong một lượt độc lập: **191 PASSED / 1 FAILED / 3 BLOCKED / 0 ERROR**. BLOCKED không phải Pass.
- UI: 28/28 Pass. API/nghiệp vụ: 163/167 Pass.
- Lượt chạy: `Reports/KeywordSDK/20261129_211629526_UC21_UC30_ALL/`; 195 attempt, không trộn kết quả từ retry.
- Source hash SHA-256 (Keywords/qa theo tên, sau đó Include/data theo tên): `6aeea70eee9fb13157cdf51528867e8dda1a1b7f13819b3f25965e6e489128dd`.
- Sau chạy chỉ sửa renderer PDF để rút gọn Test Data trên 600 ký tự, có ghi chú hiển thị và giữ đầy đủ CSV/JSON. Không đổi assertion, input test hay kết quả. Hash source bàn giao: `c1074a2885998bc8ade3c6681e62094ab76d15c41087f4da73c78cc20bdee382`. Báo cáo xuất lại ở `Reports/KeywordSDK/20261129_211629526_UC21_UC30_ALL/TemplateReport_Final/`; giữ nguyên kết quả và báo cáo gốc làm bằng chứng. render-provenance.json ghi hash renderer.
- Lượt hồi quy: `Reports/KeywordSDK/20261129_211821692_UC01_UC20_ALL/`: 20/20 TC đại diện UC01–UC20 đạt, cùng hash source; 15 API và 5 UI. Đây là kiểm tra đại diện, không khẳng định đã chạy lại toàn bộ 326 TC cũ trong đợt này.
- Các lượt thử trước được giữ trong Reports/KeywordSDK; những giả định test sai đã sửa được tách khỏi lỗi sản phẩm còn tái hiện.

| UC | Tổng | Pass | Fail | Blocked | Error |
| --- | ---: | ---: | ---: | ---: | ---: |
| UC21 | 23 | 23 | 0 | 0 | 0 |
| UC22 | 18 | 17 | 0 | 1 | 0 |
| UC23 | 16 | 15 | 0 | 1 | 0 |
| UC24 | 20 | 20 | 0 | 0 | 0 |
| UC25 | 16 | 16 | 0 | 0 | 0 |
| UC26 | 21 | 21 | 0 | 0 | 0 |
| UC27 | 17 | 16 | 1 | 0 | 0 |
| UC28 | 19 | 19 | 0 | 0 | 0 |
| UC29 | 24 | 24 | 0 | 0 | 0 |
| UC30 | 21 | 20 | 0 | 1 | 0 |

## Ca chưa đạt

| TC | Trạng thái | Bằng chứng |
| --- | --- | --- |
| TC_UC22_API_015_BaoMatVaHuyNham | BLOCKED | A dedicated QA subscription with a paid physical card is required; local fee/hold prerequisites are not ready. Set qaLostCardSubscriptionId after preparing it. |
| TC_UC23_API_014_GhiNhanCashVaChanThuTrung | BLOCKED | ENV-UC11-20-FEE: preview confirms no effective platform fee configuration for MANUAL. No payment was attempted. |
| TC_UC27_API_013_TiepNhanTraLoiVaGiaiQuyet | FAILED |  /operations/support-tickets/b2d915e3-c4dc-4d44-a985-11b71c1ce09d/claim: expected HTTP 200, actual 403. Bạn không có quyền thực hiện thao tác này |
| TC_UC30_API_018_DisposableTaoTrungVaHuy | BLOCKED | Configure an authenticated disposable QA account in .local (qaDisposableDeletionRole/AccountId/Allowed). Supplied role accounts are never deleted. |

## Kiểm tra cấu trúc và báo cáo

- 30 JSON theo từng UC, 521 ID/GUID duy nhất toàn dự án; thêm 195 TC Katalon gốc, 195 script và 34 suite. 326 TC/20 JSON cũ được giữ nguyên.
- XML TC và suite hợp lệ; All/API/WebUI/Smoke phân loại đúng UC, kênh; sourceRefs đều tồn tại.
- Keywords/listener/suite hooks biên dịch bằng cả parser legacy lẫn parser hiện đại đi kèm Katalon 11.7.0.
- PDF mẫu 195 trang/195 phiếu; CSV 196 dòng tính header, 15 cột. 10 nhóm báo cáo UC21–UC30 có số ca khớp; toàn bộ trang được render và xem theo contact sheet trước bàn giao.
- Giữ layout engine hiện có: ID/Description, QA Tester's Log, Prerequisites/Test Data, Step Details/Expected/Actual/Status. Mỗi scenario nhiều bước có Actual ở mức TC; không bịa trạng thái từng action. CSV không giữ màu/merge như PDF.
- Quét credentials/JWT trong source mới và báo cáo; `.local` và Reports được Git ignore. Không commit hay push.

## Dữ liệu và điều kiện môi trường

Tất cả tài nguyên tạo trong lượt có `fixtures`/`cleanupFailures` trong execution.json. Cleanup tài nguyên QA phải thành công, kể cả ticket ở TC lỗi claim; invoice UNPAID bị hủy, thẻ ngưng, ticket đóng, phí deactivate/archive. Phí tương lai năm 2099 không áp dụng giao dịch hôm nay. Giá trị cap vẫn 0.3; chỉ version/audit tăng do test optimistic locking cùng giá trị. Bút toán, thẻ và ticket QA giữ lịch sử audit.

Không tạo lệnh xóa cho năm account phân quyền đã cung cấp. Ca disposable bị chặn trước mutation vì chưa có account riêng được ghim ID. UI chỉ mở phân tích và bấm Quay lại. Ba yêu cầu AI thật mỗi lượt hoàn tất contract/safe fallback; câu hỏi đăng nhập yêu cầu trạng thái COMPLETED. Transcript chỉ lưu private ở .local, không đưa vào báo cáo/Git. Kiểm tra privacy chỉ đối chiếu bộ credentials đã biết, không chứng minh chống mọi cách rò PII.

FE có cơ chế phục hồi khi mất kết nối; lượt bàn giao ghi 0 sự kiện phục hồi. Không dừng FE khỏe để ép retry. Chi tiết thiếu điều kiện và độ bao phủ còn lại xem UC21_UC30_FINDINGS.md và UC21_UC30_TEST_PLAN.md.
