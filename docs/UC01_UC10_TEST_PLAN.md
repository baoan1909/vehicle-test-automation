# Kế hoạch kiểm thử UC01 đến UC10

Phạm vi gồm 10 use case đầu trong phần đặc tả của tài liệu khảo sát và mô hình hóa yêu cầu. Code được dùng để bổ sung hợp đồng API, trạng thái và ràng buộc; kết quả mong đợi vẫn phải phù hợp nghiệp vụ. Các lỗi đã tái hiện được giữ trong test, không đổi oracle để làm test đạt.

## Danh mục và số lượng

| UC | Use case | API/nghiệp vụ | Web UI | Tổng |
| --- | --- | ---: | ---: | ---: |
| UC01 | Đăng ký tài khoản khách hàng | 16 | 5 | 21 |
| UC02 | Đăng nhập | 7 | 7 | 14 |
| UC03 | Quản lý tài khoản người dùng | 14 | 2 | 16 |
| UC04 | Quản lý vai trò và phân quyền | 12 | 1 | 13 |
| UC05 | Đăng ký trở thành đối tác | 8 | 4 | 12 |
| UC06 | Xét duyệt đăng ký đối tác | 9 | 1 | 10 |
| UC07 | Quản lý bãi xe và sơ đồ đỗ xe | 13 | 2 | 15 |
| UC08 | Quản lý loại vé và bảng giá | 15 | 2 | 17 |
| UC09 | Quản lý nhân viên | 11 | 1 | 12 |
| UC10 | Quản lý ca trực và phân công nhân viên | 13 | 1 | 14 |

## Nguyên tắc chọn ca

- Kiểm tra luồng hợp lệ, dữ liệu thiếu/sai/biên, mã không tồn tại, quyền truy cập và phạm vi tổ chức/bãi.
- Các luồng ghi dữ liệu dùng ID/tên QA riêng, đọc lại để xác nhận trạng thái và dọn dẹp trong finally.
- Phân biệt kiểm tra đã chạy, phần bị chặn và phần chưa tự động hóa; không gán tỷ lệ bao phủ 100% từ số TC.
- Các giá trị thật của username/password, token và log riêng chỉ nằm ngoài Git.
- Chạy tuần tự, một browser/tab cho một ca UI.

## Truy vết yêu cầu và ràng buộc

### UC01 Đăng ký tài khoản khách hàng

**Tác nhân theo đặc tả:** Guest (Người dùng chưa có tài khoản).

**Tiền điều kiện theo đặc tả:** - Người dùng có địa chỉ email có thể nhận thư xác thực. - Email và tên đăng nhập chưa được sử dụng để đăng ký tài khoản.

**Các bước theo đặc tả:** (1) Người dùng mở chức năng đăng ký tài khoản. (2) Nhập họ tên, tên đăng nhập, email, mật khẩu và xác nhận thông tin đăng ký. (3) Hệ thống kiểm tra thông tin và tạo tài khoản khách hàng nếu hợp lệ. (4) Hệ thống gửi email xác thực và thông báo đăng ký thành công. (5) Người dùng mở email và thực hiện xác thực tài khoản. (6) Người dùng đăng nhập, hoàn thiện hồ sơ theo yêu cầu; hệ thống ghi nhận để xét duyệt theo quy định.

**Ngoại lệ theo đặc tả:** - Email hoặc tên đăng nhập đã tồn tại -> Hệ thống thông báo và yêu cầu sử dụng thông tin khác. - Thông tin thiếu, không hợp lệ hoặc mật khẩu xác nhận không khớp -> Hệ thống yêu cầu kiểm tra lại. - Chưa nhận được thư hoặc liên kết xác thực hết hạn -> Người dùng yêu cầu gửi lại email xác thực.

**Ràng buộc và cách kiểm tra:** Tài khoản mới ở PENDING và cần VERIFY_EMAIL/onboarding. Kiểm tra độ dài/định dạng username, email, họ tên và mật khẩu; phát hiện trùng; payload không được tự nâng vai trò hoặc kích hoạt tài khoản.

