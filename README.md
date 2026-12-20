# VehicleManagement Automation

> TC **Fail / Not Executed / Suspended / Crashed** tự tạo một báo cáo Word theo mẫu, giữ đúng trạng thái. Xem [cách mở và cấu hình bug report](docs/BUG_REPORTS.md). Pass không tạo báo cáo.


> Bộ 521 TC của 30 UC đã dùng từng keyword chuẩn trong Script/Manual. Xem [cách xem, sửa và chạy](docs/NATIVE_KEYWORD_MIGRATION.md) và [chứng cứ kiểm tra](docs/NATIVE_KEYWORD_VERIFICATION.md). Sau khi nhận cập nhật, chọn **Project → Refresh (Ctrl+F5)**. Mở rộng Try/For/If/Finally trong Manual để xem các bước.


Dự án automation test bằng Katalon Studio 11.7.0 cho hệ thống quản lý bãi xe, bao gồm kiểm thử giao diện web (Web UI) và API trên môi trường local.

README này quy định cách tổ chức test, đặt tên, liên kết với use case và quản lý kết quả để dễ mở rộng, bảo trì và bàn giao.

## 1. Phạm vi và tài liệu tham chiếu

- Project Katalon: `C:\DiskD\test_automation\VehicleManagement_Automation`.
- File mở project: `VehicleManagement_Automation.prj`.
- Loại project đã chọn: `Web`.
- Tài liệu yêu cầu: `C:\DiskD\VehicleManagement\docs\24810046_VoVanTu_24810022_DoBaoAn_KhaoSatVaMoHinhHoaYeuCau.docx`, phần **Đặc tả use case hệ thống quản lý bãi xe**.
- Phạm vi quản lý: **30 use case**, gồm 28 use case trong tài liệu và 2 use case bổ sung: **Quản lý và cấu hình phí sàn**, **Xóa tài khoản**.

Các mã `UC01`–`UC28` trong README được quy ước theo thứ tự xuất hiện trong phần đặc tả. Tài liệu gốc chưa gán các mã này. `UC29` và `UC30` là mã bổ sung để quản lý kiểm thử.

Danh sách này là phạm vi cần xây dựng test; trạng thái hoàn thành được theo dõi bằng test case và kết quả thực thi.

## 2. Các khái niệm cơ bản

| Khái niệm | Ý nghĩa | Ví dụ |
| --- | --- | --- |
| Use case (UC) | Một chức năng hoặc luồng nghiệp vụ trong yêu cầu | UC02 – Đăng nhập |
| Test case (TC) | Một kịch bản cụ thể, có dữ liệu, thao tác và kết quả mong đợi | Đăng nhập thành công bằng tài khoản hợp lệ |
| Test Suite | Nhóm test case được chọn để chạy cùng nhau | Bộ kiểm tra nhanh Web UI |
| Web UI / UI | Kiểm thử qua trình duyệt và các phần tử giao diện | Nhập thông tin rồi nhấn nút đăng nhập |
| API | Gửi request và kiểm tra status, response, quyền truy cập hoặc dữ liệu | Gọi API được bảo vệ khi chưa xác thực |
| Smoke | Nhóm kiểm tra nhanh các luồng quan trọng | Mở ứng dụng và đăng nhập |
| Regression | Nhóm kiểm thử lại để phát hiện lỗi sau thay đổi | Chạy các kịch bản đã xây dựng cho chức năng bị ảnh hưởng |

Một use case thường cần nhiều test case: luồng thành công, dữ liệu không hợp lệ, dữ liệu biên, trạng thái nghiệp vụ và phân quyền. Số lượng test case phụ thuộc nội dung đặc tả.

## 3. Tổ chức thư mục

### 3.1. Cấu trúc quản lý đề xuất

Tổ chức theo **use case trước**, sau đó chia thành `WebUI` và `API` theo phạm vi kiểm thử cần triển khai.

