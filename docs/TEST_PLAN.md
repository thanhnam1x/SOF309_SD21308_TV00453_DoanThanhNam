# KẾ HOẠCH KIỂM THỬ (TEST PLAN)

* **Dự án:** Apollo Clinic — Hệ thống Quản lý Phòng khám
* **Sinh viên:** Đoàn Thanh Nam - TV00453 (Lớp SD21308)

---

## 1. MỤC TIÊU KIỂM THỬ
* Kiểm thử logic nghiệp vụ backend (Unit Test với JUnit 5 cho các lớp Service/Controller và `ValidationUtil`).
* Kiểm thử giao diện tự động (Automation UI Test với Selenium WebDriver theo mô hình Page Object Model).
* Tích hợp kiểm thử tự động với GitHub Actions CI/CD.

## 2. PHẠM VI KIỂM THỬ
* **In-Scope:**
  * Luồng Xác thực: Đăng nhập (`AuthService.login`), Đăng ký bệnh nhân (`AuthService.registerPatient`), Remember-Me Token, Validation đầu vào (`ValidationUtil`).
  * Luồng Đặt lịch khám: Kiểm tra khung giờ & tạo lịch hẹn (`AppointmentService`).
  * Giao diện Web chạy trên Tomcat (`http://localhost:8080/apollo_clinic/`).
* **Out-of-Scope:** Kiểm thử hiệu năng tải lớn (Load/Stress Test), Kiểm thử xâm nhập (Penetration Test).

## 3. TIÊU CHÍ HOÀN THÀNH
* 100% Unit Test (`mvn test -Dtest=*ControllerTest`) thực thi **Pass** (0 Failure, 0 Error).
* Các kịch bản Selenium UI chạy ổn định theo Page Object Model.
* Pipeline GitHub Actions báo xanh (Success).