**Giới hạn kiểm chứng hiện tại:** Chưa tự động nhận email, mở link xác thực, link hết hạn và hoàn tất hồ sơ khách hàng.

### UC02 Đăng nhập

**Tác nhân theo đặc tả:** Người dùng đã có tài khoản trong hệ thống.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng ký hoặc được cấp tài khoản. - Tài khoản không bị khóa hoặc ngưng sử dụng.

**Các bước theo đặc tả:** (1) Người dùng truy cập chức năng đăng nhập. (2) Nhập tên đăng nhập hoặc email và mật khẩu. (3) Nhấn nút đăng nhập để gửi thông tin xác thực. (4) Hệ thống kiểm tra thông tin đăng nhập và tình trạng tài khoản. (5) Hệ thống xác định quyền sử dụng và chuyển người dùng đến khu vực làm việc phù hợp.

**Ngoại lệ theo đặc tả:** - Thông tin đăng nhập không đúng -> Hệ thống thông báo và yêu cầu nhập lại. - Tài khoản chưa xác thực hoặc hồ sơ chưa hoàn tất -> Hệ thống hướng dẫn thực hiện các yêu cầu còn thiếu. - Tài khoản bị khóa, ngưng sử dụng hoặc chưa được cấp quyền -> Hệ thống thông báo và giới hạn truy cập phù hợp.

**Ràng buộc và cách kiểm tra:** Đăng nhập UI và API của 5 vai trò qua Keycloak. Backend current-access là nguồn xác nhận vai trò và trạng thái thực tế; quyền chức năng được quyết định bởi permissionCodes. Thiếu/sai token nhận HTTP 401 với Bearer challenge.

**Giới hạn kiểm chứng hiện tại:** Chưa tạo trọn vòng đời tài khoản đã xác thực rồi bị khóa/thiếu quyền để kiểm tra thông báo UI cho từng trạng thái.

### UC03 Quản lý tài khoản người dùng

**Tác nhân theo đặc tả:** System Admin (Quản trị hệ thống), Partner Admin (Quản trị đối tác) và người quản lý được cấp quyền tương ứng.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền quản lý tài khoản. - Tài khoản và vai trò cần xử lý thuộc phạm vi được phép quản lý.

**Các bước theo đặc tả:** (1) Người dùng mở chức năng quản lý tài khoản. (2) Tìm tài khoản cần xử lý hoặc chọn cấp tài khoản mới. (3) Hệ thống hiển thị thông tin tài khoản và các thao tác được phép thực hiện. (4) Người dùng nhập thông tin, chọn vai trò hoặc trạng thái cần cập nhật. (5) Người dùng xác nhận; hệ thống kiểm tra thông tin và quyền thực hiện. (6) Hệ thống ghi nhận tài khoản hoặc thay đổi hợp lệ và thông báo thành công.

**Ngoại lệ theo đặc tả:** - Email hoặc tên đăng nhập bị trùng -> Hệ thống yêu cầu sử dụng thông tin khác. - Vai trò hoặc tài khoản nằm ngoài phạm vi quản lý -> Hệ thống không cho thực hiện. - Tài khoản không còn tồn tại hoặc thay đổi trạng thái không hợp lệ -> Hệ thống thông báo và giữ nguyên thông tin.

**Ràng buộc và cách kiểm tra:** Account trả về theo cấu trúc account/role/lifecycle. Phạm vi platform quản lý SYSTEM_ADMIN/PARTNER_ADMIN/CUSTOMER; partner quản lý PARKING_MANAGER/EMPLOYEE; quản lý bãi chỉ quản lý EMPLOYEE được phân công. Đổi vai trò/trạng thái và đọc tài khoản đều phải xét phạm vi.

**Giới hạn kiểm chứng hiện tại:** Luồng khóa/ngưng đang gặp BUG-002; phần chuyển trạng thái phía sau điểm lỗi chưa chạy hết.

