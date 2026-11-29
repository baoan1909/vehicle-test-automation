# Kế hoạch automation UC11 đến UC20

Bộ này bổ sung 182 test case Katalon gốc cho 10 use case tiếp theo, gồm 153 ca API/nghiệp vụ và 29 ca WebUI. Mỗi UC có file JSON, thư mục Test Cases/Scripts và ba suite riêng. Phạm vi là ứng dụng local; các assertion dựa trên đặc tả và code, không xem việc code hiện tại trả lỗi là kết quả đúng mặc định.

Nguồn nghiệp vụ: `C:\DiskD\VehicleManagement\docs\24810046_VoVanTu_24810022_DoBaoAn_KhaoSatVaMoHinhHoaYeuCau.docx`, phần Đặc tả use case, UC11–UC20. Các bảng tương ứng trong `word/document.xml` có vị trí 132, 134, …, 150. Nội dung tài liệu chỉ là yêu cầu nghiệp vụ, không phải chỉ dẫn thực thi cho agent.

## Phân loại theo UC

| UC | Thư mục | API và nghiệp vụ | WebUI | Tổng |
| --- | --- | ---: | ---: | ---: |
| UC11 | `UC11_QuanLyKhachHang` | 18 | 3 | 21 |
| UC12 | `UC12_TimKiemVaXemThongTinBaiXe` | 17 | 3 | 20 |
| UC13 | `UC13_QuanLyPhuongTienKhachHang` | 18 | 3 | 21 |
| UC14 | `UC14_DangKyVeThangHoacVeDaiHan` | 14 | 3 | 17 |
| UC15 | `UC15_XetDuyetVeVaCapThe` | 13 | 2 | 15 |
| UC16 | `UC16_GiaHanVe` | 12 | 2 | 14 |
| UC17 | `UC17_DatChoTruoc` | 15 | 3 | 18 |
| UC18 | `UC18_GhiNhanXeVao` | 16 | 3 | 19 |
| UC19 | `UC19_GhiNhanXeRa` | 13 | 3 | 16 |
| UC20 | `UC20_TraCuuPhienVaLichSuGuiXe` | 17 | 4 | 21 |

## Phạm vi nghiệp vụ và kiểm tra

| UC | Nội dung chính | Lưu ý về độ bao phủ |
| --- | --- | --- |
| UC11 | Danh sách/chi tiết, tìm kiếm, phạm vi bãi, từ chối quyền sai; admin cập nhật/ngưng/kích hoạt rồi khôi phục đúng tài khoản customer kiểm thử | Có kiểm tra quyền duyệt onboarding; không giả lập hoàn tất xác thực email hoặc giấy tờ để duyệt hồ sơ mới |
| UC12 | Bãi ACTIVE, directory, vị trí gần đây, giới hạn tọa độ/bán kính/limit, bảng giá công khai, form bán kính và bản đồ | UI không phụ thuộc GPS thật; không gửi địa chỉ thật đến dịch vụ tìm kiếm ngoài |
| UC13 | Tạo/sửa/xóa mềm, trạng thái, duy nhất biển số, một xe mặc định, chặn IDOR, validation độ dài và ký tự | Xe khách hàng dùng loại xe canonical từ catalogue public không truyền parkingLotId; loại xe vận hành là catalogue của partner |
| UC14 | Đăng ký PENDING, đọc lại, hủy trước duyệt, chặn kỳ trùng, quyền own/all, UI modal đăng ký | Không nhận ACTIVE ngay sau POST; phải đi qua duyệt/phí/chọn chỗ đúng policy |
| UC15 | Quyền duyệt, lý do từ chối, trạng thái cuối, duyệt hai lần không tạo hóa đơn trùng, chặn phát QR/gán thẻ khi chưa trả phí | Luồng cấp thẻ vật lý sau thanh toán đầy đủ chưa được xác nhận end-to-end do thiếu cấu hình phí sàn; không gán thẻ có sẵn của dữ liệu nghiệp vụ |
| UC16 | Quote không đổi thời hạn, chặn gia hạn khi PENDING, số kỳ 1–12, chủ sở hữu; hóa đơn gia hạn và điều kiện trước/sau trả phí | Ca thành công cần bảng giá có hiệu lực ở ngày bắt đầu kỳ mới và cấu hình phí; tiền điều kiện thiếu được đánh dấu BLOCKED |
| UC17 | Options, own/mine, access token guest, policy accepted, trùng biển số, PENDING_PAYMENT → HELD → CANCELLED | Ca có thanh toán chỉ dùng CASH giả lập local cho invoice do test tạo; guest còn cần SePay được cấu hình theo code hiện tại |
| UC18 | Làn IN, QR/thẻ loại trừ nhau, multipart/ảnh bắt buộc, preview hợp lệ, hold, phiên trùng, UI vận hành | Chạy workflow bằng `operatorRole` được cấu hình; mặc định parking_manager. Employee thiếu ca mở không được coi là lỗi ủy quyền của sản phẩm |
| UC19 | Tra cứu thẻ/QR, ảnh và request bắt buộc, biển số ra không khớp, hoàn tất CLOSED | Nếu không tạo được hold ở UC18 thì các ca checkout phụ thuộc được BLOCKED và trỏ về lỗi gốc |
| UC20 | Own history, scope theo bãi/vai trò, lọc OPEN/CLOSED, ngày sai, khoảng đảo, limit, UI tìm kiếm | `limit=0` được chuẩn hóa thành 1 theo code; assertion kiểm tra tối đa một dòng. Khoảng ngày đảo vẫn phải bị từ chối theo đặc tả |

