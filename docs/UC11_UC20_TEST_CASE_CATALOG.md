# Danh mục test case UC11 đến UC20

Tổng 182 TC. Mỗi TC có preconditions, testSteps, expectedResults, sourceRefs trong file JSON cùng UC. Trạng thái thực thi nằm trong báo cáo, không được suy ra từ danh mục này.

## UC11 QuanLyKhachHang

Định nghĩa: `Include/data/UC11_QuanLyKhachHang.json`. Suite riêng: `Test Suites/UC11_UC20/UC11_QuanLyKhachHang/TS_UC11_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC11_API_001_DocDanhSach_system_admin | API | AUTHORIZATION | system_admin | system_admin xem khách hàng trong phạm vi |
| TC_UC11_API_002_DocDanhSach_partner_admin | API | AUTHORIZATION | partner_admin | partner_admin xem khách hàng trong phạm vi |
| TC_UC11_API_003_DocDanhSach_parking_manager | API | AUTHORIZATION | parking_manager | parking_manager xem khách hàng trong phạm vi |
| TC_UC11_API_004_DocDanhSach_employee | API | AUTHORIZATION | employee | employee xem khách hàng trong phạm vi |
| TC_UC11_API_005_ChuaDangNhap | API | AUTHORIZATION | anonymous | Chưa đăng nhập không đọc được khách hàng |
| TC_UC11_API_006_KhachHangKhongDocQuanTri | API | AUTHORIZATION | customer | Customer không được đọc danh sách quản trị |
| TC_UC11_API_007_TimKhongThay | API | VALIDATION | partner_admin | Từ khóa không tồn tại trả danh sách rỗng |
| TC_UC11_API_008_LocKhachHangActive | API | VALIDATION | partner_admin | Lọc khách hàng ACTIVE |
| TC_UC11_API_009_TrangThaiKhongHopLe | API | VALIDATION | system_admin | Từ chối trạng thái khách hàng không hợp lệ |
| TC_UC11_API_010_UUIDKhongHopLe | API | VALIDATION | system_admin | Từ chối mã khách hàng sai UUID |
| TC_UC11_API_011_KhachHangKhongTonTai | API | VALIDATION | system_admin | Khách hàng không tồn tại trả 404 |
| TC_UC11_API_012_XemHoSoTrongPhamVi | API | HAPPY_PATH | partner_admin | Đọc chi tiết khách hàng được phân quyền |
| TC_UC11_API_013_BaiNgoaiPhamVi | API | AUTHORIZATION | parking_manager | Từ chối lọc khách hàng bằng bãi ngoài phạm vi |
| TC_UC11_API_014_NguoiVanHanhKhongSuaHoSo | API | AUTHORIZATION | partner_admin | Partner không cập nhật hồ sơ do nền tảng quản lý |
| TC_UC11_API_015_KhongDuyetOnboarding | API | AUTHORIZATION | customer | Customer không được duyệt onboarding của người khác |
| TC_UC11_API_016_DuyetKhongTonTai | API | VALIDATION | system_admin | Admin duyệt yêu cầu không tồn tại |
| TC_UC11_API_017_PhamViDanhSach | API | STATE_TRANSITION | partner_admin | Đối chiếu khách hàng theo phạm vi các vai trò |
| TC_UC11_API_018_CapNhatVaKhoiPhucHoSo | API | STATE_TRANSITION | system_admin | Admin sửa, ngưng và kích hoạt đúng tài khoản customer kiểm thử rồi khôi phục |
| TC_UC11_UI_001_DanhSachKhachHang | UI | HAPPY_PATH | partner_admin | Mở quản lý khách hàng |
| TC_UC11_UI_002_TimKhachHangKhongCo | UI | HAPPY_PATH | parking_manager | Tìm khách hàng không tồn tại trên UI |
| TC_UC11_UI_003_ChanKhachHangVaoQuanTri | UI | AUTHORIZATION | customer | Customer bị chặn trang quản lý khách hàng |

## UC12 TimKiemVaXemThongTinBaiXe

Định nghĩa: `Include/data/UC12_TimKiemVaXemThongTinBaiXe.json`. Suite riêng: `Test Suites/UC11_UC20/UC12_TimKiemVaXemThongTinBaiXe/TS_UC12_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC12_API_001_DanhSachCongKhai | API | HAPPY_PATH | anonymous | Guest xem các bãi ACTIVE |
| TC_UC12_API_002_DanhBaCongKhai | API | HAPPY_PATH | anonymous | Guest xem danh bạ và tình trạng bãi xe |
| TC_UC12_API_003_TimGanDay | API | HAPPY_PATH | anonymous | Tìm bãi gần vị trí hợp lệ |
| TC_UC12_API_004_ViDoVuotMax | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: ViDoVuotMax |
| TC_UC12_API_005_ViDoDuoiMin | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: ViDoDuoiMin |
| TC_UC12_API_006_KinhDoVuotMax | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: KinhDoVuotMax |
| TC_UC12_API_007_KinhDoDuoiMin | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: KinhDoDuoiMin |
| TC_UC12_API_008_ThieuViDo | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: ThieuViDo |
| TC_UC12_API_009_BanKinhBang0 | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: BanKinhBang0 |
| TC_UC12_API_010_BanKinhQuaLon | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: BanKinhQuaLon |
| TC_UC12_API_011_BanKinhLe | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: BanKinhLe |
| TC_UC12_API_012_LimitBang0 | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: LimitBang0 |
| TC_UC12_API_013_LimitQuaLon | API | VALIDATION | anonymous | Từ chối tham số tìm kiếm: LimitQuaLon |
| TC_UC12_API_014_BienHopLe | API | BOUNDARY | anonymous | Chấp nhận biên latitude, longitude và radius |
| TC_UC12_API_015_GiaCongKhaiTheoBai | API | HAPPY_PATH | anonymous | Đọc mức giá công khai của bãi đã chọn |
| TC_UC12_API_016_LoaiXeCongKhai | API | HAPPY_PATH | anonymous | Xem loại xe được bãi công bố |
| TC_UC12_API_017_KiemTraDuLieuCongBo | API | STATE_TRANSITION | anonymous | Danh bạ có tọa độ, trạng thái và không lộ actor nội bộ |
| TC_UC12_UI_001_BanDoTimBai | UI | HAPPY_PATH | anonymous | Mở tìm bãi xe khi chưa đăng nhập |
| TC_UC12_UI_002_BanKinhKhongHopLe | UI | VALIDATION | anonymous | Bán kính sai được báo ngay trên UI |
| TC_UC12_UI_003_BangGiaTheoBai | UI | HAPPY_PATH | anonymous | Mở bảng giá bãi xe công khai |