```text
VehicleManagement_Automation/
├── VehicleManagement_Automation.prj
├── README.md
├── Profiles/
│   ├── default.glbl
│   └── local.glbl
├── Test Cases/
│   └── UseCases/
│       ├── UC01_DangKyTaiKhoanKhachHang/
│       │   ├── WebUI/
│       │   └── API/
│       ├── UC02_DangNhap/
│       │   ├── WebUI/
│       │   │   ├── TC_UC02_UI_001_DangNhapThanhCong.tc
│       │   │   └── TC_UC02_UI_002_DangNhapSaiMatKhau.tc
│       │   └── API/
│       │       └── TC_UC02_API_001_TuChoiTruyCapKhiChuaXacThuc.tc
│       ├── ...
│       ├── UC29_QuanLyVaCauHinhPhiSan/
│       │   ├── WebUI/
│       │   └── API/
│       └── UC30_XoaTaiKhoan/
│           ├── WebUI/
│           └── API/
├── Object Repository/
│   ├── Common/
│   └── UseCases/
│       └── UC02_DangNhap/
│           ├── WebUI/
│           └── API/
├── Test Suites/
│   ├── Smoke/
│   │   ├── TS_Smoke_WebUI.ts
│   │   └── TS_Smoke_API.ts
│   └── Regression/
│       ├── TS_Regression_WebUI.ts
│       └── TS_Regression_API.ts
├── Data Files/
├── Keywords/
├── Test Listeners/
├── Scripts/
└── Reports/
```

Cây trên mô tả cấu trúc đích và một số test case minh họa. Có thể tạo dần các thư mục khi triển khai từng use case.

### 3.2. Vai trò của từng thư mục

| Thư mục | Nội dung và cách sử dụng |
| --- | --- |
| `Test Cases` | Các kịch bản kiểm thử; mỗi TC có mục tiêu và kết quả mong đợi rõ ràng |
| `Object Repository` | Lưu phần tử giao diện và request API, dùng lại giữa các TC |
| `Profiles` | Lưu biến môi trường như URL web, URL API và thời gian chờ |
| `Test Suites` | Chọn và nhóm các TC để chạy; một TC có thể được dùng trong nhiều suite |
| `Data Files` | Lưu hoặc tham chiếu dữ liệu kiểm thử khi cần tách dữ liệu khỏi các bước chạy |
| `Keywords` | Chứa hàm dùng chung khi xuất hiện thao tác lặp lại, như đăng nhập hoặc chuẩn bị dữ liệu |
| `Test Listeners` | Chứa xử lý trước/sau khi chạy test khi có nhu cầu dùng chung |
| `Scripts` | Mã Groovy tương ứng với TC, do Katalon quản lý khi chỉnh sửa trong Manual/Script |
| `Reports` | Kết quả thực thi được tạo trong quá trình chạy theo cấu hình và tính năng đang dùng |

Tạo, đổi tên và di chuyển test case trong **Tests Explorer của Katalon** để Katalon cập nhật các thành phần và tham chiếu liên quan. Chỉnh sửa nội dung qua tab **Manual** hoặc **Script** của test case.

## 4. Danh sách 30 use case

