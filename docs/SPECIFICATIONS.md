# ĐẶC TẢ NGHIỆP VỤ WEB CÁ NHÂN (SPECIFICATIONS)
> *Tài liệu đặc tả nghiệp vụ của dự án **Apollo Clinic** dùng làm ngữ cảnh (Context) thiết kế Test Plan & Test Case.*

---

## 1. THÔNG TIN DỰ ÁN
* **Tên đề tài:** Apollo Clinic — Hệ thống Quản lý Phòng khám (Healthcare Management System)
* **Sinh viên:** Đoàn Thanh Nam — TV00453 (Lớp SD21308)
* **Công nghệ:** Java 21, Servlet 4.0 / JSP, MySQL 8.x, HikariCP 5.1.0, Apache Tomcat 9.0.123
* **URL chạy local:** `http://localhost:8080/apollo_clinic/`

---

## 2. QUY TẮC NGHIỆP VỤ (BUSINESS RULES)

### 2.1. Chức năng Đăng nhập (`AuthService.login`)
* **Đầu vào:** `username`, `password`, `clientIp`, `userAgent`.
* **Ràng buộc:**
  * `username` và `password` không được rỗng/null (`ValidationUtil.isBlank`).
  * Tài khoản phải tồn tại và khớp mật khẩu.
  * Trạng thái tài khoản (`trangThai`) phải là `HOAT_DONG`:
    * `KHOA` $\rightarrow$ báo lỗi tài khoản bị khóa.
    * `NGUNG` $\rightarrow$ báo lỗi tài khoản ngừng hoạt động.
    * Trạng thái khác $\rightarrow$ báo lỗi chưa kích hoạt / không hoạt động.
  * Đăng nhập thành công $\rightarrow$ sinh `sessionToken` (UUID), ghi nhận phiên đăng nhập & nhật ký, xác định vai trò (`PATIENT`, `DOCTOR`, `ADMIN`).

### 2.2. Chức năng Đăng ký bệnh nhân (`AuthService.registerPatient`)
* **Đầu vào:** `hoTen`, `tenDangNhap`, `soDienThoai`, `email`, `ngaySinhStr`, `gioiTinh`, `password`, `confirmPassword`.
* **Ràng buộc:**
  * Tất cả 8 trường đều bắt buộc (không được null, rỗng hoặc chỉ có khoảng trắng).
  * `tenDangNhap`: độ dài từ **3 đến 50 ký tự** (`ValidationUtil.isLengthBetween(tenDangNhap, 3, 50)`).
  * `soDienThoai`: số điện thoại Việt Nam gồm **10 chữ số**, bắt đầu bằng `03`, `05`, `07`, `08`, `09` (`ValidationUtil.isPhoneNumber`).
  * `email`: đúng định dạng email và thuộc tên miền hợp lệ (`gmail.com`, `outlook.com`, `yahoo.com`, `icloud.com`, `fpt.edu.vn`, `apolloclinic.vn`, `.edu.vn`, `.gov.vn`...).
  * `ngaySinhStr`: định dạng `yyyy-MM-dd` hợp lệ và **không được lớn hơn ngày hiện tại** (`LocalDate.now()`).
  * `gioiTinh`: chỉ chấp nhận `NAM`, `NU`, `KHAC`, `KHONG_TIET_LO` (không phân biệt hoa/thường).
  * `password`: độ dài tối thiểu **6 ký tự** (`password.length() >= 6`).
  * `confirmPassword`: phải khớp hoàn toàn với `password`.
  * `tenDangNhap`, `email`, `soDienThoai` không được trùng với tài khoản đã tồn tại trong CSDL.

### 2.3. Chức năng Đặt lịch khám (`AppointmentService`)
* **Kiểm tra khung giờ (`checkSlotAvailability`):** `khungGioId` bắt buộc không null; khung giờ phải tồn tại, không ở trạng thái `DA_DAY`, `DONG`, `KHOA`, `HUY`; thuộc đúng bác sĩ; số lượng đã đặt `< sucChua` (chống overbooking); bệnh nhân chưa đặt trùng khung giờ này.
* **Tạo lịch hẹn (`createAppointmentBooking`):** `benhNhanId`, `khungGioId` không null và danh sách `dichVuIds` không null/rỗng.
