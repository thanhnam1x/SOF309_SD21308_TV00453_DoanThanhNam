# Nhật ký AI: Xây dựng Selenium Page Object Model (Tuần 3 - Y4 Phần 1)

## 1. Ngữ cảnh & Mục tiêu
- Áp dụng mô hình **Page Object Model (POM)** để tách biệt hoàn toàn lớp quản lý Locator (`ui/pages/`) và lớp kịch bản kiểm thử (`ui/tests/`).
- Sử dụng `WebDriverWait` + `ExpectedConditions` (tuyệt đối không dùng `Thread.sleep()`) cho ứng dụng **Apollo Clinic** chạy trên Tomcat (`http://localhost:8080/apollo_clinic/`).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên mã nguồn `login.jsp`, `register.jsp`, `profile.jsp` của dự án Apollo Clinic, hãy tạo các Page Object (`LoginPage.java`, `RegisterPage.java`, `ProfilePage.java`) sử dụng `WebDriverWait` và viết test UI (`LoginTest.java`, `CrudTest.java`) tuân thủ chuẩn Page Object Model."

## 3. Kết quả do AI sinh ra (Raw Output)
- Tạo 3 Page Class trong `src/test/java/com/poly/sof309/ui/pages/`: `LoginPage.java`, `RegisterPage.java`, `ProfilePage.java`.
- Tạo 2 Test Class trong `src/test/java/com/poly/sof309/ui/tests/`: `LoginTest.java` (2 ca kiểm thử) và `CrudTest.java` (1 ca kiểm thử).

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Xử lý `<input type="date">` trong `RegisterPage.java`:** Khi chạy thật trên Chrome, `sendKeys("2000-01-01")` bị phụ thuộc định dạng ngày theo locale trình duyệt khiến HTML5 `required` chặn submit. Đã sửa sang gán giá trị qua `JavascriptExecutor` (`arguments[0].value = arguments[1]`) để ổn định trên mọi môi trường.
- **Điều chỉnh kịch bản trong `CrudTest.java`:** Phát hiện `apollo-ui.js` có `setCustomValidity('Mật khẩu xác nhận chưa khớp')` chặn submit ngay ở client khi `confirmPassword != password`, nên đã cập nhật ca kiểm thử sang nhập SĐT sai (`0112345678`) với mật khẩu khớp để xác minh đúng thông báo lỗi `.alert.alert-danger` trả về từ `RegisterServlet`.
- Kết quả chạy thực tế `mvn -o test "-Dtest=LoginTest,CrudTest"`: **3/3 Pass (0 Failure, 0 Error)**.
