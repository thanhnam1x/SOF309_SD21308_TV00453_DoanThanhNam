# Nhật ký AI: AI Code Review & Tối ưu hóa Mã nguồn Kiểm thử (Tuần 6 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Rà soát toàn bộ mã nguồn kiểm thử đã xây dựng từ Tuần 2 đến Tuần 5 (`controllers/`, `ui/pages/`, `ui/tests/`, `ui/utils/`, `ui/listeners/`, `testng.xml`, `.github/workflows/test.yml`).
- Phát hiện code trùng lặp, tối ưu hóa cấu trúc theo nguyên lý DRY (Don't Repeat Yourself) và đảm bảo chuẩn Page Object Model.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy review toàn bộ mã nguồn kiểm thử trong `src/test/java/com/poly/sof309/` của dự án Apollo Clinic. Chỉ ra các đoạn code bị lặp lại, các điểm cần tối ưu selector/wait hoặc cấu trúc và đề xuất refactor gọn gàng nhất mà không phá vỡ bất kỳ test case nào."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Điểm tốt:**
  - Tầng `ui/pages/` (`LoginPage`, `RegisterPage`, `ProfilePage`) tách biệt hoàn toàn locator và sử dụng `WebDriverWait` (không có `Thread.sleep()`).
  - Tầng `controllers/` (`AuthControllerTest`, `AppointmentControllerTest`) dùng DAO stub trong bộ nhớ nên chạy cực nhanh (~0.2s) và không phụ thuộc DB trên CI.
  - `TestListener` dùng `java.nio.file.Files.copy` lưu ảnh chụp lỗi vào `screenshots/` gọn nhẹ, không phụ thuộc thêm thư viện ngoài.
- **Điểm cần tối ưu:**
  - `LoginTest.java` và `CrudTest.java` đang tự khởi tạo `ChromeOptions` và `new ChromeDriver(options)` lặp lại giống hệt nhau, trong khi dự án đã có lớp dùng chung `DriverManager`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Đã refactor `LoginTest.java` và `CrudTest.java` gọi trực tiếp `DriverManager.initDriver()`, `DriverManager.getDriver()`, `DriverManager.quitDriver()` để loại bỏ hoàn toàn code khởi tạo WebDriver trùng lặp.
- Cập nhật trạng thái toàn bộ 13 ca kiểm thử trong `docs/TEST_CASES.md` từ `Pending` sang `Pass` sau khi xác minh thực thi.
- Chạy lại `mvn clean test -Dtest=*ControllerTest`: biên dịch sạch 11 file test và đạt **30/30 Pass (`BUILD SUCCESS`)**.
