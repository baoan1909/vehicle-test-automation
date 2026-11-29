# Danh mục test case UC01 đến UC10

Nguồn thực thi: `Include/data/UCxx_*.json` và `Keywords/qa`. Mỗi dòng tương ứng một TC gốc trong Katalon. Ca nhiều bước dùng workflow có phép kiểm tra và dọn dẹp riêng.

## UC01

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC01_API_001_ThieuThongTinBatBuoc` | Đăng ký thiếu thông tin bắt buộc | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_002_TenDangNhapQuaNgan` | Tên đăng nhập ngắn hơn 4 ký tự | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_003_TenDangNhapQuaDai` | Tên đăng nhập dài hơn 50 ký tự | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_004_TenDangNhapSaiDinhDang` | Tên đăng nhập bắt đầu bằng chữ số | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_005_EmailKhongHopLe` | Email không hợp lệ | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_006_MatKhauQuaNgan` | Mật khẩu ngắn hơn 8 ký tự | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_007_MatKhauThieuDoPhucTap` | Mật khẩu thiếu các nhóm ký tự bắt buộc | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_008_MatKhauQuaDai` | Mật khẩu dài hơn 64 ký tự | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_009_MatKhauChuaKhoangTrang` | Mật khẩu chứa khoảng trắng | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_010_HoTenKhongHopLe` | Họ tên chứa chữ số không được hỗ trợ | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_011_TuChoiKyTuDieuKhien` | Tên đăng nhập chứa ký tự điều khiển | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_012_TuChoiTenMienDanhRieng` | Email dùng tên miền dành riêng cho tài khoản đã xóa | `anonymous` | `POST /public/auth/register` → HTTP 400 |
| `TC_UC01_API_013_EmailDaTonTai` | Đăng ký với email đã tồn tại | `anonymous` | `POST /public/auth/register` → HTTP 409 |
| `TC_UC01_API_014_DangKyVaBaoVeQuyenTaiKhoan` | Tạo khách hàng PENDING, yêu cầu xác thực, chống gán quyền và phát hiện username trùng | `anonymous` | `Workflows.customerRegistration`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC01_API_015_GuiLaiXacThucEmailSai` | Gửi lại xác thực với email sai định dạng | `anonymous` | `POST /public/auth/resend-verification-email` → HTTP 400 |
| `TC_UC01_API_016_GuiLaiXacThucKhongTietLoTaiKhoan` | Email chưa tồn tại vẫn trả thông báo chung khi gửi lại xác thực | `anonymous` | `POST /public/auth/resend-verification-email` → HTTP 200 |
| `TC_UC01_UI_001_HienThiFormDangKy` | Hiển thị đủ trường đăng ký khách hàng | `anonymous` | `/register`; Tạo tài khoản mới |
| `TC_UC01_UI_002_BoTrongFormDangKy` | Hiển thị lỗi khi bỏ trống form đăng ký | `anonymous` | `/register`; Vui lòng kiểm tra lại các thông tin đăng ký. |
| `TC_UC01_UI_003_EmailSaiDinhDang` | Kiểm tra email sai ngay trên giao diện | `anonymous` | `/register`; Vui lòng kiểm tra lại các thông tin đăng ký. |
| `TC_UC01_UI_004_MatKhauXacNhanKhongKhop` | Mật khẩu xác nhận không khớp | `anonymous` | `/register`; Vui lòng kiểm tra lại các thông tin đăng ký. |
| `TC_UC01_UI_005_ChuaDongYDieuKhoan` | Chưa đồng ý điều khoản sử dụng | `anonymous` | `/register`; Vui lòng đồng ý điều khoản sử dụng và chính sách bảo mật. |

## UC02

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC02_API_001_PhienDangNhap_customer` | Phiên xác thực đúng vai trò customer | `customer` | `GET /iam/accounts/current-access` → HTTP 200; roleCode=CUSTOMER, accountStatus=ACTIVE, accessState=ACTIVE |
| `TC_UC02_API_002_PhienDangNhap_employee` | Phiên xác thực đúng vai trò employee | `employee` | `GET /iam/accounts/current-access` → HTTP 200; roleCode=EMPLOYEE, accountStatus=ACTIVE, accessState=ACTIVE |
| `TC_UC02_API_003_PhienDangNhap_parking_manager` | Phiên xác thực đúng vai trò parking_manager | `parking_manager` | `GET /iam/accounts/current-access` → HTTP 200; roleCode=PARKING_MANAGER, accountStatus=ACTIVE, accessState=ACTIVE |
| `TC_UC02_API_004_PhienDangNhap_partner_admin` | Phiên xác thực đúng vai trò partner_admin | `partner_admin` | `GET /iam/accounts/current-access` → HTTP 200; roleCode=PARTNER_ADMIN, accountStatus=ACTIVE, accessState=ACTIVE |
| `TC_UC02_API_005_PhienDangNhap_system_admin` | Phiên xác thực đúng vai trò system_admin | `system_admin` | `GET /iam/accounts/current-access` → HTTP 200; roleCode=SYSTEM_ADMIN, accountStatus=ACTIVE, accessState=ACTIVE |
| `TC_UC02_API_006_TuChoiPhienChuaXacThuc` | Thiếu access token không được đọc trạng thái tài khoản | `anonymous` | `GET /iam/accounts/current-access` → HTTP 401 |
| `TC_UC02_API_007_TuChoiTokenKhongHopLe` | Token không hợp lệ không tạo được phiên | `anonymous` | `GET /iam/accounts/current-access` → HTTP 401 |
| `TC_UC02_UI_001_DangNhapThanhCong` | Đăng nhập giao diện và xác nhận phiên customer | `customer` | Đăng nhập thật; kiểm tra portal, roleCode và accessState của phiên UI |
| `TC_UC02_UI_002_DangNhapNhanVien` | Đăng nhập giao diện và xác nhận phiên employee | `employee` | Đăng nhập thật; kiểm tra portal, roleCode và accessState của phiên UI |
| `TC_UC02_UI_003_DangNhapQuanLyBai` | Đăng nhập giao diện và xác nhận phiên parking_manager | `parking_manager` | Đăng nhập thật; kiểm tra portal, roleCode và accessState của phiên UI |
| `TC_UC02_UI_004_DangNhapQuanTriDoiTac` | Đăng nhập giao diện và xác nhận phiên partner_admin | `partner_admin` | Đăng nhập thật; kiểm tra portal, roleCode và accessState của phiên UI |
| `TC_UC02_UI_005_DangNhapQuanTriHeThong` | Đăng nhập giao diện và xác nhận phiên system_admin | `system_admin` | Đăng nhập thật; kiểm tra portal, roleCode và accessState của phiên UI |
| `TC_UC02_UI_006_DangNhapSaiThongTin` | Thông tin sai phải hiển thị lỗi xác thực | `anonymous` | Thông tin sai; thông báo lỗi Keycloak; không tạo phiên ứng dụng |
| `TC_UC02_UI_007_BaoVeTrangQuanTri` | Khách chưa đăng nhập bị chuyển đến trang xác thực | `anonymous` | Trang quản trị chuyển đến Keycloak khi chưa xác thực |

