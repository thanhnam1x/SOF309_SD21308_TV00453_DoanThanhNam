# DÀN Ý SLIDE THUYẾT TRÌNH BẢO VỆ ASSIGNMENT — SOF309 (7 SLIDES)

---

## Slide 1: Thông tin Sinh viên & Đề tài Web
- **Môn học:** SOF309 — Kiểm thử Nâng cao cùng AI
- **Sinh viên:** Đoàn Thanh Nam — MSSV: `TV00453` — Lớp: `SD21308`
- **Đề tài Web kiểm thử:** **Apollo Clinic** — Hệ thống Quản lý Phòng khám (Java 21, Servlet 4.0 / JSP, MySQL 8.x, HikariCP, Apache Tomcat 9.0.123)
- **GitHub Repo:** `https://github.com/thanhnam1x/SOF309_SD21308_TV00453_DoanThanhNam`

---

## Slide 2: Kiến trúc Kiểm thử Tổng thể
- **Unit Test (Y3):** JUnit 5 (`@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout`) + DAO Stubs trong bộ nhớ.
- **UI Automation (Y4 - P1):** Selenium WebDriver 4.20.0 + mô hình **Page Object Model (POM)** + `WebDriverWait` (không dùng `Thread.sleep()`).
- **TestNG Nâng cao (Y4 - P2):** `testng.xml`, phân nhóm `smoke` / `regression`, `dependsOnMethods`, `@DataProvider`, `DriverManager` (`ThreadLocal`) và `TestListener` (`ITestListener` tự động chụp ảnh lỗi vào `screenshots/`).
- **CI/CD (Y5):** GitHub Actions (`.github/workflows/test.yml`, JDK 21) tự động chạy test khi `push` / `pull_request` và upload `test-execution-results` Artifacts.

---

## Slide 3: Kế hoạch Kiểm thử & Ma trận Test Case (Y2)
- Áp dụng **Phân vùng tương đương** & **Phân tích giá trị biên** từ đặc tả thật (`docs/SPECIFICATIONS.md`):
  - `tenDangNhap`: biên dưới `2` (fail), `3` (pass), biên trên `50` (pass), `51` (fail).
  - `password`: biên `5` ký tự (fail), `6` ký tự (pass), không khớp `confirmPassword` (fail).
  - `soDienThoai`: 10 số đầu `03/05/07/08/09`; `email`: whitelist tên miền.
  - `ngaySinh`: không lớn hơn ngày hiện tại; `AppointmentService`: kiểm tra `khungGioId`, `benhNhanId`, `dichVuIds` rỗng/null.
- Tổng cộng: **13 Test Cases** chuẩn hóa trong `docs/TEST_CASES.md` — **100% Pass**.

---

## Slide 4: Kết quả chạy Unit Test & Parameterized Test (Y3)
- Các lớp kiểm thử: `AuthControllerTest` (23 cases), `AppointmentControllerTest` (5 cases), `SampleControllerTest` (2 cases).
- Lệnh thực thi: `mvn clean test -Dtest=*ControllerTest`
- **Kết quả:** `Tests run: 30, Failures: 0, Errors: 0, Skipped: 0` — **BUILD SUCCESS (100% Pass)**.
- *(Chèn ảnh chụp màn hình Terminal kết quả `BUILD SUCCESS`)*

---

## Slide 5: Kịch bản Automation UI Selenium & TestNG Data-Driven (Y4)
- **Page Objects (`ui/pages/`):** `LoginPage`, `RegisterPage`, `ProfilePage` (tách biệt hoàn toàn Locator & hành động).
- **Test Scripts (`ui/tests/`):**
  - JUnit 5: `LoginTest` (2 cases), `CrudTest` (1 case) → `3/3 Pass`.
  - TestNG (`testng.xml` + `ApolloTestNGSuite`): `@DataProvider` lặp 3 bộ tài khoản đăng nhập + phân nhóm `smoke` / `regression` + `dependsOnMethods` → `5/5 Pass`.
- **Chụp ảnh lỗi tự động:** `TestListener.onTestFailure()` lưu ảnh `.png` vào `screenshots/`.

---

## Slide 6: Kết quả CI/CD trên GitHub Actions (Y5)
- Workflow: `.github/workflows/test.yml` (JDK 21, `mvn clean test -Dtest=*ControllerTest`).
- Tab **Actions** hiển thị **dấu tích xanh (Success)** cho commit `done tuan 5` và các lần chạy thủ công.
- **Artifacts:** Đóng gói tự động `test-execution-results` (`target/surefire-reports/` & `screenshots/`).
- *(Chèn ảnh chụp tab GitHub Actions màu xanh đã chụp ở Tuần 5)*

---

## Slide 7: Minh chứng & Trải nghiệm làm việc với AI (Y6)
- Hoàn thiện đủ **6/6 file nhật ký AI** trong `docs/ai-logs/`:
  1. `01_test_design_ai.md` — Thiết kế Test Plan & Test Case từ mã nguồn thật.
  2. `02_junit_script_ai.md` — Sinh Unit Test JUnit 5 + DAO Stubs.
  3. `03_selenium_pom_ai.md` — Xây dựng Page Object Model & `WebDriverWait`.
  4. `04_debug_logs_ai.md` — Debug `TimeoutException` khi chạy Chrome thật.
  5. `05_github_actions_ai.md` — Cấu hình GitHub Actions JDK 21 & Artifacts.
  6. `06_code_review_ai.md` — Refactor `LoginTest` & `CrudTest` dùng chung `DriverManager`.

---

## Gợi ý trả lời 3 câu hỏi vấn đáp (Tuần 7)
1. **Cách phân tích giá trị biên trong Test Case:** Dựa trực tiếp vào điều kiện trong `AuthService.java` (`isLengthBetween(tenDangNhap, 3, 50)`, `password.length() < 6`) để chọn các giá trị sát biên không hợp lệ (`2`, `51`, `5`) và hợp lệ (`3`, `50`, `6`) đưa vào `@CsvSource`.
2. **Cấu trúc Page Object Model & cách tổ chức Locator:** Toàn bộ `By` locator và thao tác DOM (`WebDriverWait`) nằm trong `ui/pages/` (`LoginPage`, `RegisterPage`, `ProfilePage`); các class trong `ui/tests/` chỉ gọi phương thức nghiệp vụ (`login()`, `register()`) và assert kết quả, giúp dễ bảo trì khi UI đổi.
3. **Điểm AI làm sai mà bạn đã tự tay chỉnh sửa:**
   - Ở Tuần 3, `sendKeys("2000-01-01")` vào `<input type="date">` bị lỗi định dạng theo locale Chrome → sửa dùng `JavascriptExecutor` trong `RegisterPage.java`.
   - Kịch bản nhập sai `confirmPassword` bị `setCustomValidity` trong `apollo-ui.js` chặn ở client nên không hiện `.alert.alert-danger` từ server → sửa kịch bản kiểm tra SĐT sai (`0112345678`) để test đúng server-side validation.
   - Đồng bộ lại các giá trị biên từ template (username 5–20, pass >= 8) về đúng code thật của `apollo_clinic` (username 3–50, pass >= 6).