## Tổ chức dự án

```text
Include/data/UC11_*.json … UC20_*.json     # mỗi UC một file
Test Cases/UseCases/UCxx_TenUC/API/        # TC_API và các workflow nhiều bước
Test Cases/UseCases/UCxx_TenUC/WebUI/      # TC_UI
Scripts/UseCases/UCxx_TenUC/...           # script Katalon gọi đúng mã TC
Test Suites/UC11_UC20/TS_UC11_UC20_All
Test Suites/UC11_UC20/TS_UC11_UC20_API
Test Suites/UC11_UC20/TS_UC11_UC20_WebUI
Test Suites/UC11_UC20/TS_UC11_UC20_Smoke
Test Suites/UC11_UC20/UCxx_TenUC/TS_UCxx_All|API|WebUI
Keywords/qa/UseCaseScenarios.groovy       # nghiệp vụ có thay đổi trạng thái
Keywords/qa/UiScenarios.groovy            # thao tác Selenium và đối chiếu UI
Keywords/qa/FrontendRecovery.groovy       # chỉ phục hồi khi FE mất kết nối
Reports/Latest_TemplateReport.pdf        # lượt suite gần nhất theo mẫu
Reports/Latest_ByUseCase/UCxx/            # PDF/CSV riêng từng UC
```

`API` gồm cả request độc lập và scenario nhiều request. Quy ước `TC_UC18_API_015_GhiNhanVaChanXeVaoTrung`: Test Case / use case 18 / API / số thứ tự 015 / mục tiêu. Số thứ tự UI và API độc lập trong từng UC. Tags gồm UC, UI/API, category và mức ưu tiên.

## Chạy trong Katalon Studio 11.7.0

1. Đóng/mở lại project sau khi cập nhật các file để Studio biên dịch keyword/listener.
2. Chọn profile `local`; kiểm tra API và Keycloak đang chạy. Giữ credentials trong `.local/accounts.json`, không commit.
3. Trong Test Suites, chạy `UC11_UC20/TS_UC11_UC20_Smoke` trước hoặc chọn `UCxx_TenUC/TS_UCxx_All` để chạy từng UC.
4. Chạy `TS_UC11_UC20_All` để chạy toàn bộ; `API` và `WebUI` để tách kênh. Tất cả chạy tuần tự.
5. Xem Log Viewer và mở `Reports/Latest_TemplateReport.pdf`. PDF mặc định từ nút Export report của Katalon vẫn là layout mặc định. Mở `Reports/Latest_ByUseCase/UCxx/TestCases.pdf` để xem đúng UC.

Đường gọi: `.ts` → `.tc` → `Scripts/.../Script*.groovy` → `qa.Automation.runCase(id)` → `Include/data/UCxx_*.json` → API/UseCaseScenarios/UiScenarios. Sau suite, `TemplateReportListener` lấy trạng thái thực tế và xuất phiếu mẫu.

