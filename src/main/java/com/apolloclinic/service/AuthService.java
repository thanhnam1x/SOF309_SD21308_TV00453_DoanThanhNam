package com.apolloclinic.service;

import com.apolloclinic.config.AppConfig;
import com.apolloclinic.config.DatabaseConfig;
import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.Role;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.util.SessionUtil;
import com.apolloclinic.util.ValidationUtil;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Service quản lý Xác thực, Đăng ký (Transaction nguyên tử),
 * Token Remember-Me và Kiểm tra Phiên đăng nhập.
 */
public class AuthService {

    private final TaiKhoanDAO taiKhoanDAO;
    private final BenhNhanDAO benhNhanDAO;
    private final BacSiDAO bacSiDAO;
    private final Module1SystemDAO module1SystemDAO;

    public AuthService() {
        this(new TaiKhoanDAO(), new BenhNhanDAO(), new BacSiDAO(), new Module1SystemDAO());
    }

    public AuthService(TaiKhoanDAO taiKhoanDAO, BenhNhanDAO benhNhanDAO,
                       BacSiDAO bacSiDAO, Module1SystemDAO module1SystemDAO) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.benhNhanDAO = benhNhanDAO;
        this.bacSiDAO = bacSiDAO;
        this.module1SystemDAO = module1SystemDAO;
    }

    /**
     * Kết quả trả về cho các thao tác xác thực và đăng ký.
     */
    public static class AuthResult {
        private boolean success;
        private String error;
        private TaiKhoan taiKhoan;
        private Role role;
        private String sessionToken;
        private BenhNhan patient;
        private BacSi doctor;
        private String displayName;

        public static AuthResult ok() {
            AuthResult r = new AuthResult();
            r.success = true;
            return r;
        }

        public static AuthResult fail(String error) {
            AuthResult r = new AuthResult();
            r.success = false;
            r.error = error;
            return r;
        }

        public boolean isSuccess() { return success; }
        public String getError() { return error; }
        public TaiKhoan getTaiKhoan() { return taiKhoan; }
        public Role getRole() { return role; }
        public String getSessionToken() { return sessionToken; }
        public BenhNhan getPatient() { return patient; }
        public BacSi getDoctor() { return doctor; }
        public String getDisplayName() { return displayName; }
    }

    /**
     * Xác thực đăng nhập, ghi nhận phiên làm việc và nhật ký hệ thống.
     */
    public AuthResult login(String username, String password, String clientIp, String userAgent) {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            return AuthResult.fail("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }

        TaiKhoan taiKhoan = taiKhoanDAO.findByIdentifier(username.trim());
        if (taiKhoan == null || taiKhoan.getMatKhauHash() == null
                || !password.equals(taiKhoan.getMatKhauHash())) {
            return AuthResult.fail("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }

        String trangThai = taiKhoan.getTrangThai();
        if ("KHOA".equalsIgnoreCase(trangThai)) {
            return AuthResult.fail("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        if ("NGUNG".equalsIgnoreCase(trangThai)) {
            return AuthResult.fail("Tài khoản của bạn đã ngừng hoạt động. Vui lòng liên hệ quản trị viên.");
        }
        if (!"HOAT_DONG".equalsIgnoreCase(trangThai)) {
            return AuthResult.fail("Tài khoản chưa được kích hoạt hoặc không ở trạng thái hoạt động.");
        }

        Role role = taiKhoanDAO.findRoleByVaiTroId(taiKhoan.getVaiTroId());
        if (role == null) {
            role = Role.PATIENT;
        }

        taiKhoanDAO.updateLastLogin(taiKhoan.getTaiKhoanId());

        String sessionToken = UUID.randomUUID().toString();
        module1SystemDAO.insertPhienDangNhap(taiKhoan.getTaiKhoanId(), sessionToken, clientIp, userAgent);
        module1SystemDAO.insertNhatKy(
                taiKhoan.getTaiKhoanId(),
                "DANG_NHAP",
                "tai_khoan",
                taiKhoan.getTaiKhoanId(),
                "Đăng nhập thành công (" + role.name() + ")",
                clientIp
        );

        return buildAuthContext(taiKhoan, role, sessionToken);
    }

    /**
     * Đăng ký tài khoản bệnh nhân mới.
     * Đảm bảo transaction nguyên tử cho cả bảng tai_khoan và benh_nhan.
     */
    public AuthResult registerPatient(String hoTen, String tenDangNhap, String soDienThoai,
                                      String email, String ngaySinhStr, String gioiTinh,
                                      String password, String confirmPassword) {
        if (ValidationUtil.isBlank(hoTen)
                || ValidationUtil.isBlank(tenDangNhap)
                || ValidationUtil.isBlank(soDienThoai)
                || ValidationUtil.isBlank(email)
                || ValidationUtil.isBlank(ngaySinhStr)
                || ValidationUtil.isBlank(gioiTinh)
                || ValidationUtil.isBlank(password)
                || ValidationUtil.isBlank(confirmPassword)) {
            return AuthResult.fail("Vui lòng điền đầy đủ tất cả các thông tin bắt buộc.");
        }

        if (!ValidationUtil.isLengthBetween(tenDangNhap, 3, 50)) {
            return AuthResult.fail("Tên đăng nhập phải có độ dài từ 3 đến 50 ký tự.");
        }

        if (!ValidationUtil.isPhoneNumber(soDienThoai)) {
            return AuthResult.fail("Số điện thoại không hợp lệ (gồm 10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09).");
        }

        if (!ValidationUtil.isEmail(email)) {
            return AuthResult.fail("Địa chỉ email không hợp lệ hoặc sai tên miền (chấp nhận @gmail.com, @outlook.com, @yahoo.com, @icloud.com, @fpt.edu.vn...).");
        }

        LocalDate ngaySinh;
        try {
            ngaySinh = LocalDate.parse(ngaySinhStr.trim());
            if (ngaySinh.isAfter(LocalDate.now())) {
                return AuthResult.fail("Ngày sinh không được lớn hơn ngày hiện tại.");
            }
        } catch (DateTimeParseException e) {
            return AuthResult.fail("Ngày sinh không hợp lệ.");
        }

        String normalizedGender = gioiTinh.trim().toUpperCase();
        if (!"NAM".equals(normalizedGender)
                && !"NU".equals(normalizedGender)
                && !"KHAC".equals(normalizedGender)
                && !"KHONG_TIET_LO".equals(normalizedGender)) {
            return AuthResult.fail("Vui lòng chọn giới tính hợp lệ.");
        }

        if (password.length() < 6) {
            return AuthResult.fail("Mật khẩu phải có ít nhất 6 ký tự.");
        }

        if (!password.equals(confirmPassword)) {
            return AuthResult.fail("Mật khẩu xác nhận không khớp.");
        }

        if (taiKhoanDAO.existsByUsername(tenDangNhap.trim())) {
            return AuthResult.fail("Tên đăng nhập đã tồn tại. Vui lòng chọn tên đăng nhập khác.");
        }

        if (taiKhoanDAO.existsByEmail(email.trim())) {
            return AuthResult.fail("Địa chỉ email này đã được đăng ký cho tài khoản khác.");
        }

        if (taiKhoanDAO.existsByPhone(soDienThoai.trim())) {
            return AuthResult.fail("Số điện thoại này đã được đăng ký cho tài khoản khác.");
        }

        Long vaiTroId = taiKhoanDAO.findVaiTroIdByRole(Role.PATIENT);
        if (vaiTroId == null) {
            return AuthResult.fail("Không tìm thấy cấu hình vai trò Bệnh nhân trong hệ thống.");
        }

        try (Connection conn = DatabaseConfig.getDataSource().getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                TaiKhoan tk = new TaiKhoan();
                tk.setVaiTroId(vaiTroId);
                tk.setTenDangNhap(tenDangNhap.trim());
                tk.setEmail(email.trim());
                tk.setSoDienThoai(soDienThoai.trim());
                tk.setMatKhauHash(password);
                tk.setTrangThai("HOAT_DONG");
                tk.setEmailDaXacThuc(false);
                tk.setSoDienThoaiDaXacThuc(false);
                tk.setSoLanDangNhapSai(0);

                Long taiKhoanId = taiKhoanDAO.insert(conn, tk);
                if (taiKhoanId == null) {
                    throw new SQLException("Không thể tạo bản ghi tài khoản.");
                }
                tk.setTaiKhoanId(taiKhoanId);

                BenhNhan bn = new BenhNhan();
                bn.setTaiKhoanId(taiKhoanId);
                bn.setHoTen(hoTen.trim());
                bn.setNgaySinh(ngaySinh);
                bn.setGioiTinh(normalizedGender);
                bn.setTrangThai("HOAT_DONG");

                Long benhNhanId = benhNhanDAO.insert(conn, bn);
                if (benhNhanId == null) {
                    throw new SQLException("Không thể tạo hồ sơ bệnh nhân.");
                }
                bn.setBenhNhanId(benhNhanId);

                conn.commit();

                AuthResult result = AuthResult.ok();
                result.taiKhoan = tk;
                result.role = Role.PATIENT;
                result.patient = bn;
                result.displayName = bn.getHoTen();
                return result;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                throw ex;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return AuthResult.fail("Đã xảy ra lỗi khi đăng ký tài khoản. Vui lòng thử lại sau.");
        }
    }

    /**
     * Kiểm tra phiên hiện tại có còn hiệu lực trong CSDL hay không.
     */
    public boolean isSessionActive(String sessionToken) {
        if (ValidationUtil.isBlank(sessionToken)) {
            return true;
        }
        return module1SystemDAO.isPhienDangNhapActive(sessionToken);
    }

    /**
     * Xác thực Remember-Me token từ cookie và nạp thông tin phiên người dùng.
     */
    public AuthResult verifyRememberMeToken(String token) {
        if (ValidationUtil.isBlank(token)) {
            return AuthResult.fail("Token trống.");
        }
        Long taiKhoanId = module1SystemDAO.findTaiKhoanIdByActiveToken(token.trim());
        if (taiKhoanId == null) {
            return AuthResult.fail("Token không tồn tại hoặc đã hết hạn.");
        }
        TaiKhoan taiKhoan = taiKhoanDAO.findById(taiKhoanId);
        if (taiKhoan == null || !"HOAT_DONG".equalsIgnoreCase(taiKhoan.getTrangThai())) {
            return AuthResult.fail("Tài khoản không khả dụng.");
        }
        Role role = taiKhoanDAO.findRoleByVaiTroId(taiKhoan.getVaiTroId());
        if (role == null) {
            role = Role.PATIENT;
        }
        return buildAuthContext(taiKhoan, role, token.trim());
    }

    /**
     * Thử khôi phục HttpSession từ Remember-Me cookie nếu hợp lệ.
     */
    public boolean tryRestoreSessionFromCookie(HttpServletRequest req, HttpServletResponse resp) {
        String token = extractCookieValue(req, SessionUtil.REMEMBER_ME_COOKIE);
        if (token == null) {
            return false;
        }
        AuthResult auth = verifyRememberMeToken(token);
        if (!auth.isSuccess()) {
            clearRememberMeCookie(req, resp);
            return false;
        }
        HttpSession session = req.getSession(true);
        populateSession(session, auth);
        return true;
    }

    /**
     * Đọc tên đăng nhập đã ghi nhớ trong cookie.
     */
    public String getSavedUsernameFromCookie(HttpServletRequest req) {
        String raw = extractCookieValue(req, SessionUtil.SAVED_USERNAME_COOKIE);
        if (raw == null) {
            return null;
        }
        return java.net.URLDecoder.decode(raw, StandardCharsets.UTF_8);
    }

    /**
     * Nạp đầy đủ thông tin người dùng vào HttpSession và thiết lập thời gian timeout từ AppConfig.
     */
    public void populateSession(HttpSession session, AuthResult auth) {
        if (session == null || auth == null || !auth.isSuccess()) {
            return;
        }
        session.setMaxInactiveInterval(AppConfig.getSessionTimeoutMinutes() * 60);
        session.setAttribute(SessionUtil.CURRENT_USER, auth.taiKhoan);
        session.setAttribute(SessionUtil.USER_ROLE, auth.role);
        if (auth.sessionToken != null) {
            session.setAttribute(SessionUtil.SESSION_TOKEN, auth.sessionToken);
        }
        if (auth.patient != null) {
            session.setAttribute("currentPatient", auth.patient);
        }
        if (auth.doctor != null) {
            session.setAttribute("currentDoctor", auth.doctor);
        }
        session.setAttribute("displayName", auth.displayName);
    }

    /**
     * Thiết lập hoặc xóa cookies Remember-Me dựa trên cấu hình trong AppConfig.
     */
    public void writeRememberMeCookies(HttpServletRequest req, HttpServletResponse resp,
                                       String sessionToken, String username, boolean rememberMe) {
        String cookiePath = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        boolean secure = AppConfig.isCookieSecure();

        Cookie rememberCookie = new Cookie(
                SessionUtil.REMEMBER_ME_COOKIE,
                rememberMe && sessionToken != null ? sessionToken : ""
        );
        rememberCookie.setPath(cookiePath);
        rememberCookie.setHttpOnly(true);
        rememberCookie.setSecure(secure);
        rememberCookie.setMaxAge(rememberMe ? AppConfig.getRememberMeDurationSeconds() : 0);
        resp.addCookie(rememberCookie);

        Cookie savedUserCookie = new Cookie(
                SessionUtil.SAVED_USERNAME_COOKIE,
                rememberMe && username != null
                        ? URLEncoder.encode(username.trim(), StandardCharsets.UTF_8)
                        : ""
        );
        savedUserCookie.setPath(cookiePath);
        savedUserCookie.setHttpOnly(true);
        savedUserCookie.setSecure(secure);
        savedUserCookie.setMaxAge(rememberMe ? AppConfig.getSavedUsernameDurationSeconds() : 0);
        resp.addCookie(savedUserCookie);
    }

    /**
     * Xóa cookie Remember-Me.
     */
    public void clearRememberMeCookie(HttpServletRequest req, HttpServletResponse resp) {
        Cookie clearCookie = new Cookie(SessionUtil.REMEMBER_ME_COOKIE, "");
        clearCookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        clearCookie.setHttpOnly(true);
        clearCookie.setSecure(AppConfig.isCookieSecure());
        clearCookie.setMaxAge(0);
        resp.addCookie(clearCookie);
    }

    /**
     * Đăng xuất: thu hồi token trong bảng phien_dang_nhap và ghi nhật ký.
     */
    public void logout(String sessionToken, Long taiKhoanId, String clientIp) {
        if (ValidationUtil.isNotBlank(sessionToken)) {
            module1SystemDAO.revokePhienDangNhap(sessionToken);
        }
        if (taiKhoanId != null) {
            module1SystemDAO.insertNhatKy(
                    taiKhoanId,
                    "DANG_XUAT",
                    "tai_khoan",
                    taiKhoanId,
                    "Đăng xuất khỏi hệ thống",
                    clientIp
            );
        }
    }

    private AuthResult buildAuthContext(TaiKhoan taiKhoan, Role role, String sessionToken) {
        AuthResult result = AuthResult.ok();
        result.taiKhoan = taiKhoan;
        result.role = role;
        result.sessionToken = sessionToken;

        if (role == Role.PATIENT) {
            BenhNhan bn = benhNhanDAO.findByTaiKhoanId(taiKhoan.getTaiKhoanId());
            result.patient = bn;
            result.displayName = (bn != null && ValidationUtil.isNotBlank(bn.getHoTen()))
                    ? bn.getHoTen()
                    : taiKhoan.getTenDangNhap();
        } else if (role == Role.DOCTOR) {
            BacSi bs = bacSiDAO.findByTaiKhoanId(taiKhoan.getTaiKhoanId());
            result.doctor = bs;
            result.displayName = (bs != null && ValidationUtil.isNotBlank(bs.getHoTen()))
                    ? "BS. " + bs.getHoTen()
                    : taiKhoan.getTenDangNhap();
        } else {
            result.displayName = "Quản trị viên (" + taiKhoan.getTenDangNhap() + ")";
        }
        return result;
    }

    private String extractCookieValue(HttpServletRequest req, String cookieName) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (cookieName.equals(c.getName()) && ValidationUtil.isNotBlank(c.getValue())) {
                return c.getValue().trim();
            }
        }
        return null;
    }
}
