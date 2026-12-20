# Bộ WebUI bổ sung theo checklist Excel

Nguồn: `Nhom01_A04c_WebAppTesting_TestCasesExampleForWeb.xlsx`, SHA256 `a07c73d44f79f9071aa70e4b3be99a82f432a7e75bcb1bb53b66b12d9671c90b`. Đọc đủ 187 nguyên tắc, giữ nguyên file gốc.

Bổ sung **92 TC WebUI** cho 30 UC, với **1383 step**. Không tạo TC API. Bộ cũ 522 TC và các suite cũ giữ nguyên; không gọi `WS`, `Support.api` hoặc helper tạo fixture qua API trong script mới.

## Cách chạy

Chọn profile `local`, Chrome thường. Mở `Test Suites/WebUI_Checklist`: mỗi UC có một thư mục/suite riêng; có All, UC01–10, UC11–20, UC21–30, Smoke và QA_Lifecycle. Chạy tuần tự, tối đa một browser của TC tại một thời điểm.

Mỗi thao tác/kiểm tra là keyword WebUI chuẩn trong Script và hiển thị trong Manual. Mỗi step có Expected/Actual/Status qua recorder hiện tại. Dừng TC khi step không Pass, finally vẫn cleanup/đóng browser và suite tiếp tục TC khác. Report và bug report dùng layout hiện có.

## Điều kiện và giới hạn

- Dùng credential riêng trong `.local/accounts.json`. Không ghi credential vào source.
- QA EMP 001 cần setup trước bằng suite QA_Setup đã có. Form đặt chỗ chỉ đọc lot ID trong `.local/fixtures-uc11-uc20.json`; không tạo fixture bằng API.
- Không thay đổi cấu hình SePay và không xác nhận thanh toán trong ca đặt chỗ. Không ghi permission mapping role gốc.
- Luồng QA_Lifecycle chỉ tạo xe có brand `QA Checklist ...` và role có code `QA_UI_...`, sau đó ngưng dùng bằng UI; finally chỉ nhắm record có marker riêng. Record được giữ INACTIVE như lịch sử nghiệp vụ.
- Không đồng nhất kiểm tra UI với kiểm chứng transaction/index/constraint database. Không giả định đã kiểm tra email client, tải lớn, DoS hay TLS trên môi trường local HTTP.
- Ngưỡng `webUiPageBudgetMs` mặc định 20000 ms là giả định kiểm tra local, có thể cấu hình trong `.local/config.json`; không thay thế benchmark hoặc tải hệ thống.
- UC28 thao tác đúng widget Trợ lý hỗ trợ CoParking; gửi câu hỏi QA chỉ hướng dẫn, đợi phản hồi mới và mở lại lịch sử. Chưa kết luận độ chính xác ngữ nghĩa toàn bộ câu trả lời; AI được UI báo tắt thì Suspended, không gửi câu hỏi. Shift+Enter được dùng để xuống dòng trong bản nháp, tránh gửi tin ngoài ý muốn. Các TC thẻ/xe vào-ra trong đợt này không giả lập ca đang mở hoặc thiết bị vật lý.

## Traceability

`Include/checklists/web-testing-principles.json` ghi từng nguyên tắc, sheet/cell gốc, TC liên quan và phần chưa tự động hóa. `AUTOMATED_UI_PARTIAL` có nghĩa phạm vi UI được kiểm tra, không phải toàn bộ nguyên tắc đã đạt. `OUTSIDE_WEBUI`, `DEFERRED_DEPLOYED_TLS`, `MANUAL_OR_FUTURE_UI` không được tính Pass.

## Danh mục TC mới