### UC04 Quản lý vai trò và phân quyền

**Tác nhân theo đặc tả:** System Admin (Quản trị hệ thống) hoặc người được cấp quyền quản lý vai trò.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền quản lý vai trò, phân quyền. - Các quyền chức năng cần gán đã được xác định trong hệ thống.

**Các bước theo đặc tả:** (1) Người quản trị mở chức năng quản lý vai trò và phân quyền. (2) Chọn một vai trò cần cập nhật hoặc tạo vai trò mới. (3) Nhập thông tin vai trò và xem danh sách quyền được phép quản lý. (4) Chọn hoặc bỏ chọn các quyền phù hợp với nhiệm vụ của vai trò. (5) Nhấn lưu; hệ thống kiểm tra thông tin và phạm vi phân quyền. (6) Hệ thống cập nhật vai trò, quyền sử dụng và thông báo thành công.

**Ngoại lệ theo đặc tả:** - Thông tin vai trò bị trùng hoặc còn thiếu -> Hệ thống yêu cầu điều chỉnh. - Quyền được chọn vượt quá thẩm quyền của người thực hiện -> Hệ thống không cho lưu. - Vai trò không được phép thay đổi hoặc ngưng sử dụng -> Hệ thống thông báo lý do và giữ nguyên vai trò.

**Ràng buộc và cách kiểm tra:** Chỉ người có quyền quản lý vai trò được tạo/sửa/ngưng và đồng bộ quyền. Vai trò hệ thống không được sửa/ngưng; role mới là role thường. Gán quyền được kiểm tra bằng đọc lại đúng tập permissionId.

**Giới hạn kiểm chứng hiện tại:** Chưa mô phỏng toàn bộ giới hạn ủy quyền động với một tài khoản quản trị mới có tập quyền giới hạn.

### UC05 Đăng ký trở thành đối tác

**Tác nhân theo đặc tả:** Guest (Người đăng ký trở thành đối tác).

**Tiền điều kiện theo đặc tả:** - Người đăng ký có thông tin liên hệ và thông tin đơn vị vận hành cần thiết. - Thông tin tài khoản đăng ký đáp ứng điều kiện sử dụng của hệ thống.

**Các bước theo đặc tả:** (1) Người dùng mở chức năng đăng ký trở thành đối tác. (2) Nhập thông tin tài khoản, người liên hệ và đơn vị vận hành theo yêu cầu. (3) Kiểm tra thông tin và gửi đăng ký. (4) Hệ thống kiểm tra dữ liệu, ghi nhận đăng ký và hướng dẫn xác thực tài khoản. (5) Người dùng xác thực, đăng nhập và hoàn thiện hồ sơ đối tác. (6) Hệ thống ghi nhận hồ sơ để xét duyệt và cho phép người dùng theo dõi kết quả.

**Ngoại lệ theo đặc tả:** - Thông tin đăng ký bị trùng hoặc không hợp lệ -> Hệ thống yêu cầu kiểm tra lại. - Hồ sơ còn thiếu thông tin -> Hệ thống yêu cầu bổ sung trước khi hoàn tất xét duyệt. - Hồ sơ bị từ chối -> Người dùng xem lý do, điều chỉnh thông tin và gửi lại theo quy định.

**Ràng buộc và cách kiểm tra:** Hồ sơ đối tác gồm tài khoản, liên hệ và đơn vị. Backend dùng cả PublicAuthPolicy và PartnerRegistrationPolicy; kiểm tra tổ chức, điện thoại, email, mật khẩu, hồ sơ PENDING và yêu cầu xác thực.

**Giới hạn kiểm chứng hiện tại:** Chưa hoàn tất email, hồ sơ/ảnh/địa chỉ đối tác và gửi lại hồ sơ sau từ chối.

### UC06 Xét duyệt đăng ký đối tác

**Tác nhân theo đặc tả:** System Admin (Quản trị hệ thống).

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền xét duyệt đăng ký đối tác. - Có hồ sơ đăng ký đang chờ xét duyệt.

