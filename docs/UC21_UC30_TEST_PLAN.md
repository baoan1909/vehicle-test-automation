# Kế hoạch automation UC21–UC30

Bổ sung 195 test case Katalon gốc: 167 API/luồng nghiệp vụ và 28 WebUI. Mỗi UC có một JSON, thư mục Test Cases/Scripts và suite All/API/WebUI riêng; có thêm 4 suite tổng. Bộ UC01–UC20 giữ nguyên mã TC và JSON.

## Cơ sở yêu cầu

UC21–UC28 theo phần Đặc tả use case trong `C:\DiskD\VehicleManagement\docs\24810046_VoVanTu_24810022_DoBaoAn_KhaoSatVaMoHinhHoaYeuCau.docx` (các block bảng trong bản trích xuất: 152, 154, …, 166). UC29 quản lý/cấu hình phí sàn và UC30 xóa account được bổ sung theo yêu cầu người dùng, đối chiếu controller, use case, guard, policy và UI; không gán nhầm hai UC này cho tài liệu Word gốc chỉ có 28 UC. Tài liệu được đọc như dữ liệu yêu cầu.

Các trường `basis`, `sourceRefs`, `preconditions`, `testSteps`, `expectedResults`, `category`, `priority` của từng TC thể hiện nguồn và mục tiêu. Expected dựa trên hợp đồng nghiệp vụ/code có chủ đích; lỗi thực tế không tự được đổi thành kết quả đúng.

## Phân loại

| UC | Thư mục | API/nghiệp vụ | UI | Tổng |
| --- | --- | ---: | ---: | ---: |
| UC21 | `UC21_QuanLyTheXe` | 20 | 3 | 23 |
| UC22 | `UC22_XuLyMatThe` | 15 | 3 | 18 |
| UC23 | `UC23_ThanhToanPhiDichVu` | 14 | 2 | 16 |
| UC24 | `UC24_TraCuuHoaDonVaLichSuThanhToan` | 17 | 3 | 20 |
| UC25 | `UC25_XemBaoCaoThongKe` | 13 | 3 | 16 |
| UC26 | `UC26_GuiVaTheoDoiYeuCauHoTro` | 18 | 3 | 21 |
| UC27 | `UC27_TiepNhanVaXuLyYeuCauHoTro` | 14 | 3 | 17 |
| UC28 | `UC28_HoiDapVaTraCuuVoiTroLyAI` | 17 | 2 | 19 |
| UC29 | `UC29_QuanLyVaCauHinhPhiSan` | 21 | 3 | 24 |
| UC30 | `UC30_XoaTaiKhoan` | 18 | 3 | 21 |

