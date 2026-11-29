# Kết quả kiểm chứng UC01 đến UC10

Cập nhật: 2026-11-29T00:17:23+07:00 (Asia/Saigon).

**Phương thức:** biên dịch toàn bộ keyword với SDK Java/Groovy đi kèm Katalon 11.7.0 và chạy chính các định nghĩa/keyword đó trên API, Keycloak và Chrome local. UI dùng driver phù hợp và một tab tại một thời điểm. Các ca ban đầu bị chặn do dev server được kiểm tra lại bằng frontend build/preview riêng.

Bảng này lấy kết quả mới nhất của mỗi TC sau các lần chạy và chạy lại có mục tiêu. Đây là kết quả kiểm chứng helper trên ứng dụng thật; chưa mặc nhiên coi là report do Test Suite Executor của Katalon Studio sinh ra.

| Chỉ tiêu | Số lượng |
| --- | ---: |
| TC được định nghĩa | 144 |
| TC có kết quả thực tế | 144 |
| PASSED | 135 |
| FAILED | 5 |
| BLOCKED | 4 |
| ERROR | 0 |

## Theo use case

| UC | PASSED | FAILED | BLOCKED | ERROR |
| --- | ---: | ---: | ---: | ---: |
| UC01 | 20 | 1 | 0 | 0 |
| UC02 | 14 | 0 | 0 | 0 |
| UC03 | 15 | 1 | 0 | 0 |
| UC04 | 13 | 0 | 0 | 0 |
| UC05 | 11 | 1 | 0 | 0 |
| UC06 | 9 | 1 | 0 | 0 |
| UC07 | 13 | 1 | 1 | 0 |
| UC08 | 16 | 0 | 1 | 0 |
| UC09 | 11 | 0 | 1 | 0 |
| UC10 | 13 | 0 | 1 | 0 |

## Ca chưa đạt

| TC | Trạng thái | Chi tiết |
| --- | --- | --- |
| `TC_UC01_API_014_DangKyVaBaoVeQuyenTaiKhoan` | FAILED | Fixture cleanup failed: account: cleanup returned 404 but account still exists and is not DISABLED (BUG-002) |
| `TC_UC03_API_013_CapVaQuanLyTrangThaiTaiKhoan` | FAILED |  /iam/accounts/provisioned/98a867ba-2b7e-4dc5-a0b1-9e5687b3d2ab/status: expected HTTP 200, actual 404. Account not found |
| `TC_UC05_API_008_DangKyDoiTacChoXacThucVaXetDuyet` | FAILED | Fixture cleanup failed: account: cleanup returned 404 but account still exists and is not DISABLED (BUG-002) |
| `TC_UC06_API_009_XetDuyetVaBaoVeTrangThaiHoSo` | FAILED | Fixture cleanup failed: account: cleanup returned 404 but account still exists and is not DISABLED (BUG-002) |
| `TC_UC07_API_012_TaoCauTrucBaiTangKhuCongLan` | FAILED | Create isolated parking lot /parking/parking-lots: expected HTTP 201, actual 500. Hệ thống đang gặp sự cố. Vui lòng thử lại sau |
| `TC_UC07_API_013_LuuBanNhapVaChanXungDotSoDo` | BLOCKED | Cannot prepare a QA lot: POST /parking/parking-lots returned HTTP 500. See BUG-001 in docs/FINDINGS.md. |
| `TC_UC08_API_013_TaoSuaKichHoatVaNgungBangGia` | BLOCKED | Cannot prepare a QA lot: POST /parking/parking-lots returned HTTP 500. See BUG-001 in docs/FINDINGS.md. |
| `TC_UC09_API_010_CapNhatHoSoNhanVienRieng` | BLOCKED | Configure readyEmployeeId for a QA employee with completed onboarding; a newly provisioned account has no employee record yet. |
| `TC_UC10_API_013_Sinh21CaVaBaoVeTrangThaiLich` | BLOCKED | Cannot prepare a QA lot: POST /parking/parking-lots returned HTTP 500. See BUG-001 in docs/FINDINGS.md. |

## Bằng chứng và giới hạn

- Toàn bộ keyword đã biên dịch với runtime thực tế của Katalon 11.7.0.
- Các tài khoản được cung cấp đều đã xác thực được qua PKCE và có accessState ACTIVE trong lần khảo sát.
- Các phép kiểm tra API/UI là thao tác thực trên local, không phải mock response.
- Kết quả JSON và log riêng nằm trong `.local/results`, `.local/errors`, `.local/verification-latest.json` và được loại khỏi Git.
- Xem [FINDINGS.md](FINDINGS.md) để phân biệt lỗi gốc, cleanup thất bại và ca bị chặn. Số TC thất bại có thể lớn hơn số lỗi gốc.
- Các bước sau điểm lỗi hoặc tiền điều kiện thiếu chưa được thực thi; xem test plan để biết phạm vi chưa bao phủ.

## Dữ liệu QA sau kiểm chứng

13 tài khoản QA tạo trong lượt kiểm chứng đã được đưa về DISABLED bằng giao dịch housekeeping có kiểm tra từng ID/username/email, cập nhật hồ sơ liên quan và ghi lịch sử trạng thái. Tài khoản ban đầu được loại trừ. Trước đó API cleanup đã đi đến lỗi thông báo BUG-002 sau bước cập nhật Keycloak. Đây là dọn dữ liệu kiểm thử, không sửa lỗi ứng dụng và không thay đổi kết quả FAILED đã ghi nhận. Biên nhận và danh sách ID nằm trong .local/cleanup.

## Đợt kiểm tra lại ngày 29/11/2026

Kết quả chạy lại UC01–UC10 sau khi khởi động FE và kết quả bộ mới được lưu riêng tại [UC11_UC20_VERIFICATION.md](UC11_UC20_VERIFICATION.md). Các báo cáo trước được giữ để đối chiếu; kết quả mới phân biệt lỗi ứng dụng, tiền điều kiện thiếu và phương thức chạy SDK/Studio.