| Mã UC | Tên use case | Tên thư mục trong `Test Cases/UseCases` |
| --- | --- | --- |
| UC01 | Đăng ký tài khoản khách hàng | `UC01_DangKyTaiKhoanKhachHang` |
| UC02 | Đăng nhập | `UC02_DangNhap` |
| UC03 | Quản lý tài khoản người dùng | `UC03_QuanLyTaiKhoanNguoiDung` |
| UC04 | Quản lý vai trò và phân quyền | `UC04_QuanLyVaiTroVaPhanQuyen` |
| UC05 | Đăng ký trở thành đối tác | `UC05_DangKyTroThanhDoiTac` |
| UC06 | Xét duyệt đăng ký đối tác | `UC06_XetDuyetDangKyDoiTac` |
| UC07 | Quản lý bãi xe và sơ đồ đỗ xe | `UC07_QuanLyBaiXeVaSoDoDoXe` |
| UC08 | Quản lý loại vé và bảng giá | `UC08_QuanLyLoaiVeVaBangGia` |
| UC09 | Quản lý nhân viên | `UC09_QuanLyNhanVien` |
| UC10 | Quản lý ca trực và phân công nhân viên | `UC10_QuanLyCaTrucVaPhanCongNhanVien` |
| UC11 | Quản lý khách hàng | `UC11_QuanLyKhachHang` |
| UC12 | Tìm kiếm và xem thông tin bãi xe | `UC12_TimKiemVaXemThongTinBaiXe` |
| UC13 | Quản lý phương tiện khách hàng | `UC13_QuanLyPhuongTienKhachHang` |
| UC14 | Đăng ký vé tháng hoặc vé dài hạn | `UC14_DangKyVeThangHoacVeDaiHan` |
| UC15 | Xét duyệt vé và cấp thẻ | `UC15_XetDuyetVeVaCapThe` |
| UC16 | Gia hạn vé | `UC16_GiaHanVe` |
| UC17 | Đặt chỗ trước | `UC17_DatChoTruoc` |
| UC18 | Ghi nhận xe vào | `UC18_GhiNhanXeVao` |
| UC19 | Ghi nhận xe ra | `UC19_GhiNhanXeRa` |
| UC20 | Tra cứu phiên và lịch sử gửi xe | `UC20_TraCuuPhienVaLichSuGuiXe` |
| UC21 | Quản lý thẻ xe | `UC21_QuanLyTheXe` |
| UC22 | Xử lý mất thẻ | `UC22_XuLyMatThe` |
| UC23 | Thanh toán phí dịch vụ | `UC23_ThanhToanPhiDichVu` |
| UC24 | Tra cứu hóa đơn và lịch sử thanh toán | `UC24_TraCuuHoaDonVaLichSuThanhToan` |
| UC25 | Xem báo cáo, thống kê | `UC25_XemBaoCaoThongKe` |
| UC26 | Gửi và theo dõi yêu cầu hỗ trợ | `UC26_GuiVaTheoDoiYeuCauHoTro` |
| UC27 | Tiếp nhận và xử lý yêu cầu hỗ trợ | `UC27_TiepNhanVaXuLyYeuCauHoTro` |
| UC28 | Hỏi đáp và tra cứu với trợ lý AI | `UC28_HoiDapVaTraCuuVoiTroLyAI` |
| UC29 | Quản lý và cấu hình phí sàn — bổ sung | `UC29_QuanLyVaCauHinhPhiSan` |
| UC30 | Xóa tài khoản (account) — bổ sung | `UC30_XoaTaiKhoan` |

Giữ mã UC ổn định khi bổ sung test case. Nếu đổi tên hiển thị của use case, cập nhật bảng này và các tham chiếu liên quan.

## 5. Quy ước tên test case

### 5.1. Cấu trúc tên

```text
TC_<MaUC>_<LoaiTest>_<SoThuTu>_<TenKichBan>
```

Ví dụ:

```text
TC_UC02_UI_001_DangNhapThanhCong
│  │    │  │   │
│  │    │  │   └─ Tên kịch bản: đăng nhập thành công
│  │    │  └───── Số thứ tự test case: 001
│  │    └──────── Kiểm thử giao diện: UI
│  └───────────── Use case Đăng nhập: UC02
└──────────────── Test case: TC
```

| Thành phần | Quy định |
| --- | --- |
| `TC` | Tiền tố nhận biết test case |
| `UC02` | Mã use case trong danh sách quản lý |
| `UI` hoặc `API` | `UI` cho giao diện trình duyệt; `API` cho kiểm thử request/response |
| `001` | Ba chữ số, tăng dần riêng trong từng cặp UC và loại test; ví dụ UC02/UI và UC02/API đều bắt đầu từ 001 |
| `DangNhapThanhCong` | Tên tiếng Việt không dấu, viết hoa chữ đầu mỗi từ, diễn đạt rõ tình huống hoặc kết quả cần kiểm tra |

