# Nhật ký AI: Cấu hình GitHub Actions CI/CD (Tuần 5 - Y5)

## 1. Ngữ cảnh & Mục tiêu
- Tự động hóa quy trình chạy kiểm thử mỗi khi `push` hoặc `pull_request` lên nhánh `main` / `master` bằng GitHub Actions (`.github/workflows/test.yml`), đồng thời đóng gói báo cáo `target/surefire-reports/` và `screenshots/` lên tab Artifacts.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy cập nhật `.github/workflows/test.yml` cho dự án Apollo Clinic (Java 21, Maven, JUnit 5 + TestNG) để tự động chạy test trên `ubuntu-latest` và upload `target/surefire-reports/` cùng `screenshots/` lên Artifacts."

## 3. Kết quả do AI sinh ra (Raw Output)
- Cập nhật `actions/setup-java@v4` lên `java-version: '21'` (khớp `<maven.compiler.release>21</maven.compiler.release>` trong `pom.xml`).
- Cấu hình bước chạy `mvn clean test -Dtest=*ControllerTest` và `actions/upload-artifact@v4` với `name: test-execution-results`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- So với mẫu mặc định (dùng JDK 17 và `mvn clean test -Dgroups=smoke`), đã chỉnh lại JDK 21 cho khớp `apollo_clinic` và chạy bộ Unit Test `*ControllerTest` trên CI (vì runner `ubuntu-latest` chưa khởi tạo Tomcat + MySQL local).
- Thêm `if-no-files-found: ignore` cho `upload-artifact` để workflow không báo cảnh báo khi tất cả test đều Pass (chưa có file trong `screenshots/`).