## UC03

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC03_API_001_DocTaiKhoan_system_admin` | Đọc danh sách tài khoản theo phạm vi system_admin | `system_admin` | `GET /iam/accounts/provisioned` → HTTP 200 |
| `TC_UC03_API_002_DocTaiKhoan_partner_admin` | Đọc danh sách tài khoản theo phạm vi partner_admin | `partner_admin` | `GET /iam/accounts/provisioned` → HTTP 200 |
| `TC_UC03_API_003_DocTaiKhoan_parking_manager` | Đọc danh sách tài khoản theo phạm vi parking_manager | `parking_manager` | `GET /iam/accounts/provisioned` → HTTP 200 |
| `TC_UC03_API_004_TuChoiDocTaiKhoan_anonymous` | Từ chối danh sách tài khoản đối với anonymous | `anonymous` | `GET /iam/accounts/provisioned` → HTTP 401 |
| `TC_UC03_API_005_TuChoiDocTaiKhoan_customer` | Từ chối danh sách tài khoản đối với customer | `customer` | `GET /iam/accounts/provisioned` → HTTP 403 |
| `TC_UC03_API_006_TuChoiDocTaiKhoan_employee` | Từ chối danh sách tài khoản đối với employee | `employee` | `GET /iam/accounts/provisioned` → HTTP 403 |
| `TC_UC03_API_007_TimTaiKhoanKhongTonTai` | Tìm kiếm tài khoản không có kết quả | `partner_admin` | `GET /iam/accounts/provisioned?keyword=${unique}` → HTTP 200; danh sách rỗng |
| `TC_UC03_API_008_TaiKhoanKhongTonTai` | Tra cứu UUID tài khoản không tồn tại | `system_admin` | `GET /iam/accounts/provisioned/${uuid}` → HTTP 404 |
| `TC_UC03_API_009_MaTaiKhoanSaiDinhDang` | UUID tài khoản sai định dạng | `system_admin` | `GET /iam/accounts/provisioned/invalid-id` → HTTP 400 |
| `TC_UC03_API_010_CapTaiKhoanThieuDuLieu` | Cấp tài khoản thiếu dữ liệu | `partner_admin` | `POST /iam/accounts/provisioned` → HTTP 400 |
| `TC_UC03_API_011_CapTaiKhoanSaiVaiTro` | Không chấp nhận mã vai trò không có trong enum | `partner_admin` | `POST /iam/accounts/provisioned` → HTTP 400 |
| `TC_UC03_API_012_DoiTacKhongDuocCapSystemAdmin` | Partner Admin không được cấp System Admin | `partner_admin` | `POST /iam/accounts/provisioned` → HTTP 403 |
| `TC_UC03_API_013_CapVaQuanLyTrangThaiTaiKhoan` | Cấp tài khoản riêng, kiểm tra trùng, đổi trạng thái và từ chối chuyển trạng thái không hợp lệ | `partner_admin` | `Workflows.provisionedAccountLifecycle`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC03_API_014_ChanTruyCapTaiKhoanNgoaiToChuc` | Chặn đọc tài khoản ngoài phạm vi tổ chức | `partner_admin` | `Workflows.accountScope`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC03_UI_001_MoDanhSachTaiKhoan` | System Admin xem khu vực quản lý tài khoản | `system_admin` | `/admin/account`; Danh sách tài khoản |
| `TC_UC03_UI_002_TimKiemTaiKhoanTrenGiaoDien` | Tìm kiếm không có tài khoản phù hợp | `system_admin` | `/admin/account`; Danh sách tài khoản |

## UC04

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC04_API_001_DocVaiTro` | System Admin đọc danh sách vai trò | `system_admin` | `GET /iam/roles` → HTTP 200 |
| `TC_UC04_API_002_DocDanhMucQuyen` | System Admin đọc danh mục quyền | `system_admin` | `GET /permissions` → HTTP 200 |
| `TC_UC04_API_003_TuChoiQuanLyVaiTro_anonymous` | Từ chối quản lý vai trò đối với anonymous | `anonymous` | `GET /iam/roles` → HTTP 401 |
| `TC_UC04_API_004_TuChoiQuanLyVaiTro_customer` | Từ chối quản lý vai trò đối với customer | `customer` | `GET /iam/roles` → HTTP 403 |
| `TC_UC04_API_005_TuChoiQuanLyVaiTro_partner_admin` | Từ chối quản lý vai trò đối với partner_admin | `partner_admin` | `GET /iam/roles` → HTTP 403 |
| `TC_UC04_API_006_TaoVaiTroThieuThongTin` | Vai trò thiếu mã và tên | `system_admin` | `POST /iam/roles` → HTTP 400 |
| `TC_UC04_API_007_MaVaiTroSaiDinhDang` | Mã vai trò chứa ký tự không hợp lệ | `system_admin` | `POST /iam/roles` → HTTP 400 |
| `TC_UC04_API_008_VaiTroKhongTonTai` | Không trả vai trò với UUID không tồn tại | `system_admin` | `GET /iam/roles/${uuid}` → HTTP 404 |
| `TC_UC04_API_009_DocQuyenCuaVaiTro` | Đọc quyền đang gán cho vai trò khách hàng | `system_admin` | `GET /roles/${role}/permissions` → HTTP 200 |
| `TC_UC04_API_010_DoiTacKhongDuocGanQuyen` | Partner Admin không được gán quyền vai trò | `partner_admin` | `PUT /roles/${role}/permissions` → HTTP 403 |
| `TC_UC04_API_011_TaoSuaGanThuHoiQuyenVaNgungVaiTro` | Tạo/sửa vai trò riêng, gán đúng tập quyền, thu hồi và ngưng vai trò | `system_admin` | `Workflows.roleLifecycle`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC04_API_012_BaoVeVaiTroHeThong` | Không sửa hoặc ngưng vai trò hệ thống | `system_admin` | `Workflows.protectedSystemRole`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC04_UI_001_MoQuanLyVaiTro` | Hiển thị chức năng quản lý vai trò | `system_admin` | `/admin/role`; Phân quyền vai trò |