### 5.2. Nguyên tắc đặt tên

- Dùng dấu gạch dưới `_` để tách các thành phần của tên TC.
- Dùng tên không dấu, không có khoảng trắng để dễ tìm kiếm và dùng trong script.
- Giữ mã và số thứ tự ổn định; cấp số mới khi thêm kịch bản.
- Các biến thể dữ liệu của cùng một kịch bản có thể dùng chung TC khi cách chạy hỗ trợ; nếu kết quả mong đợi hoặc luồng xử lý khác nhau, cân nhắc tách thành TC riêng.
- Khi tạo TC trong Katalon, nhập tên không kèm đuôi `.tc`; Katalon tạo file tương ứng.

### 5.3. Ví dụ tên TC

Các ví dụ sau dùng để minh họa cách đặt tên. Khi triển khai, xác nhận lại kết quả mong đợi bằng đặc tả và hành vi nghiệp vụ đã thống nhất.

| Tên TC | Mục tiêu |
| --- | --- |
| `TC_UC02_UI_001_DangNhapThanhCong` | Đăng nhập thành công và chuyển đến khu vực phù hợp với vai trò |
| `TC_UC02_UI_002_DangNhapSaiMatKhau` | Kiểm tra thông báo và trạng thái khi mật khẩu không đúng |
| `TC_UC02_UI_003_DangNhapTaiKhoanBiKhoa` | Kiểm tra giới hạn truy cập của tài khoản bị khóa |
| `TC_UC02_API_001_TuChoiTruyCapKhiChuaXacThuc` | API được bảo vệ từ chối request thiếu thông tin xác thực |
| `TC_UC29_UI_001_CapNhatCauHinhPhiSanHopLe` | Kiểm tra cập nhật cấu hình phí sàn bằng dữ liệu hợp lệ |
| `TC_UC29_API_001_TuChoiCapNhatPhiSanKhiKhongDuQuyen` | Kiểm tra phân quyền cập nhật cấu hình phí sàn |
| `TC_UC30_UI_001_XoaTaiKhoanDuDieuKien` | Kiểm tra luồng xóa tài khoản đáp ứng điều kiện nghiệp vụ |
| `TC_UC30_API_001_TuChoiXoaTaiKhoanKhiChuaXacThuc` | Kiểm tra API xóa tài khoản yêu cầu xác thực |

## 6. Quy ước tên các thành phần khác

| Thành phần | Quy ước | Ví dụ |
| --- | --- | --- |
| Thư mục use case | `<MaUC>_<TenUseCaseKhongDau>` | `UC02_DangNhap` |
| Test Suite | `TS_<NhomChay>_<LoaiTest>` | `TS_Smoke_WebUI`, `TS_Regression_API` |
| Ô nhập giao diện | `inp_<TenTruong>` | `inp_Username`, `inp_Password` |
| Nút bấm | `btn_<HanhDong>` | `btn_Login` |
| Văn bản/thông báo | `txt_<NoiDung>` | `txt_LoginError` |
| Liên kết | `lnk_<DichDen>` | `lnk_ForgotPassword` |
| Request API | `<HTTP_METHOD>_<TaiNguyenHoacHanhDong>` | `GET_PublicParkingLots` |
| Test Data | `TD_<MaUC>_<NoiDung>` | `TD_UC02_DuLieuDangNhap` |
| Execution Profile | Tên môi trường viết thường | `local`, `staging` |
| Biến môi trường | Chữ hoa, phân tách bằng `_` | `WEB_BASE_URL`, `API_BASE_URL`, `TIMEOUT` |

Đặt object riêng của từng UC trong `Object Repository/UseCases/<MaUC_TenUC>/WebUI` hoặc `API`. Đặt object được nhiều UC dùng chung trong `Object Repository/Common` để tái sử dụng.