## UC13 QuanLyPhuongTienKhachHang

Định nghĩa: `Include/data/UC13_QuanLyPhuongTienKhachHang.json`. Suite riêng: `Test Suites/UC11_UC20/UC13_QuanLyPhuongTienKhachHang/TS_UC13_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC13_API_001_XeCuaToi | API | HAPPY_PATH | customer | Khách hàng xem phương tiện của mình |
| TC_UC13_API_002_ChuaDangNhap | API | AUTHORIZATION | anonymous | Guest không đọc phương tiện cá nhân |
| TC_UC13_API_003_NhanVienKhongCoOwn | API | AUTHORIZATION | employee | Nhân viên không sử dụng endpoint xe của customer |
| TC_UC13_API_004_TimXeKhongCo | API | VALIDATION | customer | Tìm phương tiện không tồn tại |
| TC_UC13_API_005_LocXeActive | API | VALIDATION | customer | Bộ lọc xe ACTIVE không lẫn trạng thái |
| TC_UC13_API_006_TrangThaiSai | API | VALIDATION | customer | Từ chối enum trạng thái xe sai |
| TC_UC13_API_007_UUIDSai | API | VALIDATION | customer | Từ chối ID xe sai UUID |
| TC_UC13_API_008_XeKhongTonTai | API | VALIDATION | customer | Xe không tồn tại trả 404 |
| TC_UC13_API_009_KhongDocXeNguoiKhac | API | OWNERSHIP | customer | Customer không đọc được xe người khác |
| TC_UC13_API_010_ThieuLoaiXe | API | VALIDATION | customer | Bắt buộc có loại xe |
| TC_UC13_API_011_ThieuBienSo | API | VALIDATION | customer | Xe máy bắt buộc có biển số |
| TC_UC13_API_012_BienSoKyTuDieuKhien | API | VALIDATION | customer | Từ chối ký tự điều khiển trong biển số |
| TC_UC13_API_013_HangXeQuaDai | API | VALIDATION | customer | Giới hạn hãng xe 80 ký tự |
| TC_UC13_API_014_MauXeQuaDai | API | VALIDATION | customer | Giới hạn màu xe 50 ký tự |
| TC_UC13_API_015_LoaiXeKhongTonTai | API | VALIDATION | customer | Loại xe không tồn tại không tạo phương tiện |
| TC_UC13_API_016_VongDoiPhuongTien | API | STATE_TRANSITION | customer | Thêm, sửa, ngưng, kích hoạt, mặc định và xóa mềm xe QA |
| TC_UC13_API_017_TrungBienSo | API | STATE_TRANSITION | customer | Ngăn tạo hai xe cùng biển số |
| TC_UC13_API_018_MotXeMacDinh | API | STATE_TRANSITION | customer | Mỗi khách hàng chỉ có một xe mặc định |
| TC_UC13_UI_001_MoXeCuaToi | UI | HAPPY_PATH | customer | Mở danh sách và form xe cá nhân |
| TC_UC13_UI_002_TimXeKhongCo | UI | HAPPY_PATH | customer | Lọc xe không tồn tại bằng UI |
| TC_UC13_UI_003_FormBienSoBatBuoc | UI | VALIDATION | customer | Form thêm xe máy yêu cầu biển số |

## UC14 DangKyVeThangHoacVeDaiHan

Định nghĩa: `Include/data/UC14_DangKyVeThangHoacVeDaiHan.json`. Suite riêng: `Test Suites/UC11_UC20/UC14_DangKyVeThangHoacVeDaiHan/TS_UC14_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC14_API_001_VeCuaToi | API | HAPPY_PATH | customer | Khách hàng đọc vé của mình |
| TC_UC14_API_002_GuestKhongDangKy | API | AUTHORIZATION | anonymous | Guest không đăng ký vé |
| TC_UC14_API_003_NhanVienKhongDangKyOwn | API | AUTHORIZATION | employee | Nhân viên không tạo vé own |
| TC_UC14_API_004_ThieuDuLieu | API | VALIDATION | customer | Đăng ký vé thiếu trường bắt buộc |
| TC_UC14_API_005_XeKhongTonTai | API | VALIDATION | customer | Đăng ký với xe không tồn tại |
| TC_UC14_API_006_BaiKhongTonTai | API | VALIDATION | customer | Đăng ký bãi không tồn tại |
| TC_UC14_API_007_IDVechuaDangNhap | API | AUTHORIZATION | anonymous | Guest không xem chi tiết vé |
| TC_UC14_API_008_KhongDocVeNguoiKhac | API | OWNERSHIP | customer | Customer không đọc vé của chủ khác |
| TC_UC14_API_009_KhongLocKhachKhac | API | OWNERSHIP | customer | Customer không lấy danh sách vé theo customerId khác |
| TC_UC14_API_010_TrangThaiSai | API | VALIDATION | customer | Lọc vé bằng enum sai |
| TC_UC14_API_011_MaVeSai | API | VALIDATION | customer | Từ chối mã vé sai UUID |
| TC_UC14_API_012_VeKhongTonTai | API | VALIDATION | customer | Vé không tồn tại trả 404 |
| TC_UC14_API_013_DangKyTheoDoiVaHuy | API | STATE_TRANSITION | customer | Đăng ký vé chờ duyệt, đọc lại và hủy |
| TC_UC14_API_014_ChanVeTrungThoiGian | API | STATE_TRANSITION | customer | Từ chối vé trùng thời gian cùng phương tiện |
| TC_UC14_UI_001_MoVeThang | UI | HAPPY_PATH | customer | Mở vé tháng cá nhân và danh sách đăng ký |
| TC_UC14_UI_002_FormDangKyVe | UI | HAPPY_PATH | customer | Hiển thị control đăng ký vé theo bãi, xe và loại vé |
| TC_UC14_UI_003_TimVeKhongCo | UI | HAPPY_PATH | customer | Tìm vé không tồn tại trên UI |