| UC | Luồng và điều kiện chính | Giới hạn cần đọc cùng kết quả |
| --- | --- | --- |
| UC21 | Cấp từng thẻ/lô, duy nhất mã/UID, khóa/mở khóa/ngưng, validation và role/scope | PUT trực tiếp định danh bị policy chặn 400; không dùng PUT để giả lập sửa UID. Thẻ QA được RETIRED sau test. |
| UC22 | Danh sách/preview/phiếu, validation, phân quyền; báo mất rồi hủy nhầm trên fixture thẻ vật lý QA | Luồng báo mất cần `qaLostCardSubscriptionId` riêng. Chưa có thẻ/phiên hợp lệ thì BLOCKED; không báo mất thẻ của dữ liệu người dùng. Thay thẻ và thanh toán phí mất thẻ chưa được chứng minh end-to-end. |
| UC23 | Vai trò ghi/đọc payment, tiền sai, hóa đơn hủy, ghi CASH QA và chặn trả hai lần, trang VNPay return | CASH chỉ là bút toán giả lập local, cần phí sàn hiệu lực. Không gọi chuyển tiền thật; chưa xác nhận callback ngân hàng end-to-end. |
| UC24 | Hóa đơn own/all, IDOR, lọc trạng thái/ngày/từ khóa, phân trang quản lý, tạo–đọc–hủy invoice QA | Dùng hai khách hàng khác nhau để kiểm tra quyền đọc hóa đơn test; không hủy hóa đơn nghiệp vụ có sẵn. |
| UC25 | Scope SYS/partner/manager, từ chối customer/employee, range ngày, số liệu tương lai zero và metric không âm | Kiểm tra contract/scope cơ bản, chưa đối soát toàn bộ sổ cái doanh thu hoặc tải lớn. |
| UC26 | Tạo/sửa/theo dõi/đóng/mở lại yêu cầu own, chặn IDOR, validation guest/capability | Chỉ tạo ticket QA; guest intake cần CAPTCHA/idempotency theo cấu hình. Không tự vượt CAPTCHA. |
| UC27 | Claim/assign đúng handler, phản hồi đầu chuyển IN_PROGRESS, resolve có ghi chú, close và trạng thái cuối | Endpoint legacy start-progress bị chặn 409. Dọn ticket bằng đúng luồng API, chỉ với title QA. |
| UC28 | Quyền AI, contract/giới hạn đầu vào/citations, hai câu hỏi guest và một câu hỏi có đăng nhập, trạng thái terminal, không lộ credentials | Tối đa 3 yêu cầu AI sống mỗi process. Đây là smoke contract/privacy, không phải đánh giá toàn bộ chất lượng AI, prompt injection hay tải. Provider/CAPTCHA/rate limit thiếu thì BLOCKED. |
| UC29 | Scope cấu hình, validation rate/cap/version, draft/archive, unique code, phiên bản tương lai và optimistic locking | Chỉ tạo phí QA DRAFT hoặc hiệu lực năm 2099, không thay phí hiện hành. Update cap cùng giá trị giữ nguyên business cap, version/audit tăng hợp lệ. Cleanup deactivate/archive. |
| UC30 | Impact/current, quyền xem audit/lý do truy cập, UI xem tác động và quay lại; request trùng/hủy trên disposable riêng | Không tạo yêu cầu xóa có hiệu lực trên 5 account đã cung cấp; riêng SYS chỉ gửi POST kiểm tra từ chối sau khi guard xác nhận impact-self 403. Happy path cần role QA .invalid + ID ghim + opt-in; hủy trong finally trước purge. Chưa kiểm chứng purge không đảo ngược. |

## Cấu trúc và cách chạy

```text
Include/data/UC21_*.json … UC30_*.json
Test Cases/UseCases/UCxx_TenUC/API|WebUI/
Scripts/UseCases/UCxx_TenUC/API|WebUI/TC_.../Script....groovy
Test Suites/UC21_UC30/TS_UC21_UC30_All|API|WebUI|Smoke
Test Suites/UC21_UC30/UCxx_TenUC/TS_UCxx_All|API|WebUI
Keywords/qa/LastUseCaseData.groovy       # dữ liệu/phạm vi kiểm thử
Keywords/qa/LastUseCaseScenarios.groovy  # các workflow UC21–UC30
Keywords/qa/LastFixtures.groovy          # cleanup tài nguyên QA cuối bộ
```

Đường gọi: suite `.ts` → metadata `.tc` → `Scripts/...groovy` → `qa.Automation.runCase(id)` → JSON đúng UC → API hoặc `LastUseCaseScenarios` hoặc `UiScenarios` → `TemplateReportListener` xuất kết quả. Vì TC gọi keyword dùng chung, tab Manual có thể chỉ hiện một dòng; chi tiết luồng nằm trong Script/keyword và các trường testSteps của JSON. Test không cần ghi lại từng nút bằng Recorder khi selector đã xác định và kiểm tra với UI thật.

Quy ước `TC_UC29_API_001_DocCauHinh`: TC = Test Case, UC29 = use case 29, API/UI = kênh, 001 = thứ tự trong kênh của UC, phần cuối = mục tiêu không dấu. `API` gồm request độc lập và workflow nhiều request. Category phân biệt quyền, validation, happy path, trạng thái và dữ liệu; priority P1/P2.