## 7. Mẫu mô tả test case

Điền phần mô tả khi tạo TC để có thể đối chiếu lại yêu cầu khi test thất bại.

```text
Mã TC: TC_UC02_UI_001_DangNhapThanhCong
Use case: UC02 - Đăng nhập
Nguồn yêu cầu: Tài liệu đặc tả, Use Case Đăng nhập, luồng chính
Mục tiêu: Đăng nhập bằng tài khoản hợp lệ và truy cập đúng khu vực theo vai trò.

Tiền điều kiện:
- Frontend, backend và Keycloak local đang hoạt động.
- Có tài khoản kiểm thử hợp lệ, đã xác thực, đang hoạt động và được cấp quyền.
- Trình duyệt chưa có phiên đăng nhập.

Dữ liệu:
- Tài khoản kiểm thử dành cho vai trò cần kiểm tra.
- Thông tin đăng nhập được cấu hình riêng cho môi trường chạy.

Các bước:
1. Mở trình duyệt và truy cập ứng dụng.
2. Mở chức năng đăng nhập và chờ trang xác thực sẵn sàng.
3. Nhập tên đăng nhập hoặc email và mật khẩu hợp lệ.
4. Gửi yêu cầu đăng nhập.
5. Chờ ứng dụng hoàn tất xác thực.

Kết quả mong đợi:
- Đăng nhập thành công.
- Được chuyển đến khu vực phù hợp với vai trò.
- Hiển thị phần tử nhận diện của trang đích.

Sau kiểm thử:
- Kết thúc phiên kiểm thử và đóng trình duyệt.
- Dọn dữ liệu do TC tạo ra nếu có.
```

Với TC API, bổ sung endpoint, HTTP method, thông tin xác thực cần thiết, dữ liệu request và các điều kiện cần kiểm tra trong response. Chọn các trường liên quan đến yêu cầu, ví dụ HTTP status, cấu trúc dữ liệu, mã lỗi nghiệp vụ hoặc quyền truy cập.

Có thể gắn tag như `uc02`, `ui`, `api`, `smoke`, `positive`, `negative`, `permission` để tìm kiếm và phân nhóm.

## 8. Cấu hình môi trường local

Project đã có profile `local`. Các giá trị đang được cấu hình:

| Biến | Giá trị | Kiểu đề xuất |
| --- | --- | --- |
| `WEB_BASE_URL` | `http://localhost:5173` | String |
| `API_BASE_URL` | `http://localhost:8080/vehicle-management/api` | String |
| `TIMEOUT` | `30` giây | Number |

Trong profile hiện tại, `TIMEOUT` đang có kiểu **String**. Trước khi dùng cho các bước chờ, mở **Profiles → local → Manual**, đổi kiểu biến thành **Number** và lưu lại.

Trước khi chạy test:

1. Khởi động các dịch vụ local cần cho TC. Luồng đăng nhập của dự án sử dụng Keycloak.
2. Kiểm tra URL web và API phù hợp với cấu hình ứng dụng đang chạy.
3. Chọn profile **local** trên thanh công cụ Katalon.
4. Chuẩn bị tài khoản và dữ liệu cho vai trò đang kiểm tra.

Dùng biến môi trường trong các bước test để dễ thay đổi URL. Khi cần thêm mật khẩu hoặc token vào profile, dùng biến **Protected** của Katalon; giữ thông tin xác thực thật ngoài README và mã nguồn dùng chung.

## 9. Quy trình thêm và chạy test