## UC15 XetDuyetVeVaCapThe

Định nghĩa: `Include/data/UC15_XetDuyetVeVaCapThe.json`. Suite riêng: `Test Suites/UC11_UC20/UC15_XetDuyetVeVaCapThe/TS_UC15_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC15_API_001_DanhSachDuyet_partner_admin | API | AUTHORIZATION | partner_admin | partner_admin xem danh sách vé được cấp quyền |
| TC_UC15_API_002_DanhSachDuyet_parking_manager | API | AUTHORIZATION | parking_manager | parking_manager xem danh sách vé được cấp quyền |
| TC_UC15_API_003_DanhSachDuyet_employee | API | AUTHORIZATION | employee | employee xem danh sách vé được cấp quyền |
| TC_UC15_API_004_KhachKhongDuyet | API | AUTHORIZATION | customer | Customer không được duyệt vé |
| TC_UC15_API_005_KhachKhongTuChoi | API | AUTHORIZATION | customer | Customer không được từ chối vé quản trị |
| TC_UC15_API_006_GuestKhongDuyet | API | AUTHORIZATION | anonymous | Guest không được duyệt vé |
| TC_UC15_API_007_DuyetVeKhongCo | API | VALIDATION | partner_admin | Quản lý duyệt vé không tồn tại |
| TC_UC15_API_008_TuChoiVeKhongCo | API | VALIDATION | partner_admin | Quản lý từ chối vé không tồn tại |
| TC_UC15_API_009_GanTheVeKhongCo | API | VALIDATION | partner_admin | Gán thẻ cho vé không tồn tại |
| TC_UC15_API_010_LocChoDuyet | API | VALIDATION | partner_admin | Lọc danh sách PENDING |
| TC_UC15_API_011_DuyetChoThanhToan | API | STATE_TRANSITION | partner_admin | Duyệt vé không cấp thẻ hoặc QR khi chưa trả phí |
| TC_UC15_API_012_TuChoiCoLyDo | API | STATE_TRANSITION | partner_admin | Từ chối yêu cầu phải có lý do và bảo vệ trạng thái cuối |
| TC_UC15_API_013_KhongDuyetHaiLan | API | STATE_TRANSITION | partner_admin | Duyệt hai lần không tạo hóa đơn trùng |
| TC_UC15_UI_001_DanhSachDuyetVe | UI | HAPPY_PATH | partner_admin | Mở giao diện xét duyệt vé và gán thẻ |
| TC_UC15_UI_002_QuanLyMoDuyetVe | UI | HAPPY_PATH | parking_manager | Quản lý bãi xem giao diện xét duyệt |

## UC16 GiaHanVe

Định nghĩa: `Include/data/UC16_GiaHanVe.json`. Suite riêng: `Test Suites/UC11_UC20/UC16_GiaHanVe/TS_UC16_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC16_API_001_GuestKhongGiaHan | API | AUTHORIZATION | anonymous | Guest không gia hạn vé |
| TC_UC16_API_002_VeKhongTonTai | API | VALIDATION | customer | Gia hạn vé không tồn tại |
| TC_UC16_API_003_ThieuLoaiVe | API | VALIDATION | customer | Quote gia hạn thiếu ticketTypeId |
| TC_UC16_API_004_ThieuSoKy | API | VALIDATION | customer | Quote gia hạn thiếu số kỳ |
| TC_UC16_API_005_SoKyBang0 | API | VALIDATION | customer | Số kỳ gia hạn ngoài khoảng 1–12 |
| TC_UC16_API_006_SoKyAm | API | VALIDATION | customer | Số kỳ gia hạn ngoài khoảng 1–12 |
| TC_UC16_API_007_SoKyQua12 | API | VALIDATION | customer | Số kỳ gia hạn ngoài khoảng 1–12 |
| TC_UC16_API_008_VeNguoiKhac | API | OWNERSHIP | customer | Không quote gia hạn vé của người khác |
| TC_UC16_API_009_NhanVienKhongGiaHanOwn | API | AUTHORIZATION | employee | Nhân viên không gia hạn vé cá nhân của customer |
| TC_UC16_API_010_QuoteKhongThayDoiThoiHan | API | STATE_TRANSITION | customer | Quote gia hạn không thay đổi thời hạn vé |
| TC_UC16_API_011_ChiGiaHanSauThanhToan | API | STATE_TRANSITION | customer | Chặn gia hạn trùng và chỉ kéo dài khi đã thanh toán |
| TC_UC16_API_012_VePendingKhongGiaHan | API | STATE_TRANSITION | customer | Vé đang chờ duyệt không được gia hạn |
| TC_UC16_UI_001_ThongTinThoiHanVe | UI | HAPPY_PATH | customer | Trang vé hiển thị thông tin và lịch sử cho gia hạn |
| TC_UC16_UI_002_ControlGiaHanVe | UI | HAPPY_PATH | customer | Vé QA ACTIVE mở được form gia hạn |