**Các bước theo đặc tả:** (1) Người quản trị mở danh sách đăng ký đối tác. (2) Chọn hồ sơ cần xét duyệt và xem thông tin chi tiết. (3) Kiểm tra thông tin người đăng ký, đơn vị vận hành và mức độ đầy đủ của hồ sơ. (4) Chọn chấp thuận hoặc từ chối; nhập lý do khi từ chối. (5) Hệ thống kiểm tra điều kiện và ghi nhận kết quả xét duyệt. (6) Nếu được chấp thuận, hệ thống ghi nhận đơn vị đối tác và kích hoạt quyền quản trị đối tác; thông báo kết quả cho người đăng ký.

**Ngoại lệ theo đặc tả:** - Hồ sơ chưa đầy đủ hoặc chưa đáp ứng điều kiện -> Hệ thống không cho chấp thuận. - Từ chối nhưng chưa nhập lý do -> Hệ thống yêu cầu bổ sung lý do. - Hồ sơ đã được xử lý -> Hệ thống hiển thị kết quả hiện tại và không xét duyệt lại.

**Ràng buộc và cách kiểm tra:** Xét duyệt cần ORGANIZATION_REGISTRATION_REVIEW_ALL. Chấp thuận cần email đã xác thực và hồ sơ hợp lệ; từ chối cần note. Hồ sơ đã xử lý phải bị chặn khi duyệt lại. Các quyết định không hợp lệ phải giữ nguyên trạng thái.

**Giới hạn kiểm chứng hiện tại:** Chưa kiểm chứng chấp thuận thành công với hồ sơ đầy đủ đã xác thực email.

### UC07 Quản lý bãi xe và sơ đồ đỗ xe

**Tác nhân theo đặc tả:** Partner Admin (Quản trị đối tác), Parking Manager (Quản lý bãi xe) theo quyền được cấp.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền quản lý bãi xe tương ứng. - Đơn vị đối tác đã được chấp thuận tham gia hệ thống.

**Các bước theo đặc tả:** (1) Người dùng mở chức năng quản lý bãi xe và chọn bãi cần xử lý hoặc thêm bãi mới. (2) Nhập hoặc cập nhật tên bãi, vị trí và thông tin hoạt động. (3) Thiết lập tầng, khu vực, cổng, làn và sức chứa phù hợp. (4) Bố trí chỗ đỗ và cập nhật sơ đồ đối với khu vực quản lý theo từng vị trí. (5) Kiểm tra thông tin và xác nhận lưu hoặc áp dụng sơ đồ. (6) Hệ thống kiểm tra cấu trúc, ghi nhận thông tin hợp lệ và thông báo thành công.

**Ngoại lệ theo đặc tả:** - Thông tin bãi hoặc cấu trúc khu vực không hợp lệ -> Hệ thống yêu cầu điều chỉnh. - Thay đổi ảnh hưởng đến chỗ đang được sử dụng hoặc đã phân bổ -> Hệ thống cảnh báo và không áp dụng thay đổi không phù hợp. - Người dùng không có quyền đối với bãi đã chọn -> Hệ thống từ chối thao tác.

**Ràng buộc và cách kiểm tra:** Bãi mới bắt đầu ở SETUP; cấu trúc gồm tầng/khu/cổng/làn. Địa chỉ CURRENT/LEGACY và tọa độ có ràng buộc. Layout draft dùng draftRevision để chống ghi đè; manager chỉ truy cập bãi được phân công.

**Giới hạn kiểm chứng hiện tại:** BUG-001 chặn bãi fixture. Chưa chạy hết sơ đồ draft, publish hợp lệ và bảo vệ chỗ đang dùng/đã phân bổ.

### UC08 Quản lý loại vé và bảng giá

