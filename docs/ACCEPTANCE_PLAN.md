# Đối chiếu bộ kiểm thử với Chương 3

Phạm vi theo Bảng 3.1–3.3 và Mục 6.1 của báo cáo CoParking. Danh mục trong `Include/traceability/acceptance-criteria.json` ghi US, AC, luồng, ca liên quan và điều kiện còn thiếu. Ca được liên kết là căn cứ rà soát. Một AC chỉ được tính Pass sau khi phạm vi của ca đã đủ và tất cả ca gắn với AC đó Pass ở bản chạy được đối chiếu.

## Chạy trong Katalon Studio

- Chọn profile `local`. Chạy `Test Suites/TheoKeHoach/Smoke/TS_KHKT_Smoke` trước.
- Chạy một lượt toàn bộ ca Katalon của kế hoạch bằng suite TS_KHKT_TongHop. Suite chạy tuần tự và mỗi ca chỉ xuất hiện một lần.
- Dùng TS_KHKT_HoiQuyDotBoSung để chạy lại riêng nhóm kiểm tra tìm bãi, xung đột đối tác, giấy tờ báo mất và trạng thái phiếu hỗ trợ.
- Chạy các suite chức năng theo thứ tự L09–L11, L01–L02, L03–L05, L06–L08. Ca trong suite chuẩn bị dữ liệu QA theo điều kiện của ca.
- Dùng `TS_KHKT_NFR04_CustomerMobile` ở 390 × 844 và `TS_KHKT_NFR04_AdminDesktop` ở 1280 × 900. Các bước responsive của /admin chạy desktop. Luồng đăng nhập, thao tác và tải lại trong các ca này tiếp tục được kiểm tra.
- Dùng `TS_KHKT_NFR03_Idempotency` để xác nhận đăng ký và gia hạn vé với năm lượt gửi lặp. Phần phát lại kết quả nhà cung cấp thanh toán cần bổ sung fixture hoặc môi trường thử phù hợp.
- Với ca bị chặn bởi dữ liệu, cấu hình hoặc dịch vụ, lưu trạng thái theo đúng lần chạy. Chỉ dùng dữ liệu và tài khoản QA. Các ca ghi dữ liệu mới yêu cầu API loopback và dọn bản ghi do chính ca tạo.

Khi vé hoặc thẻ QA lưu cục bộ không còn tồn tại, chạy Prepare-QaPrerequisites.ps1 với -Fixture PhysicalCard và -BackendEnvFile trỏ vào cấu hình backend local. Chế độ này dùng lại vé QA chuyên biệt hoặc tạo vé miễn phí mới ở bãi có sơ đồ với ô hợp lệ. Dữ liệu phục hồi nằm trong .local/qa-physical-card-base.json và dùng API loopback.

## Kiểm tra liên kết và đối chiếu kết quả

```powershell
python tools/Validate-AcceptancePlan.py
python tools/Validate-AcceptancePlan.py --report path/to/execution-results.json
python tools/Validate-AcceptancePlan.py --report path/to/execution-results.json --junit-report path/to/TEST-SubscriptionUseCaseImpl.xml
```

Có thể lặp lại `--report` và `--junit-report` cho các kết quả cùng bản build và cùng đợt kiểm thử. Đối chiếu lỗi khởi tạo môi trường trong log trước khi ghi nhận lỗi nghiệp vụ. Kết quả xung đột cần xử lý trước khi chốt. Kiểm định danh mục xác nhận cấu trúc và tham chiếu. Studio thực thi test và tạo báo cáo qua listener hiện có.

## Kiểm kê và dùng dữ liệu ba bãi

- Chạy Prepare-QaPrerequisites.ps1 với -Fixture Inventory để đối chiếu các bãi cùng xuất hiện trong phạm vi đối tác và quản lý. Đầu ra gồm trạng thái công khai, loại khu, vé và số bảng giá hiệu lực.
- TS_KHKT_XacMinhBaBai dùng bãi đã công khai để kiểm tra giữ và nhả ô vé tháng. Ca thiếu cấu hình và ca sơ đồ tự tạo bãi riêng, giữ nguyên dữ liệu ở ba bãi đang chuẩn bị.
- Ca báo giá gia hạn ưu tiên đọc vé đang hoạt động thuộc khách QA trong cùng phạm vi bãi và có bảng giá hiệu lực ngày nối kỳ. Khi không tìm thấy, ca dùng quy trình tạo vé QA riêng.

