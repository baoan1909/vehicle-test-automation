# Kế hoạch step theo UC

Mỗi `UCxx.json` là map `{ "TC_ID": [{ "number": 1, "details": "...", "expected": "..." }] }`.
Đây là mô tả kế hoạch, không chứa kết quả và không thay thế Script thực thi.
Giữ số step liên tục, khớp `qa.StepTrace.start` / `passed` trong Script.
Kết quả chỉ được ghi khi chạy; xem `docs/STEP_RESULTS.md` ở thư mục gốc project.