**Tác nhân theo đặc tả:** Partner Admin (Quản trị đối tác), Parking Manager (Quản lý bãi xe) theo quyền được cấp.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền quản lý loại vé, bảng giá. - Bãi xe và loại phương tiện phục vụ đã được xác định.

**Các bước theo đặc tả:** (1) Người dùng chọn chức năng quản lý loại vé hoặc bảng giá. (2) Chọn dữ liệu cần cập nhật hoặc thêm loại vé, bảng giá mới. (3) Nhập tên, mức phí, thời hạn hoặc cách tính phí phù hợp. (4) Chọn bãi xe, loại phương tiện và thời gian áp dụng. (5) Xác nhận lưu; hệ thống kiểm tra thông tin và điều kiện áp dụng giá. (6) Người dùng kích hoạt hoặc ngưng áp dụng khi đủ điều kiện; hệ thống ghi nhận và thông báo kết quả.

**Ngoại lệ theo đặc tả:** - Mức phí, thời hạn hoặc thông tin bắt buộc không hợp lệ -> Hệ thống yêu cầu nhập lại. - Điều kiện áp dụng bị trùng hoặc mâu thuẫn -> Hệ thống thông báo để người dùng điều chỉnh. - Bãi xe hoặc loại phương tiện không thuộc phạm vi quản lý -> Hệ thống không cho áp dụng.

**Ràng buộc và cách kiểm tra:** Mã loại vé hiện chỉ hỗ trợ DAILY/MONTHLY/QUARTERLY/YEARLY/FREE. Kế hoạch và quy tắc giá có DRAFT/ACTIVE/INACTIVE. Chặn mã trùng, kỳ hiệu lực chồng lấn, tiền/priority âm và cặp timeFrom/timeTo sai. Dữ liệu QA không thay thế bảng giá vận hành.

**Giới hạn kiểm chứng hiện tại:** BUG-001 chặn vòng đời quy tắc giá trên bãi riêng. Kích hoạt kế hoạch giá không xung đột cần tenant/khoảng thời gian QA phù hợp.

### UC09 Quản lý nhân viên

**Tác nhân theo đặc tả:** Partner Admin (Quản trị đối tác), Parking Manager (Quản lý bãi xe) theo quyền được cấp.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền quản lý nhân viên. - Nhân viên đã có tài khoản nội bộ và thuộc phạm vi được phép quản lý.

**Các bước theo đặc tả:** (1) Người quản lý mở danh sách nhân viên. (2) Tìm và chọn nhân viên cần xem hoặc cập nhật. (3) Hệ thống hiển thị hồ sơ, tình trạng làm việc và thông tin bãi được phân công. (4) Người quản lý cập nhật thông tin hoặc thực hiện thay đổi bố trí, trạng thái làm việc. (5) Xác nhận thao tác; hệ thống kiểm tra thông tin và các ràng buộc liên quan. (6) Hệ thống ghi nhận thay đổi hợp lệ và thông báo thành công.

**Ngoại lệ theo đặc tả:** - Chưa có tài khoản nhân viên -> Người có thẩm quyền thực hiện cấp tài khoản trước. - Thông tin cập nhật thiếu hoặc không hợp lệ -> Hệ thống yêu cầu kiểm tra lại. - Thay đổi ảnh hưởng đến lịch phân công hoặc vượt phạm vi quản lý -> Hệ thống cảnh báo và yêu cầu xử lý phù hợp.

**Ràng buộc và cách kiểm tra:** Account mới cấp chưa đồng nghĩa đã có employee nghiệp vụ hoàn chỉnh. Đọc, lịch sử và cập nhật employee theo phạm vi quản lý. Ca cập nhật yêu cầu nhân viên QA đã hoàn tất onboarding, được khôi phục dữ liệu sau khi kiểm tra.

**Giới hạn kiểm chứng hiện tại:** Thiếu readyEmployeeId. Chưa kiểm chứng hết chuyển bãi, ảnh đại diện và thay đổi trạng thái khi vướng lịch phân công.

### UC10 Quản lý ca trực và phân công nhân viên