- Sau khi cấp thẻ vật lý QA, bước chuẩn bị đọc lại biên lai, đối chiếu mã vé và bãi, trạng thái PAID và số tiền của một giao dịch tiền mặt QA. Ca báo mất thẻ dùng lại chính vé đã xác minh và hủy phiếu do ca tạo.
- Ca khóa đổi biển số ở L09 dùng lại vé FREE đang hoạt động của riêng xe QA. Khi vé QA không còn sẵn, ca tự đăng ký và kích hoạt vé mới rồi lưu checkpoint để dùng lại. Ca gửi yêu cầu đổi biển số, kiểm tra HTTP 409 rồi đọc lại biển số và liên kết vé. Vé và xe QA được giữ phục vụ lần chạy sau do API không cho kết thúc vé còn hiệu lực.

## Phạm vi bằng chứng

Phần còn thiếu được ghi theo từng tiêu chí trong danh mục. AC-21-04 có hai ca JUnit kiểm tra quyền ngoại lệ biển số. Ca API/UI thực tế vẫn cần dữ liệu nhân viên QA phù hợp. Các ca dùng cho NFR-05 cần thực nghiệm với người dùng. NFR-01, NFR-06, NFR-07 và NFR-08 dùng phép đo hoặc bằng chứng theo kế hoạch đã được giao. Các kết quả kiểm định cấu trúc và kết quả chạy thử được ghi riêng khi cập nhật Mục 6.3.


## Đo phi chức năng và kiểm tra quyền

- `TS_KHKT_NFR02_PhanQuyen` gom 22 ca hồi quy QA sẵn có theo các phạm vi xác thực, vai trò, tổ chức, bãi và chủ sở hữu. Ca cấp URL cho tệp riêng tư vẫn cần fixture riêng để hoàn thành tiêu chí.
- `tools/Measure-OperationalChecks.py lookup` đo 100 lượt cho mỗi API tra cứu, tối đa 5 luồng đồng thời trên backend loopback. Tệp bằng chứng fixture có hai trường `build` và `parkingSessionCount`. Ép kiểm tra ít nhất 1.000 lượt gửi trước khi đo.
- `tools/Measure-OperationalChecks.py availability` ghi 6 cặp probe web/API trong 30 phút. Đối chiếu log staging để xác nhận không có lần phải khởi động lại ngoài dự kiến. Sử dụng token đọc QA còn hiệu lực cho toàn phiên.
- Hai chế độ nhận `--api-base`, `--build`, `--report` và đọc bearer từ biến `COPARKING_QA_BEARER`. Chế độ `lookup` nhận `--fixture-evidence`, chế độ `availability` nhận `--web-url`. Dùng `--help` để xem tham số.

## Kết quả local ngày 19/12/2026

- Suite tổng hợp ghi nhận 110 Pass, 11 Fail và 1 Not Executed trên 122 ca. Ca tìm bãi gần và ca duyệt vé chờ thanh toán đều Pass. [PDF lượt tổng hợp](../Reports/20261219_163200/TheoKeHoach/Smoke/TS_KHKT_TongHop/20261219_163200/TemplateReport/TestCases.pdf)
- Suite xác minh đạt 15/15, gồm hai ca mới về khóa biển số và tiền cọc thẻ. Lượt này xác nhận lại năm ca phạm vi bãi, ca giữ ô khi xe vào và ca gửi lặp yêu cầu gia hạn. [PDF lượt xác minh](../Reports/20261219_170222/TheoKeHoach/Smoke/TS_KHKT_XacMinhBaBai/20261219_170222/TemplateReport/TestCases.pdf)
- Theo kết quả mới nhất của mỗi ca, đã ghi nhận 119 Pass, 4 Fail và 1 Not Executed. Các ca còn Fail trong tập này cần hồ sơ QA thứ hai đã được duyệt cùng dữ liệu xe, vé và hoá đơn theo phạm vi. Ca SePay giữ Not Executed theo yêu cầu.
- Sau khi thay đổi keyword từ ngoài Studio, dùng Project → Refresh để nạp lại class trước khi chạy Test Suite.