## UC05

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC05_API_001_ThieuThongTinDangKy` | Hồ sơ đối tác thiếu dữ liệu | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_002_EmailKhongHopLe` | Email đăng ký đối tác không hợp lệ | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_003_SoDienThoaiKhongHopLe` | Số điện thoại đối tác chứa chữ | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_004_MaDonViKhongHopLe` | Mã đơn vị chứa ký tự không hợp lệ | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_005_ThieuTenDonVi` | Hồ sơ thiếu tên đơn vị | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_006_MatKhauYeu` | Đăng ký đối tác với mật khẩu yếu | `anonymous` | `POST /public/partner-registrations` → HTTP 400 |
| `TC_UC05_API_007_TrungEmailTaiKhoan` | Hồ sơ đối tác dùng email đã tồn tại | `anonymous` | `POST /public/partner-registrations` → HTTP 409 |
| `TC_UC05_API_008_DangKyDoiTacChoXacThucVaXetDuyet` | Tạo đối tác PENDING và kiểm tra request đã được lưu | `anonymous` | `Workflows.partnerRegistration`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC05_UI_001_HienThiFormDangKyDoiTac` | Hiển thị trường tài khoản và thông tin tổ chức | `anonymous` | `/become-a-partner`; Đăng ký tài khoản đối tác |
| `TC_UC05_UI_002_BoTrongHoSoDoiTac` | Đánh dấu các trường bắt buộc của hồ sơ đối tác | `anonymous` | `/become-a-partner`; Vui lòng kiểm tra các thông tin được đánh dấu bên dưới. |
| `TC_UC05_UI_003_ChuaDongYDieuKhoanDoiTac` | Đăng ký đối tác yêu cầu đồng ý điều khoản | `anonymous` | `/become-a-partner`; Vui lòng đồng ý Điều khoản sử dụng và Chính sách bảo mật. |
| `TC_UC05_UI_004_MatKhauDoiTacKhongKhop` | Mật khẩu xác nhận của đối tác không khớp | `anonymous` | `/become-a-partner`; Vui lòng kiểm tra các thông tin được đánh dấu bên dưới. |

## UC06

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC06_API_001_DocHoSoChoDuyet` | System Admin đọc hồ sơ chờ duyệt | `system_admin` | `GET /iam/partner-registrations?status=PENDING` → HTTP 200 |
| `TC_UC06_API_002_TuChoiXetDuyet_anonymous` | Từ chối quyền xét duyệt đối với anonymous | `anonymous` | `GET /iam/partner-registrations` → HTTP 401 |
| `TC_UC06_API_003_TuChoiXetDuyet_customer` | Từ chối quyền xét duyệt đối với customer | `customer` | `GET /iam/partner-registrations` → HTTP 403 |
| `TC_UC06_API_004_TuChoiXetDuyet_partner_admin` | Từ chối quyền xét duyệt đối với partner_admin | `partner_admin` | `GET /iam/partner-registrations` → HTTP 403 |
| `TC_UC06_API_005_TuChoiXetDuyet_parking_manager` | Từ chối quyền xét duyệt đối với parking_manager | `parking_manager` | `GET /iam/partner-registrations` → HTTP 403 |
| `TC_UC06_API_006_HoSoKhongTonTai` | Không đọc được hồ sơ đối tác không tồn tại | `system_admin` | `GET /iam/partner-registrations/${uuid}` → HTTP 404 |
| `TC_UC06_API_007_TuChoiThieuLyDo` | Từ chối hồ sơ yêu cầu lý do | `system_admin` | `POST /iam/partner-registrations/${uuid}/reject` → HTTP 400 |
| `TC_UC06_API_008_KhongDuyetLaiHoSoDaXuLy` | Không chấp thuận lại hồ sơ đã xử lý | `system_admin` | `POST /iam/partner-registrations/${existingPartnerRequest}/approve` → HTTP 409 |
| `TC_UC06_API_009_XetDuyetVaBaoVeTrangThaiHoSo` | Chặn duyệt email chưa xác thực, từ chối đúng lý do và không xét duyệt lại | `system_admin` | `Workflows.partnerReview`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC06_UI_001_MoKhuVucDuyetOnboarding` | Mở khu vực duyệt onboarding bằng tài khoản hệ thống | `system_admin` | `/admin/account?tab=onboarding`; Duyệt onboarding |

## UC07

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC07_API_001_DocBaiXe_partner_admin` | Đọc bãi xe đúng phạm vi partner_admin | `partner_admin` | `GET /parking/parking-lots` → HTTP 200 |
| `TC_UC07_API_002_DocBaiXe_parking_manager` | Đọc bãi xe đúng phạm vi parking_manager | `parking_manager` | `GET /parking/parking-lots` → HTTP 200 |
| `TC_UC07_API_003_TuChoiQuanLyBai_anonymous` | Từ chối quyền quản lý bãi xe đối với anonymous | `anonymous` | `GET /parking/parking-lots` → HTTP 401 |
| `TC_UC07_API_004_TuChoiQuanLyBai_customer` | Từ chối quyền quản lý bãi xe đối với customer | `customer` | `GET /parking/parking-lots` → HTTP 403 |
| `TC_UC07_API_005_DocChiTietBaiXe` | Đọc chi tiết bãi xe được phân quyền | `partner_admin` | `GET /parking/parking-lots/${lot}` → HTTP 200 |
| `TC_UC07_API_006_ChanDocBaiNgoaiPhanCong` | Parking Manager không được đọc bãi ngoài phân công | `parking_manager` | `GET /parking/parking-lots/${foreignLot}` → HTTP 403 |
| `TC_UC07_API_007_BaiXeKhongTonTai` | Không trả bãi xe với UUID không tồn tại | `partner_admin` | `GET /parking/parking-lots/${uuid}` → HTTP 404 |
| `TC_UC07_API_008_SucChuaAm` | Không chấp nhận sức chứa âm | `partner_admin` | `POST /parking/parking-lots` → HTTP 400 |
| `TC_UC07_API_009_ThieuTenBai` | Tên bãi xe bắt buộc | `partner_admin` | `POST /parking/parking-lots` → HTTP 400 |
| `TC_UC07_API_010_ViDoVuotGioiHan` | Vĩ độ ngoài khoảng cho phép | `partner_admin` | `POST /parking/parking-lots` → HTTP 400 |
| `TC_UC07_API_011_DiaChiCuThieuMaPhuong` | Địa chỉ theo hệ cũ thiếu mã phường cũ | `partner_admin` | `POST /parking/parking-lots` → HTTP 400 |
| `TC_UC07_API_012_TaoCauTrucBaiTangKhuCongLan` | Tạo bãi SETUP, tầng, khu, cổng, làn và kiểm tra quan hệ | `partner_admin` | `Workflows.parkingStructure`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC07_API_013_LuuBanNhapVaChanXungDotSoDo` | Lưu draft, từ chối revision cũ, giữ dữ liệu và hủy bản nháp | `partner_admin` | `Workflows.parkingLayout`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC07_UI_001_MoTongQuanBaiXe` | Partner Admin xem tổng quan bãi xe | `partner_admin` | `/admin/parking-lots`; Mức độ hoàn thiện cấu hình |
| `TC_UC07_UI_002_MoCauTrucBaiXe` | Parking Manager mở cấu trúc bãi xe được phân công | `parking_manager` | `/admin/parking-structure`; Cấu trúc bãi xe |

