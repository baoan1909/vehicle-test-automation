# Phát hiện khi kiểm chứng UC01 đến UC10

Các lỗi dưới đây được ghi nhận khi kiểm tra local ngày 28–29/11/2026 (Asia/Saigon). Mã nguồn ứng dụng không được sửa trong đợt dựng test này.

## BUG-001 Tạo bãi xe hợp lệ trả HTTP 500

**Mức độ đề xuất: P1. Use case: UC07. Trạng thái: tái hiện được.**

Tiền điều kiện: Partner Admin hoạt động, tổ chức hợp lệ và có quyền `PARKING_LOT_CREATE_ALL`.

Các bước tái hiện:

1. Đọc bãi xe thuộc tổ chức để lấy organizationId và địa chỉ hợp lệ.
2. Gửi `POST /api/parking/parking-lots` với tên QA mới, tổ chức hiện tại, địa chỉ/kinh vĩ độ hợp lệ và totalCapacity bằng 0.
3. Quan sát phản hồi và log PostgreSQL.

Kỳ vọng: HTTP 201, tạo bãi mới ở trạng thái SETUP.

Thực tế: HTTP 500. Log container PostgreSQL `vehicle-pgvector` ghi:

```text
ERROR: null value in column "management_state" of relation "parking_lots" violates not-null constraint
```

Đối chiếu code:

- `application/parking/parkinglot/usecase/ParkingLotUseCaseImpl.java:84`: tạo ID/code, khởi tạo policy rồi lưu.
- `domain/parking/parkinglot/policy/ParkingLotPolicy.java:13`: khởi tạo status/geocoding; chưa đặt managementState trong nhánh tạo bãi đã kiểm tra.
- `domain/parking/parkinglot/model/ParkingLot.java:36`: có trường managementState.
- `infrastructure/persistence/database/entity/parking/ParkingLotEntity.java:82`: management_state không cho phép null.

Các đường dẫn code tính từ `vehicle-management-backend/vehicle-management/src/main/java/com/ban/vehicle_management` trong repository ứng dụng.

TC gốc: `TC_UC07_API_012_TaoCauTrucBaiTangKhuCongLan`. Các ca phụ thuộc fixture bãi mới được đánh dấu BLOCKED: sơ đồ nháp UC07, vòng đời quy tắc giá UC08 và sinh lịch 21 ca UC10. Phần sau bước tạo fixture chưa được chạy trong các ca đó.

## BUG-002 Khóa hoặc ngưng tài khoản tồn tại trả 404

**Mức độ đề xuất: P1. Use case: UC03. Trạng thái: tái hiện được.**

Các bước tái hiện:

1. Partner Admin cấp một tài khoản EMPLOYEE QA hợp lệ bằng `POST /api/iam/accounts/provisioned`.
2. Đọc lại cùng ID: HTTP 200, tài khoản tồn tại.
3. Dùng Partner Admin gửi `PATCH /api/iam/accounts/provisioned/{id}/status` với status LOCKED và lý do hợp lệ.
4. Đọc lại tài khoản sau lỗi.

Kỳ vọng: HTTP 200, trạng thái tài khoản được cập nhật và thông báo được xử lý phù hợp.

Thực tế: HTTP 404, thông báo `Account not found`. Tài khoản vẫn xuất hiện khi đọc lại. Đường ngưng tài khoản dùng cho cleanup cũng gặp lỗi này.

Đối chiếu code:

- `application/iam/account/usecase/ProvisionedAccountUseCaseImpl.java:165`: cập nhật trạng thái trong transaction.
- Cùng file, dòng 175–180: đồng bộ trạng thái enabled và đăng xuất phiên tại Keycloak.
- Cùng file, dòng 185 và 488: gửi thông báo cho tài khoản sau khi đổi trạng thái.
- `application/notification/notification/usecase/NotificationUseCaseImpl.java:67`: nếu `existsAccountById` trả false thì ném `Account not found`.
- `infrastructure/persistence/adapter/notification/NotificationPersistenceAdapter.java:133`: phép kiểm tra chỉ chấp nhận ACTIVE/PENDING; tài khoản vừa bị LOCKED/DISABLED không thỏa điều kiện.

Chuỗi trên giải thích vì sao việc gửi thông báo làm thất bại thao tác trạng thái. Có rủi ro lệch trạng thái giữa transaction database và thay đổi đã gửi sang Keycloak; phần lệch trạng thái Keycloak cần được xác minh riêng trước khi kết luận đầy đủ.