## Hồi quy khách QA và thanh toán local

- Chạy Prepare-QaPrerequisites với chế độ AcceptanceCustomers để tạo hoặc xác minh khách QA đã duyệt và các trạng thái chưa có hồ sơ, chờ duyệt, bị từ chối. Khách đã duyệt có xe, vé đang hoạt động và hóa đơn của chính mình. Mật khẩu chỉ dùng trong cấu hình local.
- Bốn ca từng thiếu khách sở hữu thay thế đều Pass. Ca mới về lịch sử đã tạo và đóng hai lượt gửi riêng rồi xác nhận API chỉ trả dữ liệu của người đăng nhập. Ca đặt chỗ đọc lại mốc giữ 600 giây và hóa đơn UNPAID.
- Bộ mô phỏng nghiệp vụ giữ nguyên cổng thật ở trạng thái tắt. SePay và VNPay xử lý mỗi kết quả thanh toán một lần. Các ca bổ sung kiểm tra SePay xác nhận đúng hạn, đến muộn, điều kiện dùng để ghi nhận xe vào và liên kết phiên. Ca Katalon cần webhook SePay thật giữ Not Executed.
- Hai ca UI trạng thái hồ sơ Pass sau khi xác nhận đúng luồng. Hồ sơ hiển thị thông báo tương ứng, truy cập trang đăng ký vé bị đưa về trang chủ, mở lại hồ sơ vẫn hiển thị đúng trạng thái. API giới hạn quyền và từ chối kích hoạt khách chưa duyệt đều Pass.
- Ca tích hợp AC-27-03 phát hiện phiên bản hồ sơ đối tác vẫn bằng 0 sau khi cập nhật nội dung, thay vì tăng lên 1. Giao diện xét duyệt cần dữ liệu phiên bản để chặn thao tác trên bản cũ. Ca tích hợp dừng tại bước đối chiếu phiên bản.
- Suite TS_KHKT_KhachQaVaThanhToan chạy 12 ca trên profile local, gồm 11 Pass và 1 Not Executed. [PDF lượt xác minh](../Reports/20261219_223813/TheoKeHoach/Smoke/TS_KHKT_KhachQaVaThanhToan/20261219_223813/TemplateReport/TestCases.pdf)

## Bổ sung minh chứng và hồi quy ngày 19/12/2026

| Suite Katalon, profile local | Kết quả kiểm tra lại | Báo cáo |
| --- | --- | --- |
| TS_KHKT_XacMinhHoSoDoiTac | 2 Pass. Chặn quyết định trên bản hồ sơ cũ và đối chiếu hai người nộp. | [Kết quả](../Reports/20261219_225418/TheoKeHoach/Smoke/TS_KHKT_XacMinhHoSoDoiTac/20261219_225418/TemplateReport/execution-results.json) |
| TS_KHKT_XacMinhLichSuHaiKhach | 2 Pass. Tạo hai phiên gửi, đối chiếu phạm vi qua API và UI desktop. | [Kết quả](../Reports/20261219_230429/TheoKeHoach/Smoke/TS_KHKT_XacMinhLichSuHaiKhach/20261219_230430/TemplateReport/execution-results.json) |
| TS_KHKT_XacMinhDieuKienVe | 2 Pass. Chặn đăng ký xe khác chủ và loại vé không cung cấp ở bãi đích. | [Kết quả](../Reports/20261219_231456/TheoKeHoach/Smoke/TS_KHKT_XacMinhDieuKienVe/20261219_231456/TemplateReport/execution-results.json) |

AC-27-03, AC-08-01 và AC-05-02 có đủ phạm vi đối chiếu theo các ca mới và minh chứng trước đó. Ma trận có 57/96 tiêu chí đủ phạm vi, 39 tiêu chí còn bước xác minh. Mỗi tiêu chí còn mở ghi dữ liệu cần chuẩn bị, thao tác và kết quả mong đợi tại `nextVerification`. Các mục `lastVerifiedBackendEvidence` trỏ tới kết quả Surefire của các phương thức đã chạy. Tiêu chí cần minh chứng API hoặc UI vẫn mở khi mới có kết quả đơn vị hoặc tích hợp.