## UC08

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC08_API_001_DocLoaiVe` | Partner Admin đọc LoaiVe | `partner_admin` | `GET /catalog/ticket-types` → HTTP 200 |
| `TC_UC08_API_002_KhachHangKhongDuocQuanLyLoaiVe` | Khách hàng không được quản trị LoaiVe | `customer` | `GET /catalog/ticket-types` → HTTP 403 |
| `TC_UC08_API_003_DocKeHoachGia` | Partner Admin đọc KeHoachGia | `partner_admin` | `GET /catalog/price-plans` → HTTP 200 |
| `TC_UC08_API_004_KhachHangKhongDuocQuanLyKeHoachGia` | Khách hàng không được quản trị KeHoachGia | `customer` | `GET /catalog/price-plans` → HTTP 403 |
| `TC_UC08_API_005_DocQuyTacGia` | Partner Admin đọc QuyTacGia | `partner_admin` | `GET /catalog/price-rules` → HTTP 200 |
| `TC_UC08_API_006_KhachHangKhongDuocQuanLyQuyTacGia` | Khách hàng không được quản trị QuyTacGia | `customer` | `GET /catalog/price-rules` → HTTP 403 |
| `TC_UC08_API_007_LoaiVeKhongHoTro` | Loại vé phải dùng mã nghiệp vụ được hỗ trợ | `partner_admin` | `POST /catalog/ticket-types` → HTTP 400 |
| `TC_UC08_API_008_LoaiVeTrungMa` | Không tạo trùng mã loại vé đã có trong tổ chức | `partner_admin` | `POST /catalog/ticket-types` → HTTP 409 |
| `TC_UC08_API_009_BangGiaThieuThongTin` | Kế hoạch giá thiếu thông tin bắt buộc | `partner_admin` | `POST /catalog/price-plans` → HTTP 400 |
| `TC_UC08_API_010_NgayKetThucTruocNgayBatDau` | Ngày kết thúc kế hoạch giá trước ngày bắt đầu | `partner_admin` | `POST /catalog/price-plans` → HTTP 400 |
| `TC_UC08_API_011_DoiTuongApDungKhongHopLe` | Đối tượng áp dụng ngoài enum | `partner_admin` | `POST /catalog/price-plans` → HTTP 400 |
| `TC_UC08_API_012_BangGiaKhongTonTai` | Không trả kế hoạch giá không tồn tại | `partner_admin` | `GET /catalog/price-plans/${uuid}` → HTTP 404 |
| `TC_UC08_API_013_TaoSuaKichHoatVaNgungBangGia` | Tạo và kích hoạt quy tắc giá trên bãi QA riêng | `partner_admin` | `Workflows.pricingLifecycle`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC08_API_014_TuChoiPhiAmVaKhungGioSai` | Chặn phí âm, mức ưu tiên âm và khung giờ không hợp lệ | `partner_admin` | `Workflows.invalidPriceRule`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC08_API_015_TaoSuaVaChanTrungThoiGianBangGia` | Tạo/sửa/ngưng kế hoạch giá, chặn mã trùng và kỳ hiệu lực chồng lấn | `partner_admin` | `Workflows.pricePlanLifecycle`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC08_UI_001_MoQuanLyKeHoachGia` | Partner Admin mở quản lý kế hoạch giá | `partner_admin` | `/admin/price-plans`; Kế hoạch giá |
| `TC_UC08_UI_002_MoQuanLyQuyTacGia` | Parking Manager mở quản lý quy tắc giá | `parking_manager` | `/admin/price-rules`; Quy tắc giá |

