# Nhật ký AI: Thiết kế Test Plan & Test Case cho Apollo Clinic (Tuần 1 - Y2)

## 1. Ngữ cảnh & Mục tiêu
- Đồng bộ tài liệu đặc tả nghiệp vụ (`SPECIFICATIONS.md`), kế hoạch kiểm thử (`TEST_PLAN.md`) và bộ kịch bản kiểm thử (`TEST_CASES.md`) theo đúng mã nguồn thực tế của dự án **Apollo Clinic** (`AuthService`, `ValidationUtil`, `AppointmentService`).
- Áp dụng kỹ thuật **Phân vùng tương đương (Equivalence Partitioning)** và **Phân tích giá trị biên (Boundary Value Analysis)**.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn là QA Lead. Dựa trên các quy tắc validation thực tế trong `AuthService.java`, `ValidationUtil.java` và `AppointmentService.java` của dự án Apollo Clinic, hãy cập nhật `docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md` và `docs/TEST_CASES.md` với đầy đủ các ca kiểm thử Positive/Negative theo kỹ thuật Phân vùng tương đương và Phân tích giá trị biên."

## 3. Kết quả do AI sinh ra (Raw Output)
- AI đã trích xuất đúng các ràng buộc từ mã nguồn:
  - `tenDangNhap`: 3–50 ký tự.
  - `password`: tối thiểu 6 ký tự.
  - `soDienThoai`: 10 chữ số đầu `03, 05, 07, 08, 09`.
  - `email`: whitelist tên miền (`gmail.com`, `outlook.com`, `fpt.edu.vn`, `apolloclinic.vn`...).
  - `ngaySinh`: `yyyy-MM-dd`, không lớn hơn ngày hiện tại.
  - `gioiTinh`: `NAM`, `NU`, `KHAC`, `KHONG_TIET_LO`.
  - `AppointmentService`: kiểm tra `khungGioId`, `benhNhanId`, `dichVuIds` không null/rỗng.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Soát lại thông số biên trong template cũ của môn (template ghi username 5–20, password >= 8) và sửa lại cho khớp 100% với code thật của `apollo_clinic` (username 3–50, password >= 6) để tránh Unit Test bị lệch so với logic thực tế.