Ca hồ sơ tự tạo người nộp QA và đánh dấu xác thực email qua Keycloak loopback. Trường `qaBackendEnvFile` trong `.local/config.json` trỏ đến tệp cấu hình backend trên máy kiểm thử. Ca loại vé dùng hai bãi QA. Nếu danh mục giống nhau, ca dùng một điều kiện tạm thời cho vé năm ở bãi đích và trả lại danh mục tại bước dọn dữ liệu. Lượt đầu của suite loại vé dừng ở bước chuẩn bị vì hai bãi có danh mục giống nhau. Lượt xác minh cuối kiểm tra cả yêu cầu bị từ chối và danh mục được khôi phục.

Backend chạy 448 ca JUnit ở 30 lớp trong lượt bổ sung, gồm hai lượt PostgreSQL Testcontainers cho hồ sơ và dashboard, cùng nhóm hồi quy giá và quyền. Ca dashboard gieo giao dịch biết trước để đọc đúng số lượt xe vào/ra, xe đang gửi và doanh thu. Hóa đơn chưa trả, khoản nạp ví, hóa đơn khác bãi và hóa đơn ở biên cuối kỳ không làm tăng doanh thu của phạm vi đang lọc. Nhánh giao diện và đối soát API với bộ dữ liệu đó vẫn được ghi trong ma trận. Cổng thanh toán thật vẫn tắt trong lượt local.

## Xác minh bổ sung trên local ngày 19–20/12/2026

Lượt bổ sung xác minh đủ 21 trong 39 tiêu chí còn mở ở lượt trước. Ma trận hiện có 78/96 tiêu chí đủ minh chứng và 18 tiêu chí còn tình huống cần kiểm tra. Bảng dưới ghi lượt Katalon xác minh cuối của 21 ca, với 66 bước Pass và không ghi nhận lỗi dọn dữ liệu trong các lượt này.

| Phạm vi | Ca Pass | Báo cáo |
| --- | ---: | --- |
| Hồ sơ từ chối và nhật ký quyền | 2/2 | [Kết quả](../Reports/20261219_232651/TheoKeHoach/Smoke/TS_KHKT_HoSoVaNhatKyQuyen/20261219_232651/TemplateReport/execution-results.json) |
| Biển số, gia hạn, dashboard và phiếu đã hủy | 4/4 | [Kết quả](../Reports/20261219_232912/TheoKeHoach/Smoke/TS_KHKT_BoSungDuLieuQa/20261219_232912/TemplateReport/execution-results.json) |
| Thao tác khóa thẻ trên desktop | 1/1 | [Kết quả](../Reports/20261219_233702/TheoKeHoach/Smoke/TS_KHKT_ThaoTacKhoaThe/20261219_233702/TemplateReport/execution-results.json) |
| Đặt chỗ và giao dịch SePay mô phỏng qua API | 3/3 | [Kết quả](../Reports/20261219_235012/TheoKeHoach/Smoke/TS_KHKT_ThanhToanMoPhongNoiBo/20261219_235012/TemplateReport/execution-results.json) |
| Bản thay thế của bảng giá đã công bố | 1/1 | [Kết quả](../Reports/20261219_235133/TheoKeHoach/Smoke/TS_KHKT_BanThayTheQuyTacGia/20261219_235133/TemplateReport/execution-results.json) |
| Báo mất thẻ thiếu giấy tờ trên desktop | 1/1 | [Kết quả](../Reports/20261219_235611/TheoKeHoach/Smoke/TS_KHKT_BaoMatTheThieuGiayTo/20261219_235612/TemplateReport/execution-results.json) |
| Phiên cũ sau khi vô hiệu hóa tài khoản QA | 1/1 | [Kết quả](../Reports/20261220_000123/TheoKeHoach/Smoke/TS_KHKT_XacMinhPhienSauDoiTrangThai/20261220_000123/TemplateReport/execution-results.json) |
| Khách gửi và tra cứu yêu cầu hỗ trợ | 1/1 | [Kết quả](../Reports/20261220_000212/TheoKeHoach/Smoke/TS_KHKT_KhachGuiYeuCauHoTro/20261220_000212/TemplateReport/execution-results.json) |
| Từ chối phân ca trùng giờ và mở ca sớm | 1/1 | [Kết quả](../Reports/20261220_000244/TheoKeHoach/Smoke/TS_KHKT_XacMinhCaTrucQa/20261220_000244/TemplateReport/execution-results.json) |
| Biểu mẫu chặn đặt chỗ khi chưa đồng ý quy định | 1/1 | [Kết quả](../Reports/20261220_000552/TheoKeHoach/Smoke/TS_KHKT_QuyDinhDatCho/20261220_000552/TemplateReport/execution-results.json) |
| Xe vãng lai, thẻ, thanh toán thất bại và phiếu mất thẻ | 4/4 | [Kết quả](../Reports/20261220_000911/TheoKeHoach/Smoke/TS_KHKT_VanHanhXeVangLai/20261220_000911/TemplateReport/execution-results.json) |
| Trạng thái chờ thanh toán và hạn giữ trên WebUI | 1/1 | [Kết quả](../Reports/20261220_001244/TheoKeHoach/Smoke/TS_KHKT_DatChoChoThanhToanWeb/20261220_001244/TemplateReport/execution-results.json) |