1. Đọc UC tương ứng: tác nhân, tiền điều kiện, luồng chính và ngoại lệ.
2. Liệt kê kịch bản cần kiểm tra; xác định dữ liệu và kết quả mong đợi trước khi tạo bước chạy.
3. Trong **Test Cases → UseCases**, tạo thư mục UC và nhánh `WebUI` hoặc `API` cần dùng.
4. Tạo TC theo quy ước tên, điền mô tả và tag.
5. Tạo hoặc tái sử dụng object trong **Object Repository**.
6. Thêm bước bằng **Manual**, **Record Web** hoặc **Script**. Với API, tạo **New → Web Service Request** trong Object Repository rồi gọi request từ TC.
7. Thêm bước kiểm tra kết quả. Với UI, kiểm tra trang/phần tử sau thao tác; với API, kiểm tra status và nội dung response theo yêu cầu.
8. Chạy riêng TC với profile `local`; kiểm tra **Log Viewer** và **Console** khi có lỗi.
9. Sau khi TC chạy ổn định, thêm vào suite Smoke hoặc Regression phù hợp và lưu bằng **Ctrl + S**.

Ưu tiên bước chờ có điều kiện như chờ phần tử hiển thị hoặc có thể thao tác. Với mỗi TC, chuẩn bị đủ dữ liệu đầu vào và bước dọn dẹp để có thể chạy lại độc lập. Các luồng nhiều giai đoạn có thể được triển khai thành một TC xuyên suốt hoặc chia TC với bước chuẩn bị dữ liệu rõ ràng.

## 10. Theo dõi kết quả và độ bao phủ

Ghi lại thông tin sau khi tổng hợp kết quả chạy:

| Thông tin | Nội dung cần ghi |
| --- | --- |
| Mã UC / TC | Liên kết kịch bản với chức năng cần kiểm tra |
| Môi trường | Profile, URL, phiên bản ứng dụng hoặc mã commit nếu có |
| Thời điểm chạy | Ngày giờ thực hiện |
| Kết quả | Passed, Failed, Error hoặc trạng thái Katalon hiển thị |
| Bằng chứng | Log, ảnh chụp hoặc response liên quan |
| Lỗi phát hiện | Mã lỗi và thông tin tái hiện nếu có |

Khi đánh giá bao phủ, đối chiếu cả luồng chính, ngoại lệ và quyền của các tác nhân trong từng UC. Một lần chạy thành công của một TC chỉ xác nhận kịch bản và dữ liệu đã chạy.

Với UC29 và UC30, cần bổ sung yêu cầu chi tiết làm cơ sở cho kết quả mong đợi: quyền thao tác, dữ liệu hợp lệ, điều kiện được thực hiện và trạng thái sau thao tác. Riêng test xóa tài khoản sử dụng tài khoản kiểm thử có thể tạo lại để bảo đảm khả năng chạy lặp.

<!-- uc01-uc10-automation:start -->
## Bộ automation UC01 đến UC10

Đã dựng 144 TC gốc Katalon: 118 API/nghiệp vụ và 26 Web UI, cùng 3 suite chạy tuần tự trong `Test Suites/UC01_UC10`. Logic dùng chung nằm trong `Keywords/qa`, định nghĩa từng ca nằm trong `Include/data/UCxx_*.json`.

- [Hướng dẫn cấu hình và chạy](docs/RUN_GUIDE.md)
- [Kế hoạch và truy vết 10 use case](docs/UC01_UC10_TEST_PLAN.md)
- [Danh mục 144 test case](docs/TEST_CASE_CATALOG.md)
- [Kết quả kiểm chứng thực tế](docs/VERIFICATION.md)
- [Lỗi ứng dụng, vấn đề môi trường và dữ liệu còn thiếu](docs/FINDINGS.md)

Chạy `TS_UC01_UC10_Smoke` trước, sau đó chạy lần lượt suite API và WebUI với profile `local`. Các TC BLOCKED cần được xử lý tiền điều kiện trước khi kết luận đạt. Một số ca đang tái hiện lỗi thật của ứng dụng; xem báo cáo thay vì kỳ vọng toàn bộ suite xanh.

Thông tin đăng nhập cục bộ, driver Chrome và kết quả riêng nằm trong `.local/`, đã được loại khỏi Git. Bản mẫu tài khoản để chia sẻ nằm trong `Include/config/accounts.example.json`.
<!-- uc01-uc10-automation:end -->