| UC | TC | Mục tiêu | Checklist | Steps |
|---|---|---|---|---|
| UC01 | TC_UC01_UI_101_SuaEmailGiuDuLieu | Sửa email sai sau validation, giữ nguyên họ tên và username | GEN-02, GUI-10, GEN-14, MAI-02 | 16 |
| UC01 | TC_UC01_UI_102_MatKhauVaBanPhim | Mật khẩu được che và Tab chuyển từ họ tên sang username | SEC-21, GUI-13 | 8 |
| UC02 | TC_UC02_UI_101_MatKhauKhongLuuCookie | Kiểm tra ô mật khẩu được che và không chứa mật khẩu trong cookie | SEC-13, SEC-21 | 9 |
| UC02 | TC_UC02_UI_102_TruyCapSauLamMoi | Đăng nhập, tải lại trang quản trị và giữ đúng phiên, đúng route | SEC-25, SEC-11, GUI-21 | 12 |
| UC03 | TC_UC03_UI_101_BoLocKyTuDacBiet | Nhập truy vấn có dấu nháy và xóa bộ lọc tài khoản | SEC-01, SEC-03, FIL-01, FIL-04 | 14 |
| UC03 | TC_UC03_UI_102_XoaBoLocBangNut | Xóa điều kiện tìm tài khoản bằng nút Xóa bộ lọc | GEN-11, FIL-04 | 12 |
| UC04 | TC_UC04_UI_101_HuyRoleUnicode | Mở tạo role mới, nhập tiếng Việt và hủy không lưu | WIN-09, GEN-14, GUI-06 | 17 |
| UC04 | TC_UC04_UI_102_TimRoleKhongGhiQuyenGoc | Tìm và xóa tìm kiếm role, giữ thao tác ở chế độ đọc | FIL-01, SEC-25 | 14 |
| UC05 | TC_UC05_UI_101_GiuHoSoSauLoi | Đăng ký đối tác sai mật khẩu xác nhận vẫn giữ họ tên, mã và tên đơn vị | GUI-10, GEN-02, GEN-14 | 17 |
| UC05 | TC_UC05_UI_102_CheHaiOMatKhau | Che cả mật khẩu và xác nhận khi nhập hồ sơ đối tác | SEC-21, GUI-13 | 9 |
| UC06 | TC_UC06_UI_101_ChuyenTabDuyetVaQuayLai | Mở duyệt onboarding từ danh sách tài khoản và quay lại danh sách | GEN-28, FIL-02 | 13 |
| UC06 | TC_UC06_UI_102_TaiLaiDungTabDuyet | Tải lại URL tab onboarding vẫn giữ màn hình duyệt | FIL-02, SEC-25 | 12 |
| UC07 | TC_UC07_UI_101_MoWizardKhongTaoBai | Mở wizard thêm bãi và đóng trước khi tạo dữ liệu | WIN-05, WIN-09, GEN-28 | 14 |
| UC07 | TC_UC07_UI_102_TimCauTrucVaXoa | Tìm mã cấu trúc bằng ký tự đặc biệt rồi xóa tìm kiếm | FIL-01, FIL-04, SEC-01 | 14 |
| UC08 | TC_UC08_UI_101_MoHuyTaoKeHoach | Mở tạo kế hoạch giá, kiểm tra bắt buộc và hủy bản nháp chưa lưu | GEN-01, GEN-02, WIN-09 | 14 |
| UC08 | TC_UC08_UI_102_TimQuyTacVaXoa | Tìm quy tắc giá với dấu nháy và phục hồi bộ lọc | FIL-01, FIL-04, SEC-01 | 14 |
| UC09 | TC_UC09_UI_101_HuySuaNhanVienQa | Mở hồ sơ QA EMP 001, sửa mã nháp rồi hủy | WIN-09, DAB-09, GUI-10 | 19 |
| UC09 | TC_UC09_UI_102_TimNhanVienKyTuDacBiet | Nhập dấu nháy vào tìm nhân viên rồi khôi phục danh sách | FIL-01, SEC-01, GEN-31, GEN-31 | 16 |
| UC10 | TC_UC10_UI_101_DieuHuongTuan | Chuyển tuần sau rồi tuần trước và quay đúng khoảng tuần | GEN-28, FIL-02 | 14 |
| UC10 | TC_UC10_UI_102_TimCaKyTuDacBiet | Tìm ca trực bằng chuỗi không khớp và xóa tìm kiếm | FIL-01, FIL-04, SEC-01 | 14 |
| UC11 | TC_UC11_UI_101_TimKhachHangKyTuDacBiet | Tìm khách bằng dấu nháy rồi phục hồi danh sách | FIL-01, FIL-04, SEC-01 | 14 |
| UC11 | TC_UC11_UI_102_HuyChinhSuaKhachHang | Mở cập nhật khách đang chọn và hủy thay đổi chưa lưu | WIN-09, DAB-09 | 16 |
| UC12 | TC_UC12_UI_101_BanKinhAmBiChan | Chặn ký tự âm và bán kính 0/51 km; giữ thông báo validation đúng phạm vi 1–50 | GEN-13, GEN-25, GEN-26, FIL-05 | 13 |
| UC12 | TC_UC12_UI_102_BanKinhKhongNhanChu | Ô bán kính không nhận chuỗi chữ và vẫn thao tác được bằng bàn phím | GEN-25, GUI-13 | 9 |
| UC13 | TC_UC13_UI_101_FormXeKhongNhanBienSoRong | Giữ hãng xe Unicode khi biển số trống bị từ chối, sau đó hủy | GEN-01, GUI-10, GEN-14 | 16 |
| UC13 | TC_UC13_UI_102_TimXeXssLiteral | Tìm xe bằng chuỗi markup, không thực thi HTML rồi xóa lọc | SEC-04, FIL-01 | 13 |
| UC14 | TC_UC14_UI_101_MoHuyDangKyVe | Mở đăng ký vé, đóng và quay về danh sách mà không gửi yêu cầu | WIN-09, GEN-28 | 15 |
| UC14 | TC_UC14_UI_102_TimVeKyTuDacBiet | Tìm vé theo chuỗi ký tự đặc biệt rồi xóa điều kiện | FIL-01, SEC-01 | 14 |
| UC15 | TC_UC15_UI_101_ChuyenPipelineBang | Chuyển pipeline sang bảng và quay lại, giữ trang duyệt vé | GRD-07, GEN-28 | 13 |
| UC15 | TC_UC15_UI_102_TimDuyetVeVaXoaLoc | Tìm đăng ký không khớp rồi dùng Xóa lọc khôi phục | FIL-01, GEN-11 | 13 |
| UC16 | TC_UC16_UI_101_LocVeTruocGiaHan | Tìm vé không khớp và phục hồi danh sách trước khi chọn gia hạn | FIL-01, FIL-04, SEC-01 | 14 |
| UC16 | TC_UC16_UI_102_TaiLaiVeGiuTrang | Đi đến danh sách vé bằng UI, tải lại và kiểm tra lịch sử đăng ký | GEN-28, GUI-21, SEC-25 | 14 |
| UC17 | TC_UC17_UI_101_QuyDinhChuaDongYKhongDat | Mở form đặt chỗ khách vãng lai và không cho xác nhận khi chưa đủ điều kiện | GEN-01, GEN-28 | 9 |
| UC17 | TC_UC17_UI_102_DanhSachDatChoTaiLai | Xem đặt chỗ đã lưu, tải lại vẫn ở trang tra cứu | GEN-28, GUI-21 | 8 |
| UC18 | TC_UC18_UI_101_ChuyenCheckInCheckOut | Từ màn xe vào chuyển xe ra rồi quay về xe vào | GEN-28 | 13 |
| UC18 | TC_UC18_UI_102_UidKhongTonTaiKhongTaoPhien | Lọc thẻ bằng UID QA không tồn tại, không chọn nhầm thẻ hoặc tạo phiên | FIL-01, GEN-14 | 16 |
| UC19 | TC_UC19_UI_101_ChuyenCheckOutCheckIn | Từ màn xe ra chuyển xe vào rồi quay về xe ra | GEN-28 | 13 |
| UC19 | TC_UC19_UI_102_GhiChuCheckoutUnicode | Nhập ghi chú Unicode chưa có phiên checkout và không phát sinh thanh toán | GEN-14, GUI-06 | 13 |
| UC20 | TC_UC20_UI_101_TimLichSuVaXoaLoc | Tìm lịch sử không khớp rồi Xóa lọc để phục hồi | FIL-01, GEN-11 | 13 |
| UC20 | TC_UC20_UI_102_TimLichSuKyTuDacBiet | Tìm lịch sử bằng dấu nháy, kiểm tra không lộ stack trace | SEC-01, SEC-03, FIL-01 | 14 |
| UC21 | TC_UC21_UI_101_HuyCapTheMoi | Mở cấp thẻ mới và hủy trước khi phát hành | WIN-09, GEN-28 | 14 |
| UC21 | TC_UC21_UI_102_SoLuongTheVuotBien | Mở cấp hàng loạt, nhập 0 và 101 để kiểm tra min/max rồi hủy | GEN-13, DAB-16, GEN-26 | 17 |
| UC22 | TC_UC22_UI_101_TraBienSoKhongTonTai | Nhập biển số QA không tồn tại vào form báo mất, không tạo phiếu | GEN-02, FIL-05 | 15 |
| UC22 | TC_UC22_UI_102_TimMatTheVaPhucHoi | Tìm phiếu mất thẻ bằng dấu nháy rồi khôi phục | FIL-01, SEC-01 | 14 |
| UC23 | TC_UC23_UI_101_HoaDonTimKhongThuTien | Tìm hóa đơn với chuỗi không hợp lệ, xóa tìm kiếm, không kích hoạt thu tiền | FIL-01, SEC-01, GEN-31 | 14 |
| UC23 | TC_UC23_UI_102_LamMoiHoaDonKhongThanhToan | Làm mới danh sách hóa đơn, giữ đúng màn hình và không mở thanh toán | GEN-28, SEC-25 | 13 |
| UC24 | TC_UC24_UI_101_XoaLocHoaDon | Tìm hóa đơn rồi Xóa lọc xóa đúng điều kiện tìm kiếm | GEN-11, FIL-04 | 12 |
| UC24 | TC_UC24_UI_102_HoaDonTaiLaiSauTim | Tìm hóa đơn có ký tự đặc biệt rồi tải lại vẫn truy cập đúng trang | FIL-01, SEC-01, GUI-21 | 16 |
| UC25 | TC_UC25_UI_101_BieuDoKhongCoGiaTriLoi | Làm mới dashboard và kiểm tra không hiển thị NaN/Infinity | GEN-30, GRD-14 | 13 |
| UC25 | TC_UC25_UI_102_DieuHuongBanPhimBieuDo | Dùng bàn phím mở và đóng bộ lọc bãi xe trên dashboard | GUI-13, GUI-18 | 14 |
| UC26 | TC_UC26_UI_101_GiuNoiDungKhiTieuDeVuotGioiHan | Mở yêu cầu hỗ trợ, nhập 151 ký tự và kiểm tra chặn ở 150, giữ nội dung Unicode | GEN-13, GUI-06, GEN-14 | 17 |
| UC26 | TC_UC26_UI_102_TimHoTroKyTuDacBiet | Tìm yêu cầu hỗ trợ với dấu nháy rồi xóa tìm kiếm | FIL-01, SEC-01 | 14 |
| UC27 | TC_UC27_UI_101_LamMoiTicketQuanTri | Làm mới danh sách hỗ trợ và dùng nút Xóa bộ lọc | GEN-11, GEN-28, FIL-04 | 14 |
| UC27 | TC_UC27_UI_102_TimHoiThoaiKhongMoNham | Tìm hội thoại theo mã QA không tồn tại, xóa để phục hồi danh sách | FIL-01, SEC-01 | 14 |
| UC28 | TC_UC28_UI_101_SoanTinUnicodeKhongGui | Soạn nháp Unicode và Shift+Enter trong đúng widget trợ lý, không gửi tin | GEN-14, GUI-06, GUI-13 | 20 |
| UC28 | TC_UC28_UI_102_TaiLaiHoiThoaiChat | Hỏi trợ lý AI cách xem vé, đợi câu trả lời và mở lại để kiểm tra lịch sử | GEN-28, DAB-01, GUI-10 | 25 |
| UC29 | TC_UC29_UI_101_MucTranAmVaVuot100 | Nhập mức trần -1 và 100.0001, nút Lưu phải bị khóa rồi hủy | GEN-13, GEN-26, GEN-27, WIN-09 | 17 |
| UC29 | TC_UC29_UI_102_MucTranBien0Va100KhongLuu | Giá trị biên 0 và 100 được nhận trên form, hủy giữ cấu hình gốc | GEN-13, GEN-27, WIN-09, DAB-09 | 22 |
| UC30 | TC_UC30_UI_101_HuyHopThoaiXoaKhongGui | Mở phân tích tác động xóa account rồi Quay lại, vẫn còn phiên hồ sơ | GEN-07, GUI-22, WIN-09, SEC-25 | 17 |
| UC30 | TC_UC30_UI_102_AuditBatBuocLyDo | Tra cứu archive không có lý do phải được từ chối rõ ràng | GEN-01, GEN-02, SEC-05 | 13 |
| UC13 | TC_UC13_UI_103_TaoSuaNgungXeQa | Tạo xe QA qua UI, tải lại xác nhận lưu, sửa màu rồi ngưng dùng | DAB-01, DAB-15, DAB-18, GEN-14, GUI-10 | 33 |
| UC04 | TC_UC04_UI_103_TaoRoleQaKhongQuyenGoc | Tạo role QA không sao chép quyền, tải lại xác nhận và ngưng dùng | DAB-01, DAB-09, GEN-07, GUI-22, SEC-25 | 27 |
| UC01 | TC_UC01_UI_103_HienThiTaiLaiVaResponsive | UC01: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 12 |
| UC02 | TC_UC02_UI_103_HienThiTaiLaiVaResponsive | UC02: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC03 | TC_UC03_UI_103_HienThiTaiLaiVaResponsive | UC03: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC04 | TC_UC04_UI_104_HienThiTaiLaiVaResponsive | UC04: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC05 | TC_UC05_UI_103_HienThiTaiLaiVaResponsive | UC05: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 12 |
| UC06 | TC_UC06_UI_103_HienThiTaiLaiVaResponsive | UC06: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC07 | TC_UC07_UI_103_HienThiTaiLaiVaResponsive | UC07: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC08 | TC_UC08_UI_103_HienThiTaiLaiVaResponsive | UC08: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC09 | TC_UC09_UI_103_HienThiTaiLaiVaResponsive | UC09: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC10 | TC_UC10_UI_103_HienThiTaiLaiVaResponsive | UC10: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC11 | TC_UC11_UI_103_HienThiTaiLaiVaResponsive | UC11: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC12 | TC_UC12_UI_103_HienThiTaiLaiVaResponsive | UC12: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 12 |
| UC13 | TC_UC13_UI_104_HienThiTaiLaiVaResponsive | UC13: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC14 | TC_UC14_UI_103_HienThiTaiLaiVaResponsive | UC14: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC15 | TC_UC15_UI_103_HienThiTaiLaiVaResponsive | UC15: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC16 | TC_UC16_UI_103_HienThiTaiLaiVaResponsive | UC16: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC17 | TC_UC17_UI_103_HienThiTaiLaiVaResponsive | UC17: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC18 | TC_UC18_UI_103_HienThiTaiLaiVaResponsive | UC18: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC19 | TC_UC19_UI_103_HienThiTaiLaiVaResponsive | UC19: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC20 | TC_UC20_UI_103_HienThiTaiLaiVaResponsive | UC20: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC21 | TC_UC21_UI_103_HienThiTaiLaiVaResponsive | UC21: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC22 | TC_UC22_UI_103_HienThiTaiLaiVaResponsive | UC22: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC23 | TC_UC23_UI_103_HienThiTaiLaiVaResponsive | UC23: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC24 | TC_UC24_UI_103_HienThiTaiLaiVaResponsive | UC24: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC25 | TC_UC25_UI_103_HienThiTaiLaiVaResponsive | UC25: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC26 | TC_UC26_UI_103_HienThiTaiLaiVaResponsive | UC26: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC27 | TC_UC27_UI_103_HienThiTaiLaiVaResponsive | UC27: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC28 | TC_UC28_UI_103_HienThiTaiLaiVaResponsive | UC28: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 21 |
| UC29 | TC_UC29_UI_103_HienThiTaiLaiVaResponsive | UC29: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
| UC30 | TC_UC30_UI_103_HienThiTaiLaiVaResponsive | UC30: kiểm tra tiêu đề, ảnh, viewport nhỏ và tải lại đúng màn hình | GUI-04, GUI-19, GUI-21, SEC-03, PER-01 | 16 |