## UC09

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC09_API_001_DocNhanVien_partner_admin` | Đọc nhân viên trong phạm vi partner_admin | `partner_admin` | `GET /people/employees` → HTTP 200 |
| `TC_UC09_API_002_DocNhanVien_parking_manager` | Đọc nhân viên trong phạm vi parking_manager | `parking_manager` | `GET /people/employees` → HTTP 200 |
| `TC_UC09_API_003_TuChoiQuanLyNhanVien_anonymous` | Từ chối quản lý nhân viên đối với anonymous | `anonymous` | `GET /people/employees` → HTTP 401 |
| `TC_UC09_API_004_TuChoiQuanLyNhanVien_customer` | Từ chối quản lý nhân viên đối với customer | `customer` | `GET /people/employees` → HTTP 403 |
| `TC_UC09_API_005_TuChoiQuanLyNhanVien_employee` | Từ chối quản lý nhân viên đối với employee | `employee` | `GET /people/employees` → HTTP 403 |
| `TC_UC09_API_006_NhanVienKhongTonTai` | Không trả nhân viên không tồn tại | `partner_admin` | `GET /people/employees/${uuid}` → HTTP 404 |
| `TC_UC09_API_007_MaNhanVienSaiDinhDang` | UUID nhân viên sai định dạng | `partner_admin` | `GET /people/employees/invalid-id` → HTTP 400 |
| `TC_UC09_API_008_TimNhanVienKhongTonTai` | Bộ lọc không có nhân viên phù hợp | `partner_admin` | `GET /people/employees?keyword=${unique}` → HTTP 200; danh sách rỗng |
| `TC_UC09_API_009_XemLichSuCaNhanVien` | Đọc lịch sử ca trực của nhân viên được quản lý | `partner_admin` | `GET /people/employees/${employee}/recent-shifts?limit=5` → HTTP 200 |
| `TC_UC09_API_010_CapNhatHoSoNhanVienRieng` | Cập nhật nhân viên QA và giữ nguyên dữ liệu sau cập nhật không hợp lệ | `partner_admin` | `Workflows.employeeLifecycle`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC09_API_011_ChanDocNhanVienNgoaiPhamVi` | Parking Manager không đọc được nhân viên ngoài phạm vi quản lý | `partner_admin` | `Workflows.employeeScope`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC09_UI_001_MoDanhSachNhanVien` | Partner Admin mở danh sách nhân viên | `partner_admin` | `/admin/employee`; Danh sách nhân viên |

## UC10

| Mã TC | Mục tiêu | Vai trò | Đích kiểm tra / oracle |
| --- | --- | --- | --- |
| `TC_UC10_API_001_DocCaTruc_partner_admin` | Đọc danh sách ca trực theo quyền partner_admin | `partner_admin` | `GET /operations/shifts` → HTTP 200 |
| `TC_UC10_API_002_DocCaTruc_parking_manager` | Đọc danh sách ca trực theo quyền parking_manager | `parking_manager` | `GET /operations/shifts` → HTTP 200 |
| `TC_UC10_API_003_NhanVienDocLichCuaMinh` | Employee chỉ đọc lịch được phân công | `employee` | `GET /operations/shift-assignments/me` → HTTP 200 |
| `TC_UC10_API_004_TuChoiDocToanBoCa_anonymous` | Từ chối quyền đọc toàn bộ ca trực đối với anonymous | `anonymous` | `GET /operations/shifts` → HTTP 401 |
| `TC_UC10_API_005_TuChoiDocToanBoCa_customer` | Từ chối quyền đọc toàn bộ ca trực đối với customer | `customer` | `GET /operations/shifts` → HTTP 403 |
| `TC_UC10_API_006_TuChoiDocToanBoCa_employee` | Từ chối quyền đọc toàn bộ ca trực đối với employee | `employee` | `GET /operations/shifts` → HTTP 403 |
| `TC_UC10_API_007_CaTrucKhongTonTai` | Không trả ca trực không tồn tại | `partner_admin` | `GET /operations/shifts/${uuid}` → HTTP 404 |
| `TC_UC10_API_008_TaoLichThieuThongTin` | Sinh lịch thiếu bãi và ngày bắt đầu tuần | `partner_admin` | `POST /operations/work-schedules/generate-week` → HTTP 400 |
| `TC_UC10_API_009_TuanKhongBatDauThuHai` | Tuần làm việc phải bắt đầu vào thứ Hai | `partner_admin` | `POST /operations/work-schedules/generate-week` → HTTP 400 |
| `TC_UC10_API_010_KhongSinhLichTrongQuaKhu` | Không sinh lịch cho tuần đã qua | `partner_admin` | `POST /operations/work-schedules/generate-week` → HTTP 409 |
| `TC_UC10_API_011_KhoangNgayKhongHopLe` | Ngày bắt đầu sau ngày kết thúc khi lọc ca trực | `partner_admin` | `GET /operations/shifts?fromDate=2030-01-10&toDate=2030-01-01` → HTTP 400 |
| `TC_UC10_API_012_KhachHangKhongDuocSinhLich` | Khách hàng không được sinh lịch làm việc | `customer` | `POST /operations/work-schedules/generate-week` → HTTP 403 |
| `TC_UC10_API_013_Sinh21CaVaBaoVeTrangThaiLich` | Sinh đủ 21 ca DRAFT, chặn trùng tuần, chặn duyệt thiếu người và mở ca DRAFT | `partner_admin` | `Workflows.shiftGeneration`; kiểm tra trạng thái đọc lại và cleanup |
| `TC_UC10_UI_001_MoLichCaTruc` | Partner Admin mở lịch ca trực và phân công | `partner_admin` | `/admin/shifts`; Tổng quan tuần |

## UC11 đến UC20

Danh mục mở rộng được tách tại [UC11_UC20_TEST_CASE_CATALOG.md](UC11_UC20_TEST_CASE_CATALOG.md). Tổng dự án hiện có 326 TC: 144 TC UC01–UC10 và 182 TC UC11–UC20.