**Tác nhân theo đặc tả:** Parking Manager (Quản lý bãi xe), Partner Admin (Quản trị đối tác); Employee (Nhân viên) đối với ca được phân công và thao tác được cấp quyền.

**Tiền điều kiện theo đặc tả:** - Người dùng đã đăng nhập và có quyền thao tác với lịch hoặc ca trực. - Bãi xe, khung ca và nhân viên phục vụ đã được thiết lập.

**Các bước theo đặc tả:** (1) Người quản lý chọn bãi xe và khoảng thời gian cần lập lịch. (2) Tạo lịch ca trực và xem danh sách phân công dự kiến. (3) Kiểm tra, bổ sung hoặc điều chỉnh nhân viên cho từng ca. (4) Hệ thống kiểm tra lịch làm việc và điều kiện phân công. (5) Người quản lý xác nhận lịch; hệ thống ghi nhận ca trực và nhân viên phụ trách. (6) Khi thực hiện ca, người có quyền mở ca, ghi nhận thông tin cần thiết và đóng ca khi hoàn tất. (7) Hệ thống cập nhật tình trạng ca trực để người dùng theo dõi.

**Ngoại lệ theo đặc tả:** - Thiếu nhân viên phù hợp hoặc lịch làm việc bị xung đột -> Hệ thống yêu cầu điều chỉnh phân công. - Cần thay người hoặc đổi ca -> Người có quyền cập nhật và xác nhận lại phân công. - Ca không đủ điều kiện mở, đóng hoặc hủy -> Hệ thống thông báo và không thay đổi trạng thái.

**Ràng buộc và cách kiểm tra:** Tuần bắt đầu thứ Hai, không sinh lịch cho tuần quá khứ. Cần đúng 3 template hoạt động, khác loại và không chồng thời gian. Sinh 21 ca DRAFT; kiểm tra trùng tuần, thiếu nhân sự, mở ca sai trạng thái và quyền xem lịch riêng của Employee.

**Giới hạn kiểm chứng hiện tại:** BUG-001 chặn fixture sinh lịch. Chưa kiểm chứng đủ nhân sự, swap/thay người, duyệt lịch và mở/đóng ca thành công.

## Đường dẫn đối chiếu source

Repository ứng dụng được phân tích: `C:\DiskD\VehicleManagementProject`. Backend nằm trong `vehicle-management-backend/vehicle-management`; frontend trong `vehicle-management-frontend/vehicle_management_react`.

| Phần | Source chính |
| --- | --- |
| Đăng ký, đăng nhập | PublicAuthController, PublicAuthUseCaseImpl, PublicAuthPolicy; LoginPage.tsx, oidcClient.ts, oidcSession.ts |
| Tài khoản, vai trò | ProvisionedAccountController/UseCaseImpl/Policy; RoleController/RolePolicy; RolePermissionController; AccountListPage.tsx, RoleListPage.tsx |
| Đối tác | PartnerRegistrationController/UseCaseImpl/Policy; PartnerRegistrationPage.tsx, OnboardingApprovalHub |
| Bãi và sơ đồ | ParkingLotController/Policy, ParkingLevelController, ZoneController, GateController, LaneController, ParkingLayoutController; ParkingLotOverviewPage, ParkingLotStructurePage |
| Vé, giá | TicketTypeController/Policy, PricePlanController/Policy, PriceRuleController/Policy; PricePlanListPage, PriceRuleListPage |
| Nhân viên | EmployeeController/UseCaseImpl/Policy, EmployeeAccessGuard; EmployeeListPage |
| Ca trực | ShiftController/UseCaseImpl/Policy, ShiftTemplateController/Policy, ShiftAssignmentController/Policy; ShiftSchedulePage |

Các case ID, endpoint/form và oracle cụ thể nằm trong [TEST_CASE_CATALOG.md](TEST_CASE_CATALOG.md). Lỗi và dữ liệu còn thiếu nằm trong [FINDINGS.md](FINDINGS.md).
