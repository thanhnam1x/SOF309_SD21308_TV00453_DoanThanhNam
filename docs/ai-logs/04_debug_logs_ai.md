# Nhật ký AI: Debug lỗi Selenium & Automation Test cùng AI (Tuần 5 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Phân tích và xử lý các lỗi phát sinh thực tế trong quá trình chạy Selenium UI Test (`CrudTest.java`, `RegisterPage.java`) trên trình duyệt Chrome với ứng dụng **Apollo Clinic**.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Khi chạy `CrudTest.testRegisterMismatchedPasswordShowsError` trên Chrome, hệ thống báo lỗi `org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element located by By.cssSelector: .alert.alert-danger`. Hãy phân tích nguyên nhân từ `register.jsp`, `RegisterServlet.java`, `apollo-ui.js` và đề xuất cách sửa."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Nguyên nhân 1 (`<input type="date">` trong `register.jsp`):** Hàm `sendKeys("2000-01-01")` trên Chrome bị phụ thuộc định dạng ngày theo locale của hệ điều hành khiến trường `ngaySinh` (`required`) không hợp lệ và trình duyệt chặn submit form.
- **Nguyên nhân 2 (`setCustomValidity` trong `apollo-ui.js`):** Đoạn JS kiểm tra `confirmPassword !== password` gọi `confirmInput.setCustomValidity('Mật khẩu xác nhận chưa khớp')`, khiến HTML5 chặn form gửi `POST /auth/register` lên server, nên `<div class="alert alert-danger">` từ JSP không bao giờ được render.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Cập nhật `RegisterPage.java` dùng `JavascriptExecutor` (`arguments[0].value = arguments[1]`) để gán giá trị chuẩn `yyyy-MM-dd` cho `#ngaySinh`.
- Cập nhật `CrudTest.java` (và `ApolloTestNGSuite.java`) sang kịch bản nhập mật khẩu khớp (`123456`) nhưng SĐT sai (`0112345678`) để form gửi được lên `RegisterServlet` và kiểm chứng đúng thông báo lỗi server-side.
- Kết quả sau khi sửa: `CrudTest` và `ApolloTestNGSuite` đều **Pass 100%**.