Ca phiên đăng nhập phát hiện hồ sơ đối tác vẫn đọc được bằng phiên đã cấp trước khi tài khoản bị vô hiệu hóa. Backend đã bổ sung kiểm tra trạng thái tài khoản đã cấp cho người nộp trước khi trả hồ sơ. Bộ kiểm thử Java liên quan đạt 26 ca, gồm 8 ca tích hợp và 18 ca đơn vị. Lượt Katalon sau sửa dùng lại chính phiên của tài khoản QA và xác nhận truy cập bị từ chối.

Ca xe ra thêm một bản ghi giao dịch thất bại riêng cho hóa đơn QA rồi xác nhận lại hóa đơn, phiên gửi, trạng thái cổng và sự kiện xe ra. Đây là kiểm tra nghiệp vụ xe ra khi đã có giao dịch thất bại. Sau ca, test xóa bản ghi giao dịch mô phỏng rồi hoàn tất phiên QA.

Ca chờ thanh toán mở frontend loopback 5174 với backend mô phỏng 8082. Trong thư mục Katalon, chạy `tools/Start-QaSepay.ps1` để mở backend. Trong thư mục frontend, đặt `VITE_API_BASE_URL` bằng `http://127.0.0.1:8082/vehicle-management/api` và chạy `npm run dev -- --host 127.0.0.1 --port 5174 --strictPort`. Chọn profile `local-sepay-web` cho `TS_KHKT_DatChoChoThanhToanWeb`. Các ca có xác nhận thanh toán dùng tài khoản mô phỏng và không chuyển tiền thật.

Các tiêu chí còn mở và bước cần đối chiếu tiếp được ghi tại trường `nextVerification` trong [ma trận tiêu chí](../Include/traceability/acceptance-criteria.json).

| Phạm vi còn mở | Tiêu chí |
| --- | --- |
| Trợ lý AI | AC-12-01, AC-12-02, AC-12-03, AC-12-04, AC-12-05 |
| Sơ đồ bãi và biểu giá | AC-14-02, AC-14-04, AC-15-02, AC-15-03 |
| Phân ca và kích hoạt vé | AC-18-01, AC-18-03, AC-19-02 |
| Nghiệp vụ xe vào, xe ra và mất thẻ | AC-21-03, AC-21-04, AC-22-01, AC-22-02, AC-23-03 |
| Hiệu lực quyền của vai trò tùy chỉnh | AC-26-03 |

## Xác minh 18 tiêu chí còn lại ngày 20/12/2026

Bộ test đã có liên kết truy vết với 96/96 tiêu chí. Căn cứ báo cáo Katalon Studio, 95 tiêu chí đủ minh chứng trong ma trận, tăng từ 78 tiêu chí trước lượt bổ sung. Dữ liệu sử dụng cho lượt này được tạo trên môi trường local.