<!-- template-report:start -->
## Báo cáo CSV và PDF theo mẫu test case

Đã bổ sung bộ xuất theo bố cục phiếu test case trong workbook tham chiếu, với màu xanh/xám và trạng thái riêng. Sau mỗi Test Suite, listener tạo `TemplateReport/TestCases.csv`, `TestCases.pdf` và các CSV riêng cho từng TC bên trong thư mục report của lần chạy.

Xem [hướng dẫn báo cáo theo mẫu](docs/TEMPLATE_REPORT.md) để cấu hình người tạo/duyệt, tìm file hoặc xuất lại kết quả cũ. Có thể xuất lại bằng `tools/Export-TemplateReport.ps1`.

CSV giữ dữ liệu và vị trí hàng/cột; PDF giữ bố cục và màu. Kết quả lượt chạy mới được ghi theo từng step thực; lịch sử thiếu dữ liệu step giữ kết quả tổng hợp.
<!-- template-report:end -->

## Bộ UC11 đến UC20

Đã bổ sung 182 TC (153 API/nghiệp vụ và 29 WebUI), phân loại riêng từng UC. Xem [kế hoạch và cách chạy](docs/UC11_UC20_TEST_PLAN.md), [danh mục TC](docs/UC11_UC20_TEST_CASE_CATALOG.md), [đối chiếu nguồn](docs/UC11_UC20_TRACEABILITY.md) và [kết quả kiểm chứng](docs/UC11_UC20_VERIFICATION.md). Mở `Test Suites/UC11_UC20` để chạy toàn bộ hoặc chọn từng UC.

PDF/CSV theo mẫu được xuất tại `Reports/Latest_TemplateReport.*`; báo cáo từng UC ở `Reports/Latest_ByUseCase/UCxx/`. UI kiểm tra/phục hồi FE ở tiền kiểm TC mới; step không Pass dừng TC hiện tại, suite tiếp tục TC khác.

## Bộ automation UC21–UC30

Đã bổ sung 195 TC (167 API/nghiệp vụ + 28 UI), mỗi UC một JSON và suite All/API/WebUI. Toàn dự án có 521 TC cho 30 UC.

- Chạy `Test Suites/UC21_UC30/TS_UC21_UC30_All` hoặc suite riêng của UC.
- [Kế hoạch và hướng dẫn chạy](docs/UC21_UC30_TEST_PLAN.md) · [Danh mục TC](docs/UC21_UC30_TEST_CASE_CATALOG.md) · [Truy vết](docs/UC21_UC30_TRACEABILITY.md).
- [Kết quả kiểm chứng](docs/UC21_UC30_VERIFICATION.md) · [Phát hiện và giới hạn](docs/UC21_UC30_FINDINGS.md).
- Báo cáo mẫu: `Reports/Latest_UC21_UC30.pdf`, `.csv` và `Reports/Latest_ByUseCase/UC21/…UC30/`.
- Các ca thiếu phí sàn/thẻ vật lý/account QA disposable hoặc dịch vụ AI ghi BLOCKED, không biến thành Pass. Xóa account không tác động 5 tài khoản phân quyền đã cung cấp.

### Kết quả theo từng step

Các Script ghi kết quả từng step logic. Step Pass mới chạy tiếp; step khác Pass dừng luồng nghiệp vụ của TC đó, báo cáo không hiển thị các step phía sau; suite tiếp tục TC khác và cleanup vẫn chạy. CSV/PDF giữ layout, mở rộng thành một dòng cho từng step. Xem [docs/STEP_RESULTS.md](docs/STEP_RESULTS.md).

Footer góc trái của PDF không còn tên suite/múi giờ; số trang góc phải vẫn giữ. Mẫu bug report và bộ xuất loại bỏ dòng ghi công getmarker ở footer. Các thay đổi áp dụng cho lần xuất mới; các báo cáo lịch sử thiếu trace không được suy diễn thành kết quả của từng hành động mới.