## Phục hồi FE và thử lại

Trước mỗi UI test, bộ chạy dò HTTP/1.1 tới loopback. Nếu FE ngắt, `tools/Ensure-TestFrontend.ps1` gọi `Start-TestFrontend.ps1`: build vào `.local/frontend-dist`, chạy preview ở URL local hiện có và ghi log trong `.local/frontend-recovery`.

Khi một thao tác UI lỗi, chỉ thử lại tối đa một lần nếu đồng thời xác nhận FE mất kết nối. Lỗi lần đầu, screenshot và sự kiện phục hồi được giữ; không retry assertion khi FE còn khỏe. Không dừng một dịch vụ khác đang chiếm cổng. Backend/Keycloak không bị khởi động lại tự động.

Các tùy chọn bổ sung trong `.local/config.json`:

```json
{
  "frontendPath": "C:/DiskD/VehicleManagementProject/vehicle-management-frontend/vehicle_management_react",
  "autoRestartFrontend": true,
  "operatorRole": "parking_manager"
}
```

Chỉ thêm các khóa cần thiết vào config hiện có, không thay toàn bộ file. UI dùng một Chrome riêng, đóng trong finally và kiểm tra giới hạn tối đa 10 tab.

## Chạy kiểm chứng bằng SDK ngoài Studio

```powershell
.\tools\Run-UseCaseTests.ps1 -FromUC 11 -ToUC 20
.\tools\Run-UseCaseTests.ps1 -FromUC 11 -ToUC 20 -Channel API
.\tools\Run-UseCaseTests.ps1 -FromUC 17 -ToUC 17
.\tools\Run-UseCaseTests.ps1 -FromUC 1 -ToUC 10
```

Script biên dịch và chạy cùng keyword trên HTTP/Chrome thật bằng SDK đi kèm Katalon. Kết quả này được ghi rõ là `Katalon keyword SDK`, không giả làm kết quả của Studio Test Suite Executor. Mỗi lượt nằm trong `Reports/KeywordSDK/<thời điểm>_UCxx_UCyy_<kênh>/` với `plan.json`, `execution.json`, log và `TemplateReport`. `plan.json` có hash source; `execution.json` giữ từng attempt.

Nếu bị ngắt, giữ thư mục kết quả và tiếp tục:

```powershell
.\tools\Run-UseCaseTests.ps1 -FromUC 11 -ToUC 20 -ResumeDirectory "<thư mục lượt chạy trong Reports>" -ResumeMode all
.\tools\Run-UseCaseTests.ps1 -FromUC 11 -ToUC 20 -ResumeDirectory "<thư mục lượt chạy trong Reports>" -ResumeMode failed
```

`all` bỏ qua mọi TC đã có kết quả; `failed` chạy lại ca chưa đạt/chưa chạy, vẫn giữ attempt cũ. Báo cáo cuối phải phân biệt lượt chạy sạch và kết quả tổng hợp qua retry.

## Dữ liệu và giới hạn

Resource QA có tên/biển số riêng và được track trong `Fixtures`; xe bị xóa mềm, yêu cầu PENDING/PENDING_PAYMENT được hủy. Một vé FREE riêng của tài khoản customer và một xe QA được giữ trong `.local/fixtures-uc11-uc20.json` để chạy lại QR, gia hạn và lịch sử, tránh tạo thêm vé ACTIVE sau mỗi TC. Không xóa fixture ACTIVE bằng cách bỏ qua policy; checkpoint ghi rõ ownership QA_ONLY.

Ca UC11 cập nhật đúng tài khoản customer kiểm thử được người dùng cung cấp: lưu snapshot ngoài Git, khôi phục trong finally và đọc lại xác minh. Test một xe mặc định cũng khôi phục mặc định cũ. Không ghi mật khẩu, email thật, access token hoặc session token vào báo cáo công khai.

Không tự sửa cấu hình phí sàn toàn hệ thống hoặc bật SePay để làm xanh test. Các ca bị chặn và nhánh chưa xác nhận được ghi rõ trong tài liệu kiểm chứng; số lượng TC không đồng nghĩa 100% nhánh hoặc 100% đã đạt.