| Phạm vi | Ca Pass | Báo cáo |
| --- | ---: | --- |
| Duyệt và công bố phiên bản giá | 1/1 | [Kết quả](../Reports/20261220_002741/TheoKeHoach/Smoke/TS_KHKT_DuyetPhienBanQuyTacGia/20261220_002741/TemplateReport/execution-results.json) |
| Xác nhận đề xuất hỗ trợ và chặn tạo trùng | 1/1 | [Kết quả](../Reports/20261220_003133/TheoKeHoach/Smoke/TS_KHKT_XacNhanDeXuatTroLyQa/20261220_003133/TemplateReport/execution-results.json) |
| Hiệu lực quyền tùy chỉnh và nhật ký | 1/1 | [Kết quả](../Reports/20261220_003415/TheoKeHoach/Smoke/TS_KHKT_HieuLucQuyenVaiTroQa/20261220_003415/TemplateReport/execution-results.json) |
| Công bố và đọc lại sơ đồ bãi | 1/1 | [Kết quả](../Reports/20261220_003746/TheoKeHoach/Smoke/TS_KHKT_CongBoSoDoBaiQa/20261220_003746/TemplateReport/execution-results.json) |
| Điều kiện kích hoạt bãi | 1/1 | [Kết quả](../Reports/20261220_003916/TheoKeHoach/Smoke/TS_KHKT_DieuKienKichHoatBaiQa/20261220_003916/TemplateReport/execution-results.json) |
| Phân ca trên desktop | 1/1 | [Kết quả](../Reports/20261220_005131/TheoKeHoach/Smoke/TS_KHKT_PhanCaDesktopVaLichQa/20261220_005131/TemplateReport/execution-results.json) |
| Trợ lý hỏi rõ khi yêu cầu thiếu thông tin | 1/1 | [Kết quả](../Reports/20261220_005255/TheoKeHoach/Smoke/TS_KHKT_TroLyHoiLamRo/20261220_005255/TemplateReport/execution-results.json) |
| Mở ca đúng điều kiện | 1/1 | [Kết quả](../Reports/20261220_005737/TheoKeHoach/Smoke/TS_KHKT_MoCaTheoDieuKienQa/20261220_005737/TemplateReport/execution-results.json) |
| Trợ lý tham chiếu tài liệu, dữ liệu từng khách và đề xuất hỗ trợ | 3/3 | [Kết quả](../Reports/20261220_010341/TheoKeHoach/Smoke/TS_KHKT_TroLyThamChieuTaiLieu/20261220_010341/TemplateReport/execution-results.json) |
| Xe vào khi hết chỗ, thanh toán vé và xe ra thuê bao | 3/3 | [Kết quả](../Reports/20261220_010621/TheoKeHoach/Smoke/TS_KHKT_TuChoiXeVaoKhiDay/20261220_010621/TemplateReport/execution-results.json) |
| Đối soát tiền đặt chỗ của lượt qua ngày | 1/1 | [Kết quả](../Reports/20261220_010946/TheoKeHoach/Smoke/TS_KHKT_DoiSoatDatChoXeRaQa/20261220_010946/TemplateReport/execution-results.json) |
| Mất thẻ thuê bao trong và ngoài bãi | 1/1 | [Kết quả](../Reports/20261220_011905/TheoKeHoach/Smoke/TS_KHKT_MatTheThueBaoQa/20261220_011905/TemplateReport/execution-results.json) |
| Hai xe tranh ô duy nhất và giữ lại ô sau khi nhả | 1/1 | [Kết quả](../Reports/20261220_012011/TheoKeHoach/Smoke/TS_KHKT_VeHetOTrongQa/20261220_012011/TemplateReport/execution-results.json) |
| Khoản trả trước trên WebUI desktop và hóa đơn xe ra | 1/1 | [Kết quả](../Reports/20261220_012719/TheoKeHoach/Smoke/TS_KHKT_TraTruocXeRaDesktopQa/20261220_012720/TemplateReport/execution-results.json) |
| Quyền xác nhận biển số, quyền ngoại lệ và nhật ký xe vào | 1/1 | [Kết quả](../Reports/20261220_013019/TheoKeHoach/Smoke/TS_KHKT_QuyenNgoaiLeBienSoQa/20261220_013019/TemplateReport/execution-results.json) |