TC gốc: `TC_UC03_API_013_CapVaQuanLyTrangThaiTaiKhoan`. Một số TC đăng ký có thể đạt các kiểm tra chức năng nhưng thất bại ở cleanup do cùng lỗi này. Helper kiểm tra lại tài khoản sau cleanup 404 để tránh nhầm với tài nguyên đã được dọn.

## ENV-001 Chrome và ChromeDriver khác phiên bản lớn

Chrome hiện có là bản 158; driver đi kèm Katalon là bản 156. Selenium báo `SessionNotCreatedException` trước khi mở phiên.

Đã chuẩn bị driver 158 từ Chrome for Testing của Google, đặt riêng tại `.local/drivers/chromedriver.exe`. Không thay driver trong bộ cài Katalon. Ca UI sau đó có thể khởi tạo trình duyệt.

## ENV-002 Dev server Vite dừng với ECONNRESET

Trong quá trình kiểm chứng UI, dev server Node/Vite dừng, log có:

```text
Unhandled 'error' event
Error: read ECONNRESET
Emitted 'error' event on Socket instance
```

Các ca sau đó gặp `net::ERR_CONNECTION_REFUSED`. Chúng được phân loại là bị chặn do môi trường, không tự kết luận lỗi màn hình nghiệp vụ.

Đã build frontend riêng và chạy production preview với API local trực tiếp để kiểm tra lại các ca bị chặn. Cách chuẩn bị được cung cấp trong `tools/Start-TestFrontend.ps1`. Quan sát này chưa xác định đầy đủ nguyên nhân gốc trong dev proxy/HMR; cần điều tra riêng nếu tiếp tục dùng dev server cho test.

## DATA-001 Thiếu nhân viên QA đã hoàn tất onboarding

Tài khoản EMPLOYEE mới cấp chỉ có thông tin tối thiểu. Việc có account chưa đồng nghĩa đã có hồ sơ employee hoàn chỉnh để cập nhật nghiệp vụ.

`TC_UC09_API_010_CapNhatHoSoNhanVienRieng` yêu cầu `readyEmployeeId` trỏ tới nhân viên QA đã hoàn tất onboarding. Chưa có dữ liệu này trong cấu hình nên ca được đánh dấu BLOCKED.

## Khoảng trống kiểm thử cần dữ liệu hoặc tích hợp bổ sung

- Nhận email thực tế, mở link xác thực, link hết hạn và đặt mật khẩu tài khoản cấp sẵn cần hộp thư test hoặc cơ chế lấy mail dành cho kiểm thử.
- Chấp thuận đối tác thành công cần email đã xác thực, hồ sơ đầy đủ và dữ liệu cá nhân/địa chỉ/ảnh đáp ứng yêu cầu.
- Phát hành sơ đồ có chỗ đang sử dụng hoặc đã phân bổ cần dữ liệu phiên/vé phù hợp.
- Kích hoạt kế hoạch giá thành công cần khoảng hiệu lực không xung đột với cấu hình vận hành đang dùng.
- Duyệt lịch đủ nhân sự, thay/swap nhân viên, mở và đóng ca thành công cần roster, nhân viên, cổng và thời điểm ca phù hợp.

Các điểm này không được tính là đã kiểm chứng tự động trong báo cáo kết quả.

## Hồi quy tìm bãi gần ngày 19/12/2026

Ba lượt gọi API local cho từng nhóm đều trả HTTP 200 với hai bãi tại tọa độ kiểm tra, HTTP 200 với danh sách rỗng tại vùng ngoài dữ liệu và HTTP 400 khi bán kính bằng 0. Ca Katalon TC_UC12_API_018_VungKhongCoBaiCongKhai và 28 ca NearbyParkingLotIntegrationTest trên PostgreSQL/PostGIS cô lập đều đạt. Chưa tái hiện HTTP 500 của lượt trước.

## BUG-UC15-CAPACITY-TYPE Duyệt vé QA trả HTTP 500

Lỗi tái hiện khi chuẩn bị thẻ vật lý trước và sau khi khởi động lại backend. PostgreSQL trả SQLSTATE P0001 với thông báo Capacity allocation subscription, zone and vehicle type are incompatible. Truy vấn chỉ đọc xác nhận vé vẫn ở PENDING và khu vực CAPACITY dùng ID loại xe khác ID trên phương tiện của khách. Luồng duyệt truyền loại xe của quy tắc giá vào phân bổ. Trigger phân bổ yêu cầu chính ID loại xe trên phương tiện. Nhánh báo mất thẻ còn chờ vé QA được duyệt và cấp thẻ.