Trong Katalon 11.7.0: đóng/mở lại project hoặc Refresh, chọn profile `local`, chạy `Test Suites/UC21_UC30/TS_UC21_UC30_Smoke` trước, sau đó suite của UC hoặc suite tổng. Chạy tuần tự. UI mở một Chrome riêng và đóng trong finally, giới hạn tối đa 10 tab. FE được kiểm tra trước test; chỉ khởi động lại/thử một lần khi thực sự mất kết nối, giữ bằng chứng lần lỗi đầu. Assertion sai khi FE khỏe không được retry tự động.

SDK ngoài Studio:

```powershell
.\tools\Run-UseCaseTests.ps1 -FromUC 21 -ToUC 30
.\tools\Run-UseCaseTests.ps1 -FromUC 21 -ToUC 30 -Channel API
.\tools\Run-UseCaseTests.ps1 -FromUC 29 -ToUC 29
```

SDK chạy cùng Groovy keywords trên HTTP/Selenium thật; được ghi rõ là chạy ngoài Studio TestSuiteExecutor. `Reports/KeywordSDK/<timestamp>_UC21_UC30_ALL/plan.json` có hash source và danh sách TC; `execution.json` giữ kết quả và các attempt. Kết quả BLOCKED không tính là Pass.

## Báo cáo theo layout hiện có

Giữ nguyên engine `TemplateReport`: PDF landscape A4, Arial tiếng Việt; Test Case ID/Description, thông tin người tạo/kiểm tra, QA Tester's Log, Prerequisites/Test Data và bảng Step/Details/Expected/Actual/Status. Mỗi TC là một phiếu. Workflow nhiều bước dùng một dòng scenario tổng hợp; Actual là kết quả TC thật, không dựng kết quả riêng từng action chưa đo.

- `Reports/Latest_UC21_UC30.pdf` và `.csv`: bộ 10 UC cuối tại lần kiểm chứng được bàn giao.
- `Reports/Latest_TemplateReport.pdf` và `.csv`: suite chạy gần nhất.
- `Reports/Latest_ByUseCase/UC21/…UC30/`: mỗi UC có PDF/CSV, manifest và card CSV riêng.
- PDF rút gọn Test Data trên 600 ký tự với thông báo; CSV/JSON TC giữ dữ liệu đầy đủ. CSV giữ 15 cột logic; CSV không giữ màu, merge cell hay độ rộng cột như XLSX/PDF. PDF là bản giữ bố cục biểu mẫu.
- Nút Export PDF mặc định của Katalon vẫn dùng template mặc định; xem file do listener của dự án xuất để có layout yêu cầu.

## Credentials, fixture và cleanup

Không đưa username/password/token vào JSON public, nguồn Git hoặc báo cáo. Dùng `.local/accounts.json` đã ignore. Tài nguyên ghi có tiền tố QA và được track vào kết quả; dọn bằng API trong finally. Thẻ/invoice/ticket/phí có lịch sử audit nên ngưng/hủy/đóng/archive, không xóa thẳng database. `cleanupFailures` khác rỗng làm TC không đạt.

UC22 cần fixture subscription QA có thẻ vật lý, đã trả phí và xác minh quyền sở hữu; chưa đủ thì dừng trước mutation. UC30 chỉ chạy mutation khi thêm các khóa sau vào config hiện có, kèm credentials riêng trong `.local/accounts.json`:

```json
{
  "qaDisposableDeletionRole": "qa_disposable",
  "qaDisposableDeletionAccountId": "UUID-account-QA-rieng",
  "qaDisposableDeletionAllowed": true
}
```

Role disposable không được là customer/employee/parking_manager/partner_admin/system_admin đã cấp; username phải bắt đầu qa và kết thúc .invalid; ID đăng nhập phải khớp UUID ghim. Account không được có tổ chức, phiên xe hoặc nghĩa vụ còn lại. Sau request, finally hủy và xác minh CANCELLED; checkpoint ở `.local/uc21-30-deletion-restore.json`. Không có cấu hình này là BLOCKED có chủ đích, không dùng account thật thay thế.