## UC17 DatChoTruoc

Định nghĩa: `Include/data/UC17_DatChoTruoc.json`. Suite riêng: `Test Suites/UC11_UC20/UC17_DatChoTruoc/TS_UC17_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC17_API_001_LuaChonCongKhai | API | HAPPY_PATH | anonymous | Guest xem lựa chọn đặt chỗ phù hợp |
| TC_UC17_API_002_LuaChonKhachHang | API | HAPPY_PATH | customer | Customer xem lựa chọn đặt chỗ |
| TC_UC17_API_003_DatChoCuaToi | API | HAPPY_PATH | customer | Customer xem đặt chỗ của mình |
| TC_UC17_API_004_GuestKhongDocMine | API | AUTHORIZATION | anonymous | Guest không đọc đặt chỗ cá nhân |
| TC_UC17_API_005_NhanVienKhongDocMine | API | AUTHORIZATION | employee | Nhân viên không đọc endpoint đặt chỗ own |
| TC_UC17_API_006_ThieuLoaiXe | API | VALIDATION | anonymous | Options thiếu loại xe bị từ chối |
| TC_UC17_API_007_BaiKhongTonTai | API | VALIDATION | anonymous | Options bãi không tồn tại |
| TC_UC17_API_008_ChuaChapNhanChinhSach | API | VALIDATION | anonymous | Chưa chấp nhận chính sách không hoàn tiền |
| TC_UC17_API_009_DatChoThieuBai | API | VALIDATION | anonymous | Đặt chỗ thiếu bãi hoặc loại xe |
| TC_UC17_API_010_DatChoKhongTonTai | API | VALIDATION | customer | Đọc đặt chỗ không tồn tại |
| TC_UC17_API_011_TokenGuestBatBuoc | API | OWNERSHIP | anonymous | Guest không đọc chi tiết khi thiếu access token |
| TC_UC17_API_012_TraCuuThieuBienSo | API | VALIDATION | anonymous | Tra cứu guest bắt buộc biển số |
| TC_UC17_API_013_DatChoKhachHangThanhToanVaHuy | API | STATE_TRANSITION | customer | Đặt chỗ customer, trả phí local và hủy chỗ chưa dùng |
| TC_UC17_API_014_DatChoGuestBaoVeToken | API | STATE_TRANSITION | anonymous | Guest đặt chỗ, bảo vệ token truy cập và hủy |
| TC_UC17_API_015_KhongDatTrungBienSo | API | STATE_TRANSITION | customer | Không tạo hai đặt chỗ cho cùng biển số và khu vực |
| TC_UC17_UI_001_MoDatChoCuaToi | UI | HAPPY_PATH | customer | Mở giao diện đặt chỗ cá nhân |
| TC_UC17_UI_002_FormDatChoGuest | UI | HAPPY_PATH | anonymous | Guest mở form đặt chỗ theo bãi |
| TC_UC17_UI_003_DatChoDaLuu | UI | HAPPY_PATH | anonymous | Guest mở mục đặt chỗ đã lưu |

## UC18 GhiNhanXeVao

Định nghĩa: `Include/data/UC18_GhiNhanXeVao.json`. Suite riêng: `Test Suites/UC11_UC20/UC18_GhiNhanXeVao/TS_UC18_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC18_API_001_GuestKhongPreview | API | AUTHORIZATION | anonymous | Guest không preview xe vào |
| TC_UC18_API_002_CustomerKhongXeVao | API | AUTHORIZATION | customer | Customer không ghi nhận xe vào |
| TC_UC18_API_003_PreviewThieuLan | API | VALIDATION | employee | Preview thiếu làn xe vào |
| TC_UC18_API_004_PreviewLanKhongCo | API | VALIDATION | employee | Preview dùng làn không tồn tại |
| TC_UC18_API_005_PreviewSaiChieuLan | API | VALIDATION | employee | Không dùng làn OUT để ghi nhận xe vào |
| TC_UC18_API_006_HaiLoaiQR | API | VALIDATION | employee | Không gửi cả QR vé và QR đặt chỗ |
| TC_UC18_API_007_TheVaQR | API | VALIDATION | employee | Không kết hợp thẻ và QR trong một check-in |
| TC_UC18_API_008_HoldThieuThongTin | API | VALIDATION | employee | Hold xe vào thiếu thông tin bắt buộc |
| TC_UC18_API_009_HuyHoldKhongCo | API | VALIDATION | employee | Hủy hold không tồn tại |
| TC_UC18_API_010_ThieuTatCaAnh | API | VALIDATION | employee | Check-in thiếu các ảnh bằng chứng |
| TC_UC18_API_011_ThieuRequest | API | VALIDATION | employee | Check-in thiếu request JSON |
| TC_UC18_API_012_RequestJSONHong | API | VALIDATION | employee | Check-in request không phải JSON |
| TC_UC18_API_013_AnhRong | API | VALIDATION | employee | Check-in không chấp nhận ảnh rỗng |
| TC_UC18_API_014_PreviewVeQaHopLe | API | STATE_TRANSITION | parking_manager | Preview QR vé QA hợp lệ trước xe vào |
| TC_UC18_API_015_GhiNhanVaChanXeVaoTrung | API | STATE_TRANSITION | parking_manager | Ghi nhận xe vào QA và chặn phiên đang mở trùng |
| TC_UC18_API_016_GiuChoVaoVaHuy | API | STATE_TRANSITION | parking_manager | Tạo hold trước xe vào và hủy hold |
| TC_UC18_UI_001_MoManHinhXeVao | UI | HAPPY_PATH | employee | Nhân viên mở màn hình xe vào |
| TC_UC18_UI_002_ChuyenCheDoXeVao | UI | HAPPY_PATH | employee | Alias xe vào chuyển đúng màn hình vận hành |
| TC_UC18_UI_003_ChanCustomerVanHanh | UI | AUTHORIZATION | customer | Customer không mở giao diện xe vào |