**AC-21-04 còn thiếu minh chứng WebUI.** API đã kiểm tra hai vai trò QA ở cùng ca trực. Vai trò thiếu quyền bị từ chối. Vai trò có quyền tạo phiên và ghi sự kiện xe vào kèm người thực hiện, thời điểm và lý do. WebUI hiện gửi xác nhận định dạng trong luồng OCR. Mã của màn hình vận hành chưa có thao tác gửi yêu cầu bỏ qua đối chiếu biển số. Giữ tiêu chí ở trạng thái còn thiếu minh chứng trên ma trận.

Chạy riêng suite đặt chỗ qua ngày với profile `local-sepay` và suite đối soát desktop với `local-sepay-web`. Với profile desktop, cấu hình Vite `VITE_OIDC_REDIRECT_URI=http://127.0.0.1:5174/login` và `VITE_OIDC_POST_LOGOUT_REDIRECT_URI=http://127.0.0.1:5174/`. Khi dùng cổng 5174, đăng ký đúng URL callback và Web Origin cho client Keycloak ở môi trường local. SePay mô phỏng ghi nhận kết quả qua webhook thử.

Nguồn số liệu từng ca nằm tại `lastVerifiedEvidence` và `supportingVerifiedEvidence` trong [ma trận chấp nhận](../Include/traceability/acceptance-criteria.json).

## Xác minh WebUI cho AC-21-04

Nhánh WebUI dùng dịch vụ OCR local thật và một khung camera tổng hợp cho cả hai nhân viên. Katalon ghi nhận 4/4 bước Pass. Ma trận có 96/96 tiêu chí đủ minh chứng.

Hai nhân viên QA trong cùng ca và làn dùng cùng thẻ và khung ảnh tổng hợp qua OCR thật. Người thiếu quyền xác nhận định dạng bị từ chối và không tạo phiên. Người có quyền xác nhận thành công. Hệ thống lưu đúng một sự kiện với người thực hiện, thời điểm, lý do và ba ảnh. [Báo cáo Kết quả](../Reports/20261220_085502/TheoKeHoach/Smoke/TS_KHKT_XacNhanOcrTheoQuyenQa/20261220_085502/TemplateReport/execution-results.json)

### Chạy lại với ảnh xemay775.jpg

Lượt chạy dùng ảnh xemay775.jpg từ bộ dữ liệu local làm khung hình cho camera thử. Từng nhân viên phải nhận được biển số từ OCR trước khi chỉnh sửa và xác nhận. Katalon ghi nhận 4/4 bước Pass. [Báo cáo Kết quả](../Reports/20261220_090409/TheoKeHoach/Smoke/TS_KHKT_XacNhanOcrTheoQuyenQa/20261220_090409/TemplateReport/execution-results.json)

## Chạy tổng hợp 96 tiêu chí

Test Suite `TS_KHKT_96AC_TongHop` lấy danh sách từ ma trận 96 tiêu chí và chạy tuần tự 152 ca duy nhất, gồm 117 ca API và 35 ca WebUI.

Khởi động `tools/Start-QaSepay.ps1` cho backend loopback 8082. Chạy Vite trên `http://localhost:5173` với `VITE_API_BASE_URL=http://127.0.0.1:8082/vehicle-management/api` và `VITE_OIDC_REDIRECT_URI=http://localhost:5173/login`. Trong Studio, chọn profile `local-sepay` và chạy suite với Chrome.

Lượt 20261220_094421 có 152 kết quả test case và 1636 dòng kết quả theo bước. Bảng truy vết PDF trình bày 96 tiêu chí, trong đó 96 tiêu chí có đầy đủ kết quả thực thi cho mọi ca liên kết. [PDF tổng hợp](../Reports/20261220_094421/TheoKeHoach/Smoke/TS_KHKT_96AC_TongHop/20261220_094421/TemplateReport/TestCases.pdf) · [Dữ liệu lượt chạy](../Reports/20261220_094421/TheoKeHoach/Smoke/TS_KHKT_96AC_TongHop/20261220_094421/TemplateReport/execution-results.json)

Đã xác minh PDF theo ma trận trước khi dọn 370 PDF cũ được thay thế. Các liên kết minh chứng lịch sử trong tài liệu này trỏ về dữ liệu của lượt chạy gốc.
