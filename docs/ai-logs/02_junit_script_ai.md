# Nhật ký AI: Viết Unit Test JUnit 5 nâng cao (Tuần 2 - Y3)

## 1. Ngữ cảnh & Mục tiêu
- Viết Unit Test bằng JUnit 5 cho các luồng nghiệp vụ của **Apollo Clinic** (`AuthService`, `ValidationUtil`, `AppointmentService`) đặt tại `src/test/java/com/poly/sof309/controllers/`.
- Áp dụng 3 kỹ thuật bắt buộc của Tuần 2: `@ParameterizedTest` + `@CsvSource`, `assertThrows()`, và `@Timeout`.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên mã nguồn `AuthService.java`, `ValidationUtil.java` và `AppointmentService.java` của dự án Apollo Clinic, hãy viết `AuthControllerTest.java` và `AppointmentControllerTest.java` dùng JUnit 5 với `@ParameterizedTest` + `@CsvSource` cho kiểm thử giá trị biên, `assertThrows()` cho Exception Testing và `@Timeout` để kiểm soát thời gian thực thi, không phụ thuộc kết nối DB thật."

## 3. Kết quả do AI sinh ra (Raw Output)
- Tạo `AuthControllerTest.java` (18 ca kiểm thử qua `@Test` và `@ParameterizedTest`) dùng DAO stub trong bộ nhớ (`StubTaiKhoanDAO`, `StubBenhNhanDAO`, `StubBacSiDAO`, `StubModule1SystemDAO`).
- Tạo `AppointmentControllerTest.java` (5 ca kiểm thử) kiểm tra các điều kiện biên đầu vào của `AppointmentService`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Điều chỉnh `pom.xml` để bổ sung `junit-jupiter:5.10.2` và `maven-surefire-plugin:3.2.5` giúp `mvn test -Dtest=*ControllerTest` chạy được toàn bộ test JUnit 5.
- Kiểm tra lại từng chuỗi thông báo lỗi mong đợi trong `@CsvSource` khớp 100% với thông báo tiếng Việt trả về trong `AuthService.java` và `AppointmentService.java`.