## UC19 GhiNhanXeRa

Định nghĩa: `Include/data/UC19_GhiNhanXeRa.json`. Suite riêng: `Test Suites/UC11_UC20/UC19_GhiNhanXeRa/TS_UC19_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC19_API_001_GuestKhongTraCuuRa | API | AUTHORIZATION | anonymous | Guest không tra cứu xe ra |
| TC_UC19_API_002_CustomerKhongXeRa | API | AUTHORIZATION | customer | Customer không vận hành xe ra |
| TC_UC19_API_003_ThieuMaThe | API | VALIDATION | employee | Tra cứu xe ra bắt buộc mã thẻ |
| TC_UC19_API_004_TheKhongCo | API | VALIDATION | employee | Không tìm thấy thẻ hoặc phiên xe ra |
| TC_UC19_API_005_QRThieuBai | API | VALIDATION | employee | Tra cứu xe ra bằng QR thiếu bãi |
| TC_UC19_API_006_QRKhongHopLe | API | VALIDATION | parking_manager | Tra cứu xe ra bằng QR giả không mở phiên |
| TC_UC19_API_007_HoaDonKhongTonTai | API | VALIDATION | employee | Tra cứu checkout theo hóa đơn không tồn tại |
| TC_UC19_API_008_ThieuAnh | API | VALIDATION | employee | Check-out thiếu bằng chứng ảnh |
| TC_UC19_API_009_JSONHong | API | VALIDATION | employee | Check-out request JSON bị hỏng |
| TC_UC19_API_010_AnhRong | API | VALIDATION | employee | Check-out không nhận ảnh rỗng |
| TC_UC19_API_011_ThieuRequest | API | VALIDATION | employee | Check-out thiếu request JSON |
| TC_UC19_API_012_DongPhienGuiXe | API | STATE_TRANSITION | parking_manager | Tra cứu và hoàn tất phiên QA bằng QR vé đã trả |
| TC_UC19_API_013_BienSoRaKhongKhop | API | STATE_TRANSITION | parking_manager | Không hoàn tất xe ra khi biển số không khớp |
| TC_UC19_UI_001_MoManHinhXeRa | UI | HAPPY_PATH | employee | Nhân viên mở màn hình xe ra |
| TC_UC19_UI_002_ChuyenCheDoXeRa | UI | HAPPY_PATH | employee | Alias xe ra chuyển đúng màn hình vận hành |
| TC_UC19_UI_003_ChanCustomerXeRa | UI | AUTHORIZATION | customer | Customer không mở giao diện xe ra |

## UC20 TraCuuPhienVaLichSuGuiXe

Định nghĩa: `Include/data/UC20_TraCuuPhienVaLichSuGuiXe.json`. Suite riêng: `Test Suites/UC11_UC20/UC20_TraCuuPhienVaLichSuGuiXe/TS_UC20_All`.

| TC | Kênh | Nhóm | Vai trò | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC20_API_001_LichSuCuaToi | API | HAPPY_PATH | customer | Customer đọc lịch sử của mình |
| TC_UC20_API_002_PhienTrongPhamVi_employee | API | AUTHORIZATION | employee | employee xem phiên được phân quyền |
| TC_UC20_API_003_PhienTrongPhamVi_parking_manager | API | AUTHORIZATION | parking_manager | parking_manager xem phiên được phân quyền |
| TC_UC20_API_004_PhienTrongPhamVi_partner_admin | API | AUTHORIZATION | partner_admin | partner_admin xem phiên được phân quyền |
| TC_UC20_API_005_GuestKhongDocLichSu | API | AUTHORIZATION | anonymous | Guest không xem lịch sử cá nhân |
| TC_UC20_API_006_CustomerKhongDocQuanTri | API | AUTHORIZATION | customer | Customer không đọc danh sách phiên quản trị |
| TC_UC20_API_007_NhanVienKhongDungHistoryOwn | API | AUTHORIZATION | employee | Nhân viên không đọc lịch sử own customer |
| TC_UC20_API_008_TimLichSuKhongCo | API | VALIDATION | customer | Lọc lịch sử theo biển số không tồn tại |
| TC_UC20_API_009_LocPhienOpen | API | VALIDATION | employee | Lọc phiên OPEN đúng trạng thái |
| TC_UC20_API_010_LocPhienClosed | API | VALIDATION | customer | Lọc phiên CLOSED đúng trạng thái |
| TC_UC20_API_011_TrangThaiSai | API | VALIDATION | employee | Không nhận trạng thái phiên không hợp lệ |
| TC_UC20_API_012_NgaySaiDinhDang | API | VALIDATION | customer | Không nhận ngày tra cứu sai định dạng |
| TC_UC20_API_013_KhoangNgayNguoc | API | VALIDATION | customer | Không nhận khoảng ngày bắt đầu sau ngày kết thúc |
| TC_UC20_API_014_GioiHanBang0 | API | BOUNDARY | customer | Limit 0 được chuẩn hóa thành 1 theo hợp đồng query |
| TC_UC20_API_015_BaiNgoaiPhamVi | API | AUTHORIZATION | parking_manager | Không tra cứu phiên thuộc bãi ngoài phân công |
| TC_UC20_API_016_LichSuOpenSangClosed | API | STATE_TRANSITION | customer | Lịch sử cá nhân phản ánh xe đang gửi và đã ra |
| TC_UC20_API_017_LocTheoBaiVaVaiTro | API | STATE_TRANSITION | employee | Bộ lọc phiên theo bãi không lẫn dữ liệu bãi khác |
| TC_UC20_UI_001_LichSuKhachHang | UI | HAPPY_PATH | customer | Mở lịch sử cá nhân và bộ lọc |
| TC_UC20_UI_002_TimLichSuKhongCo | UI | HAPPY_PATH | customer | Tìm lịch sử không tồn tại trên giao diện |
| TC_UC20_UI_003_PhienGuiXeNhanVien | UI | HAPPY_PATH | employee | Nhân viên mở danh sách phiên gửi xe |
| TC_UC20_UI_004_PhienGuiXeQuanLy | UI | HAPPY_PATH | parking_manager | Quản lý mở danh sách phiên gửi xe |
