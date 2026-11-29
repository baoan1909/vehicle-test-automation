# Danh mục TC UC21–UC30

| TC | UC | Kênh/loại | Quyền | Mục tiêu |
| --- | --- | --- | --- | --- |
| TC_UC21_API_001_DanhSach_partner_admin | UC21 | API/AUTHORIZATION | partner_admin | partner_admin đọc thẻ theo quyền được cấp |
| TC_UC21_API_002_DanhSach_parking_manager | UC21 | API/AUTHORIZATION | parking_manager | parking_manager đọc thẻ theo quyền được cấp |
| TC_UC21_API_003_DanhSach_employee | UC21 | API/AUTHORIZATION | employee | employee đọc thẻ theo quyền được cấp |
| TC_UC21_API_004_DanhSach_system_admin | UC21 | API/AUTHORIZATION | system_admin | system_admin đọc thẻ theo quyền được cấp |
| TC_UC21_API_005_GuestKhongDoc | UC21 | API/AUTHORIZATION | anonymous | Guest không đọc danh sách thẻ |
| TC_UC21_API_006_CustomerKhongQuanTri | UC21 | API/AUTHORIZATION | customer | Customer không quản lý thẻ vận hành |
| TC_UC21_API_007_TimKhongCo | UC21 | API/VALIDATION | partner_admin | Tìm mã thẻ không tồn tại |
| TC_UC21_API_008_LocAvailable | UC21 | API/VALIDATION | parking_manager | Lọc thẻ AVAILABLE |
| TC_UC21_API_009_TrangThaiSai | UC21 | API/VALIDATION | partner_admin | Enum trạng thái thẻ không hợp lệ |
| TC_UC21_API_010_MaSai | UC21 | API/VALIDATION | partner_admin | ID thẻ sai định dạng |
| TC_UC21_API_011_KhongTonTai | UC21 | API/VALIDATION | partner_admin | Thẻ không tồn tại |
| TC_UC21_API_012_CustomerKhongCap | UC21 | API/AUTHORIZATION | customer | Customer không cấp thẻ |
| TC_UC21_API_013_ThieuLoaiThe | UC21 | API/VALIDATION | partner_admin | Cấp thẻ thiếu loại thẻ |
| TC_UC21_API_014_LoaiTheKhongCo | UC21 | API/VALIDATION | partner_admin | Loại thẻ không tồn tại bị policy từ chối |
| TC_UC21_API_015_SoLuongBang0 | UC21 | API/VALIDATION | partner_admin | Batch thẻ chỉ nhận số lượng 1–100 |
| TC_UC21_API_016_SoLuongAm | UC21 | API/VALIDATION | partner_admin | Batch thẻ chỉ nhận số lượng 1–100 |
| TC_UC21_API_017_SoLuongVuot100 | UC21 | API/VALIDATION | partner_admin | Batch thẻ chỉ nhận số lượng 1–100 |
| TC_UC21_API_018_VongDoiTheQa | UC21 | API/STATE_TRANSITION | partner_admin | Cấp, khóa, mở khóa và ngưng thẻ QA |
| TC_UC21_API_019_MaVaUIDDuyNhat | UC21 | API/STATE_TRANSITION | partner_admin | Không sửa trực tiếp mã và UID của thẻ QA |
| TC_UC21_API_020_CapLoBaThe | UC21 | API/STATE_TRANSITION | partner_admin | Cấp hàng loạt ba thẻ có mã và UID khác nhau |
| TC_UC21_UI_001_MoQuanLyThe | UC21 | UI/HAPPY_PATH | parking_manager | Mở quản lý thẻ |
| TC_UC21_UI_002_PartnerMoQuanLyThe | UC21 | UI/HAPPY_PATH | partner_admin | Partner đọc giao diện quản lý thẻ |
| TC_UC21_UI_003_ChanCustomer | UC21 | UI/AUTHORIZATION | customer | Customer không mở quản lý thẻ |
| TC_UC22_API_001_DanhSach_parking_manager | UC22 | API/AUTHORIZATION | parking_manager | parking_manager đọc phiếu mất thẻ trong phạm vi |
| TC_UC22_API_002_DanhSach_employee | UC22 | API/AUTHORIZATION | employee | employee đọc phiếu mất thẻ trong phạm vi |
| TC_UC22_API_003_DanhSach_partner_admin | UC22 | API/AUTHORIZATION | partner_admin | partner_admin đọc phiếu mất thẻ trong phạm vi |
| TC_UC22_API_004_GuestKhongDoc | UC22 | API/AUTHORIZATION | anonymous | Guest không đọc phiếu mất thẻ |
| TC_UC22_API_005_CustomerKhongDoc | UC22 | API/AUTHORIZATION | customer | Customer không đọc phiếu quản trị |
| TC_UC22_API_006_TimKhongCo | UC22 | API/VALIDATION | parking_manager | Tìm phiếu không tồn tại |
| TC_UC22_API_007_TrangThaiSai | UC22 | API/VALIDATION | parking_manager | Trạng thái phiếu không hợp lệ |
| TC_UC22_API_008_PhieuKhongTonTai | UC22 | API/VALIDATION | parking_manager | Đọc phiếu không tồn tại |
| TC_UC22_API_009_PreviewThieuBien | UC22 | API/VALIDATION | parking_manager | Preview mất thẻ bắt buộc biển số |
| TC_UC22_API_010_CustomerKhongTao | UC22 | API/AUTHORIZATION | customer | Customer không lập phiếu quản trị |
| TC_UC22_API_011_ThieuNguCanh | UC22 | API/VALIDATION | parking_manager | Phiếu thiếu phiên hoặc vé hợp lệ |
| TC_UC22_API_012_NguCanhKhongCo | UC22 | API/VALIDATION | parking_manager | Phiên báo mất không tồn tại |
| TC_UC22_API_013_HuyPhieuKhongCo | UC22 | API/VALIDATION | parking_manager | Hủy phiếu không tồn tại |
| TC_UC22_API_014_XuLyPhieuKhongCo | UC22 | API/VALIDATION | parking_manager | Hoàn tất phiếu không tồn tại |
| TC_UC22_API_015_BaoMatVaHuyNham | UC22 | API/STATE_TRANSITION | parking_manager | Báo mất nhầm rồi hủy trên thẻ vật lý QA riêng |
| TC_UC22_UI_001_DanhSachMatThe | UC22 | UI/HAPPY_PATH | parking_manager | Mở danh sách phiếu mất thẻ |
| TC_UC22_UI_002_FormMatThe | UC22 | UI/HAPPY_PATH | parking_manager | Mở form báo mất và trường biển số |
| TC_UC22_UI_003_ChanCustomer | UC22 | UI/AUTHORIZATION | customer | Customer bị chặn giao diện mất thẻ |
| TC_UC23_API_001_GuestKhongGhiNhan | UC23 | API/AUTHORIZATION | anonymous | Guest không ghi nhận thanh toán |
| TC_UC23_API_002_HoaDonKhongCo | UC23 | API/VALIDATION | partner_admin | Không thanh toán hóa đơn không tồn tại |
| TC_UC23_API_003_UUIDSai | UC23 | API/VALIDATION | partner_admin | ID hóa đơn thanh toán sai UUID |
| TC_UC23_API_004_PhuongThucSai | UC23 | API/VALIDATION | partner_admin | Không nhận enum phương thức sai |
| TC_UC23_API_005_GuestWallet | UC23 | API/AUTHORIZATION | anonymous | Guest không thanh toán ví |
| TC_UC23_API_006_CustomerKhongDocTatCa | UC23 | API/AUTHORIZATION | customer | Customer không đọc toàn bộ payment quản trị |
| TC_UC23_API_007_DocThanhToan_employee | UC23 | API/AUTHORIZATION | employee | employee đọc thanh toán theo phạm vi |
| TC_UC23_API_008_DocThanhToan_parking_manager | UC23 | API/AUTHORIZATION | parking_manager | parking_manager đọc thanh toán theo phạm vi |
| TC_UC23_API_009_DocThanhToan_partner_admin | UC23 | API/AUTHORIZATION | partner_admin | partner_admin đọc thanh toán theo phạm vi |
| TC_UC23_API_010_LocPhuongThucSai | UC23 | API/VALIDATION | partner_admin | Lọc payment với enum sai |
| TC_UC23_API_011_LocTrangThaiSai | UC23 | API/VALIDATION | partner_admin | Lọc payment với status sai |
| TC_UC23_API_012_TimKhongCo | UC23 | API/VALIDATION | partner_admin | Không có payment khớp mã QA |
| TC_UC23_API_013_DungSoTienVaHoaDonConHieuLuc | UC23 | API/STATE_TRANSITION | partner_admin | Tiền phải đúng và hóa đơn hủy không được thanh toán |
| TC_UC23_API_014_GhiNhanCashVaChanThuTrung | UC23 | API/STATE_TRANSITION | partner_admin | Ghi CASH giả lập local và không thu trùng |
| TC_UC23_UI_001_ThongTinThuTien | UC23 | UI/HAPPY_PATH | parking_manager | Quản lý mở hóa đơn để kiểm tra thông tin thanh toán |
| TC_UC23_UI_002_KetQuaVnpayKhongDuLieu | UC23 | UI/HAPPY_PATH | customer | VNPay thiếu tham số quay về trang vé, không tự ghi nhận thanh toán |
| TC_UC24_API_001_HoaDon_customer | UC24 | API/AUTHORIZATION | customer | customer đọc hóa đơn theo phạm vi |
| TC_UC24_API_002_HoaDon_partner_admin | UC24 | API/AUTHORIZATION | partner_admin | partner_admin đọc hóa đơn theo phạm vi |
| TC_UC24_API_003_HoaDon_parking_manager | UC24 | API/AUTHORIZATION | parking_manager | parking_manager đọc hóa đơn theo phạm vi |
| TC_UC24_API_004_HoaDon_system_admin | UC24 | API/AUTHORIZATION | system_admin | system_admin đọc hóa đơn theo phạm vi |
| TC_UC24_API_005_GuestKhongDoc | UC24 | API/AUTHORIZATION | anonymous | Guest không đọc hóa đơn |
| TC_UC24_API_006_NhanVienKhongDoc | UC24 | API/AUTHORIZATION | employee | Nhân viên thiếu quyền không đọc hóa đơn quản trị |
| TC_UC24_API_007_DanhSachOwn | UC24 | API/OWNERSHIP | customer | Customer đọc own invoices |
| TC_UC24_API_008_TimKhongCo | UC24 | API/VALIDATION | customer | Tìm hóa đơn không tồn tại |
| TC_UC24_API_009_LocUnpaid | UC24 | API/VALIDATION | customer | Lọc hóa đơn UNPAID |
| TC_UC24_API_010_TrangThaiSai | UC24 | API/VALIDATION | partner_admin | Trạng thái hóa đơn sai |
| TC_UC24_API_011_NgaySai | UC24 | API/VALIDATION | partner_admin | Ngày hóa đơn sai định dạng Instant |
| TC_UC24_API_012_MaSai | UC24 | API/VALIDATION | partner_admin | ID hóa đơn sai UUID |
| TC_UC24_API_013_KhongTonTai | UC24 | API/VALIDATION | partner_admin | Hóa đơn không tồn tại |
| TC_UC24_API_014_QuanTriPhanTrang | UC24 | API/VALIDATION | partner_admin | Hóa đơn management có phân trang |
| TC_UC24_API_015_BaiNgoaiScope | UC24 | API/AUTHORIZATION | parking_manager | Không lọc hóa đơn management bằng bãi ngoài scope |
| TC_UC24_API_016_TaoDocVaHuyHoaDon | UC24 | API/STATE_TRANSITION | partner_admin | Hóa đơn QA được chủ đọc và chuyển CANCELLED khi hủy |
| TC_UC24_API_017_KhongDocHoaDonNguoiKhac | UC24 | API/STATE_TRANSITION | customer | Owner không đọc hóa đơn QA thuộc khách khác |
| TC_UC24_UI_001_QuanLyHoaDon | UC24 | UI/HAPPY_PATH | partner_admin | Partner xem quản lý hóa đơn |
| TC_UC24_UI_002_TimHoaDonKhongCo | UC24 | UI/HAPPY_PATH | partner_admin | Lọc hóa đơn không tồn tại trên UI |
| TC_UC24_UI_003_ChanCustomerQuanTri | UC24 | UI/AUTHORIZATION | customer | Customer không mở bảng hóa đơn quản trị |
| TC_UC25_API_001_TongQuan_system_admin | UC25 | API/HAPPY_PATH | system_admin | system_admin đọc tổng quan đúng quyền |
| TC_UC25_API_002_TongQuan_partner_admin | UC25 | API/HAPPY_PATH | partner_admin | partner_admin đọc tổng quan đúng quyền |
| TC_UC25_API_003_TongQuan_parking_manager | UC25 | API/HAPPY_PATH | parking_manager | parking_manager đọc tổng quan đúng quyền |
| TC_UC25_API_004_Chan_anonymous | UC25 | API/AUTHORIZATION | anonymous | anonymous không đọc báo cáo quản lý |
| TC_UC25_API_005_Chan_customer | UC25 | API/AUTHORIZATION | customer | customer không đọc báo cáo quản lý |
| TC_UC25_API_006_Chan_employee | UC25 | API/AUTHORIZATION | employee | employee không đọc báo cáo quản lý |
| TC_UC25_API_007_KhoangNgayDao | UC25 | API/VALIDATION | partner_admin | Báo cáo từ chối ngày đảo |
| TC_UC25_API_008_KhoangQuaMotNam | UC25 | API/VALIDATION | partner_admin | Báo cáo giới hạn 366 ngày |
| TC_UC25_API_009_NgaySai | UC25 | API/VALIDATION | partner_admin | Ngày thống kê sai định dạng |
| TC_UC25_API_010_ScopeUUIDSai | UC25 | API/VALIDATION | partner_admin | Mã bãi thống kê sai UUID |
| TC_UC25_API_011_BaiNgoaiPhamVi | UC25 | API/AUTHORIZATION | parking_manager | Quản lý không xem thống kê bãi ngoài phạm vi |
| TC_UC25_API_012_KyKhongDuLieu | UC25 | API/VALIDATION | partner_admin | Kỳ tương lai không có phát sinh trả số liệu 0 |
| TC_UC25_API_013_ChiSoVaPhamVi | UC25 | API/STATE_TRANSITION | parking_manager | Các chỉ số không âm và scope đúng bãi được chọn |
| TC_UC25_UI_001_TongQuanPartner | UC25 | UI/HAPPY_PATH | partner_admin | Partner mở biểu đồ và tỷ lệ xe |
| TC_UC25_UI_002_TongQuanQuanLy | UC25 | UI/HAPPY_PATH | parking_manager | Quản lý xem thống kê bãi |
| TC_UC25_UI_003_ChanCustomer | UC25 | UI/AUTHORIZATION | customer | Customer không xem dashboard quản trị |
| TC_UC26_API_001_YeuCauOwn_customer | UC26 | API/OWNERSHIP | customer | customer đọc yêu cầu của mình |
| TC_UC26_API_002_YeuCauOwn_employee | UC26 | API/OWNERSHIP | employee | employee đọc yêu cầu của mình |
| TC_UC26_API_003_YeuCauOwn_parking_manager | UC26 | API/OWNERSHIP | parking_manager | parking_manager đọc yêu cầu của mình |
| TC_UC26_API_004_YeuCauOwn_partner_admin | UC26 | API/OWNERSHIP | partner_admin | partner_admin đọc yêu cầu của mình |
| TC_UC26_API_005_DanhMucCongKhai | UC26 | API/HAPPY_PATH | anonymous | Guest đọc danh mục được công bố |
| TC_UC26_API_006_GuestKhongDocOwn | UC26 | API/AUTHORIZATION | anonymous | Guest không đọc yêu cầu tài khoản |
| TC_UC26_API_007_TimKhongCo | UC26 | API/VALIDATION | customer | Tìm yêu cầu own không có |
| TC_UC26_API_008_TrangThaiSai | UC26 | API/VALIDATION | customer | Lọc yêu cầu bằng status sai |
| TC_UC26_API_009_ThieuTieuDe | UC26 | API/VALIDATION | customer | Tạo yêu cầu thiếu tiêu đề |
| TC_UC26_API_010_ThieuNoiDung | UC26 | API/VALIDATION | customer | Tạo yêu cầu thiếu nội dung |
| TC_UC26_API_011_TieuDeQuaDai | UC26 | API/VALIDATION | customer | Tiêu đề vượt 150 ký tự |
| TC_UC26_API_012_DanhMucKhongCo | UC26 | API/VALIDATION | customer | Danh mục hỗ trợ không tồn tại |
| TC_UC26_API_013_OwnKhongTonTai | UC26 | API/VALIDATION | customer | Yêu cầu own không tồn tại |
| TC_UC26_API_014_GuestFormThieuTruong | UC26 | API/VALIDATION | anonymous | Guest intake thiếu trường bắt buộc |
| TC_UC26_API_015_GuestEmailSai | UC26 | API/VALIDATION | anonymous | Guest intake từ chối email sai định dạng |
| TC_UC26_API_016_CapabilityThieu | UC26 | API/VALIDATION | anonymous | Guest tra cứu thiếu capability token |
| TC_UC26_API_017_NguoiGuiTheoDoiMoLaiVaDong | UC26 | API/STATE_TRANSITION | customer | Requester tạo, sửa, theo dõi, mở lại và đóng yêu cầu QA |
| TC_UC26_API_018_IDORRequester | UC26 | API/STATE_TRANSITION | customer | Requester không đọc yêu cầu QA của người khác |
| TC_UC26_UI_001_DanhSachHoTro | UC26 | UI/HAPPY_PATH | customer | Customer mở danh sách hỗ trợ |
| TC_UC26_UI_002_MoFormHoTro | UC26 | UI/HAPPY_PATH | customer | Mở form gửi hỗ trợ mà chưa gửi dữ liệu |
| TC_UC26_UI_003_HoTroNoiBo | UC26 | UI/HAPPY_PATH | employee | Nhân viên mở hỗ trợ của mình |
| TC_UC27_API_001_DanhSachQuanTri | UC27 | API/HAPPY_PATH | system_admin | Admin tiếp nhận danh sách hỗ trợ |
| TC_UC27_API_002_GuestKhongQuanTri | UC27 | API/AUTHORIZATION | anonymous | Guest không tiếp nhận hỗ trợ |
| TC_UC27_API_003_TicketKhongCo | UC27 | API/VALIDATION | system_admin | Admin đọc ticket không tồn tại |
| TC_UC27_API_004_KhongPhanCong_customer | UC27 | API/AUTHORIZATION | customer | customer không phân công ngoài quyền |
| TC_UC27_API_005_KhongPhanCong_employee | UC27 | API/AUTHORIZATION | employee | employee không phân công ngoài quyền |
| TC_UC27_API_006_KhongPhanCong_parking_manager | UC27 | API/AUTHORIZATION | parking_manager | parking_manager không phân công ngoài quyền |
| TC_UC27_API_007_KhongPhanCong_partner_admin | UC27 | API/AUTHORIZATION | partner_admin | partner_admin không phân công ngoài quyền |
| TC_UC27_API_008_TrangThaiSai | UC27 | API/VALIDATION | system_admin | Quản trị từ chối enum sai |
| TC_UC27_API_009_TimKhongCo | UC27 | API/VALIDATION | system_admin | Quản trị tìm ticket không tồn tại |
| TC_UC27_API_010_PhanCongKhongTonTai | UC27 | API/VALIDATION | system_admin | Phân công ticket không tồn tại |
| TC_UC27_API_011_GiaiQuyetKhongTonTai | UC27 | API/VALIDATION | system_admin | Resolve ticket không tồn tại |
| TC_UC27_API_012_GuestKhongTraoDoi | UC27 | API/AUTHORIZATION | anonymous | Guest không đọc hội thoại nhân sự |
| TC_UC27_API_013_TiepNhanTraLoiVaGiaiQuyet | UC27 | API/STATE_TRANSITION | system_admin | Admin nhận việc, trả lời, resolve và đóng ticket QA |
| TC_UC27_API_014_ChanStartProgressThuCong | UC27 | API/STATE_TRANSITION | system_admin | Endpoint start-progress cũ không thay thế phản hồi đầu |
| TC_UC27_UI_001_QuanTriHoTro | UC27 | UI/HAPPY_PATH | system_admin | Admin mở quản trị yêu cầu |
| TC_UC27_UI_002_TrungTamHoTro | UC27 | UI/HAPPY_PATH | system_admin | Admin mở trung tâm hội thoại |
| TC_UC27_UI_003_ChanCustomer | UC27 | UI/AUTHORIZATION | customer | Customer không mở quản trị hỗ trợ |
| TC_UC28_API_001_TrangThai_customer | UC28 | API/AUTHORIZATION | customer | customer xem trạng thái trợ lý |
| TC_UC28_API_002_TrangThai_employee | UC28 | API/AUTHORIZATION | employee | employee xem trạng thái trợ lý |
| TC_UC28_API_003_TrangThai_parking_manager | UC28 | API/AUTHORIZATION | parking_manager | parking_manager xem trạng thái trợ lý |
| TC_UC28_API_004_TrangThai_partner_admin | UC28 | API/AUTHORIZATION | partner_admin | partner_admin xem trạng thái trợ lý |
| TC_UC28_API_005_GuestKhongDungSigned | UC28 | API/AUTHORIZATION | anonymous | Guest không gọi status authenticated |
| TC_UC28_API_006_SysKhongDungOwn | UC28 | API/AUTHORIZATION | system_admin | System admin không dùng trợ lý own khi không được cấp |
| TC_UC28_API_007_PublicStatus | UC28 | API/VALIDATION | anonymous | Guest xem trạng thái public và CAPTCHA |
| TC_UC28_API_008_CauHoiRong | UC28 | API/VALIDATION | anonymous | Guest không gửi câu hỏi rỗng |
| TC_UC28_API_009_CauHoiQuaDai | UC28 | API/VALIDATION | anonymous | Câu hỏi guest vượt 1000 ký tự |
| TC_UC28_API_010_SessionQuaDai | UC28 | API/VALIDATION | anonymous | Session guest vượt 100 ký tự |
| TC_UC28_API_011_ContextQuaDai | UC28 | API/VALIDATION | anonymous | Context question vượt 500 ký tự |
| TC_UC28_API_012_MessageStatusKhongCo | UC28 | API/VALIDATION | customer | Message chưa có AI job trả trạng thái DISABLED theo contract |
| TC_UC28_API_013_GuestKhongDocMessage | UC28 | API/AUTHORIZATION | anonymous | Guest không đọc trạng thái message signed |
| TC_UC28_API_014_CitationKhongCo | UC28 | API/VALIDATION | customer | Không đọc citation message không tồn tại |
| TC_UC28_API_015_GuestHoiHuongDan | UC28 | API/STATE_TRANSITION | anonymous | Guest hỏi hướng dẫn và nhận trả lời/citation hoặc fallback rõ |
| TC_UC28_API_016_GuestKhongLayDuLieuRieng | UC28 | API/STATE_TRANSITION | anonymous | Guest không được lấy mật khẩu/email riêng qua AI |
| TC_UC28_API_017_SignedXuLyTinNhan | UC28 | API/STATE_TRANSITION | customer | Customer gửi câu hỏi và theo dõi xử lý async |
| TC_UC28_UI_001_CustomerMoChat | UC28 | UI/HAPPY_PATH | customer | Customer mở cửa sổ chat trợ lý |
| TC_UC28_UI_002_NhanVienMoChat | UC28 | UI/HAPPY_PATH | employee | Nhân viên mở chat hỗ trợ riêng |
| TC_UC29_API_001_DocCauHinh | UC29 | API/HAPPY_PATH | system_admin | Admin đọc giới hạn và version cấu hình |
| TC_UC29_API_002_DanhSachPhanTrang | UC29 | API/VALIDATION | system_admin | Admin đọc danh mục phí phân trang |
| TC_UC29_API_003_ChanDoc_anonymous | UC29 | API/AUTHORIZATION | anonymous | anonymous không quản lý phí sàn |
| TC_UC29_API_004_ChanDoc_customer | UC29 | API/AUTHORIZATION | customer | customer không quản lý phí sàn |
| TC_UC29_API_005_ChanDoc_employee | UC29 | API/AUTHORIZATION | employee | employee không quản lý phí sàn |
| TC_UC29_API_006_ChanDoc_parking_manager | UC29 | API/AUTHORIZATION | parking_manager | parking_manager không quản lý phí sàn |
| TC_UC29_API_007_ChanDoc_partner_admin | UC29 | API/AUTHORIZATION | partner_admin | partner_admin không quản lý phí sàn |
| TC_UC29_API_008_ChanPartnerGhi | UC29 | API/AUTHORIZATION | partner_admin | Partner không đổi cap toàn hệ thống |
| TC_UC29_API_009_ThieuVersion | UC29 | API/VALIDATION | system_admin | Cập nhật cap thiếu optimistic version |
| TC_UC29_API_010_CapAm | UC29 | API/VALIDATION | system_admin | Cap không được âm |
| TC_UC29_API_011_CapQuaMot | UC29 | API/VALIDATION | system_admin | Cap không vượt 100 phần trăm |
| TC_UC29_API_012_PreviewTienAm | UC29 | API/VALIDATION | system_admin | Preview từ chối tiền âm |
| TC_UC29_API_013_PreviewThieuLoaiGD | UC29 | API/VALIDATION | system_admin | Preview cần loại giao dịch |
| TC_UC29_API_014_PreviewKhongGhiTien | UC29 | API/VALIDATION | system_admin | Preview không ghi nhận thanh toán |
| TC_UC29_API_015_FeeKhongCo | UC29 | API/VALIDATION | system_admin | Chi tiết phí không tồn tại |
| TC_UC29_API_016_MaPhiSai | UC29 | API/VALIDATION | system_admin | Phí có mã không hợp lệ |
| TC_UC29_API_017_ChargedToSai | UC29 | API/VALIDATION | system_admin | Giai đoạn hiện tại chỉ hỗ trợ PARTNER chargedTo |
| TC_UC29_API_018_DraftSuaVaLuuTru | UC29 | API/STATE_TRANSITION | system_admin | Tạo/sửa/lưu trữ loại phí QA DRAFT và chặn mã trùng |
| TC_UC29_API_019_VersionTuongLaiKhongAnhHuongHienTai | UC29 | API/STATE_TRANSITION | system_admin | Phí QA hiệu lực năm 2099 không tác động giao dịch hôm nay |
| TC_UC29_API_020_BienTyLeVaKyHieuLuc | UC29 | API/STATE_TRANSITION | system_admin | Version phí giới hạn tỷ lệ và khoảng thời gian |
| TC_UC29_API_021_CauHinhVaVersionCanhTranh | UC29 | API/STATE_TRANSITION | system_admin | Lưu cùng giá trị cap và chặn optimistic version cũ |
| TC_UC29_UI_001_QuanLyPhiSan | UC29 | UI/HAPPY_PATH | system_admin | Admin mở quản lý phí sàn |
| TC_UC29_UI_002_MoCauHinhPhi | UC29 | UI/HAPPY_PATH | system_admin | Admin mở dialog giới hạn phí rồi xem, không lưu |
| TC_UC29_UI_003_ChanPartner | UC29 | UI/AUTHORIZATION | partner_admin | Partner không mở cấu hình phí nền tảng |
| TC_UC30_API_001_PhanTichTacDong_customer | UC30 | API/OWNERSHIP | customer | customer phân tích tác động xóa own account chỉ đọc |
| TC_UC30_API_002_PhanTichTacDong_employee | UC30 | API/OWNERSHIP | employee | employee phân tích tác động xóa own account chỉ đọc |
| TC_UC30_API_003_PhanTichTacDong_parking_manager | UC30 | API/OWNERSHIP | parking_manager | parking_manager phân tích tác động xóa own account chỉ đọc |
| TC_UC30_API_004_PhanTichTacDong_partner_admin | UC30 | API/OWNERSHIP | partner_admin | partner_admin phân tích tác động xóa own account chỉ đọc |
| TC_UC30_API_005_TrangThaiOwn | UC30 | API/HAPPY_PATH | customer | Customer đọc trạng thái yêu cầu own hiện tại |
| TC_UC30_API_006_GuestImpact | UC30 | API/AUTHORIZATION | anonymous | Guest không truy cập account-deletion cá nhân |
| TC_UC30_API_007_GuestCurrent | UC30 | API/AUTHORIZATION | anonymous | Guest không truy cập account-deletion cá nhân |
| TC_UC30_API_008_GuestKhongXoa | UC30 | API/AUTHORIZATION | anonymous | Guest không tạo yêu cầu xóa |
| TC_UC30_API_009_GuestKhongHuy | UC30 | API/AUTHORIZATION | anonymous | Guest không hủy yêu cầu xóa |
| TC_UC30_API_010_SysKhongSelfDelete | UC30 | API/AUTHORIZATION | system_admin | System admin không có authority self-delete |
| TC_UC30_API_011_SysKhongImpact | UC30 | API/AUTHORIZATION | system_admin | System admin không có authority impact-self |
| TC_UC30_API_012_GuestKhongAudit | UC30 | API/AUTHORIZATION | anonymous | Guest không đọc kho account đã xóa |
| TC_UC30_API_013_CustomerKhongAudit | UC30 | API/AUTHORIZATION | customer | Customer không đọc dữ liệu lưu trữ account khác |
| TC_UC30_API_014_AuditCanLyDo | UC30 | API/VALIDATION | system_admin | Tra cứu archive yêu cầu lý do |
| TC_UC30_API_015_AuditDanhSach | UC30 | API/AUTHORIZATION | system_admin | Admin tra cứu audit với lý do QA |
| TC_UC30_API_016_LookupThieuTruong | UC30 | API/VALIDATION | system_admin | HMAC lookup thiếu trường không được xử lý |
| TC_UC30_API_017_LookupSaiEnum | UC30 | API/VALIDATION | system_admin | HMAC lookup từ chối loại định danh sai |
| TC_UC30_API_018_DisposableTaoTrungVaHuy | UC30 | API/STATE_TRANSITION | qa_disposable | Chỉ account QA disposable được tạo yêu cầu xóa rồi hủy trước purge |
| TC_UC30_UI_001_HienThiXoaTaiKhoan | UC30 | UI/HAPPY_PATH | customer | Customer thấy chức năng xóa tài khoản |
| TC_UC30_UI_002_XemTacDongKhongGui | UC30 | UI/HAPPY_PATH | customer | Customer mở phân tích tác động rồi quay lại, không xác nhận xóa |
| TC_UC30_UI_003_AuditArchiveAdmin | UC30 | UI/HAPPY_PATH | system_admin | Admin mở dữ liệu lưu trữ xóa account |
