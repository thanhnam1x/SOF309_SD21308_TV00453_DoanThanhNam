package com.poly.sof309.controllers;

import com.apolloclinic.dao.BacSiDAO;
import com.apolloclinic.dao.BenhNhanDAO;
import com.apolloclinic.dao.Module1SystemDAO;
import com.apolloclinic.dao.TaiKhoanDAO;
import com.apolloclinic.model.BacSi;
import com.apolloclinic.model.BenhNhan;
import com.apolloclinic.model.Role;
import com.apolloclinic.model.TaiKhoan;
import com.apolloclinic.service.AuthService;
import com.apolloclinic.util.ValidationUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cho luồng Xác thực & Validation của Apollo Clinic (Tuần 2 - Y3).
 * Sử dụng DAO stub trong bộ nhớ để kiểm thử độc lập, không phụ thuộc CSDL.
 */
public class AuthControllerTest {

    private AuthService authService;
    private StubTaiKhoanDAO stubTaiKhoanDAO;
    private StubBenhNhanDAO stubBenhNhanDAO;
    private StubBacSiDAO stubBacSiDAO;
    private StubModule1SystemDAO stubModule1SystemDAO;

    @BeforeEach
    void setUp() {
        stubTaiKhoanDAO = new StubTaiKhoanDAO();
        stubBenhNhanDAO = new StubBenhNhanDAO();
        stubBacSiDAO = new StubBacSiDAO();
        stubModule1SystemDAO = new StubModule1SystemDAO();

        // Seed dữ liệu mẫu trong bộ nhớ
        TaiKhoan activePatient = new TaiKhoan(3L, "patient1", "123456");
        activePatient.setTaiKhoanId(1L);
        activePatient.setEmail("patient1@gmail.com");
        activePatient.setSoDienThoai("0912345678");
        activePatient.setTrangThai("HOAT_DONG");
        stubTaiKhoanDAO.addAccount(activePatient, Role.PATIENT);

        TaiKhoan lockedUser = new TaiKhoan(3L, "locked_user", "123456");
        lockedUser.setTaiKhoanId(2L);
        lockedUser.setTrangThai("KHOA");
        stubTaiKhoanDAO.addAccount(lockedUser, Role.PATIENT);

        TaiKhoan stoppedUser = new TaiKhoan(3L, "stopped_user", "123456");
        stoppedUser.setTaiKhoanId(3L);
        stoppedUser.setTrangThai("NGUNG");
        stubTaiKhoanDAO.addAccount(stoppedUser, Role.PATIENT);

        authService = new AuthService(stubTaiKhoanDAO, stubBenhNhanDAO, stubBacSiDAO, stubModule1SystemDAO);
    }

    @Test
    @DisplayName("TC_AUTH_01: Đăng nhập thành công với tài khoản HOAT_DONG")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testLoginSuccess() {
        AuthService.AuthResult result = authService.login("patient1", "123456", "127.0.0.1", "JUnit");
        assertTrue(result.isSuccess(), "Đăng nhập phải thành công với tài khoản hợp lệ");
        assertEquals(Role.PATIENT, result.getRole());
        assertNotNull(result.getSessionToken(), "Phải sinh sessionToken sau khi đăng nhập");
    }

    @ParameterizedTest
    @DisplayName("TC_AUTH_02..03: Kiểm tra đăng nhập với các phân vùng không hợp lệ & trạng thái khóa")
    @CsvSource({
            "'', '123456', 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'",
            "'patient1', '', 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'",
            "'patient1', 'wrongpass', 'Tên đăng nhập hoặc mật khẩu không chính xác.'",
            "'unknown', '123456', 'Tên đăng nhập hoặc mật khẩu không chính xác.'",
            "'locked_user', '123456', 'Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.'",
            "'stopped_user', '123456', 'Tài khoản của bạn đã ngừng hoạt động. Vui lòng liên hệ quản trị viên.'"
    })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testLoginInvalidCases(String username, String password, String expectedError) {
        AuthService.AuthResult result = authService.login(username, password, "127.0.0.1", "JUnit");
        assertFalse(result.isSuccess());
        assertEquals(expectedError, result.getError());
    }

    @ParameterizedTest
    @DisplayName("TC_REG_01..08: Phân tích giá trị biên cho AuthService.registerPatient")
    @CsvSource({
            "'Nguyen Van A', 'ab', '0912345678', 'a@gmail.com', '2000-01-01', 'NAM', '123456', '123456', 'Tên đăng nhập phải có độ dài từ 3 đến 50 ký tự.'",
            "'Nguyen Van A', 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', '0912345678', 'a@gmail.com', '2000-01-01', 'NAM', '123456', '123456', 'Tên đăng nhập phải có độ dài từ 3 đến 50 ký tự.'",
            "'Nguyen Van A', 'validuser', '0112345678', 'a@gmail.com', '2000-01-01', 'NAM', '123456', '123456', 'Số điện thoại không hợp lệ (gồm 10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09).'",
            "'Nguyen Van A', 'validuser', '0912345678', 'user@gmnail.com', '2000-01-01', 'NAM', '123456', '123456', 'Địa chỉ email không hợp lệ hoặc sai tên miền (chấp nhận @gmail.com, @outlook.com, @yahoo.com, @icloud.com, @fpt.edu.vn...).'",
            "'Nguyen Van A', 'validuser', '0912345678', 'a@gmail.com', '2099-01-01', 'NAM', '123456', '123456', 'Ngày sinh không được lớn hơn ngày hiện tại.'",
            "'Nguyen Van A', 'validuser', '0912345678', 'a@gmail.com', '2000-01-01', 'INVALID', '123456', '123456', 'Vui lòng chọn giới tính hợp lệ.'",
            "'Nguyen Van A', 'validuser', '0912345678', 'a@gmail.com', '2000-01-01', 'NAM', '12345', '12345', 'Mật khẩu phải có ít nhất 6 ký tự.'",
            "'Nguyen Van A', 'validuser', '0912345678', 'a@gmail.com', '2000-01-01', 'NAM', '123456', '654321', 'Mật khẩu xác nhận không khớp.'",
            "'Nguyen Van A', 'patient1', '0987654321', 'new@gmail.com', '2000-01-01', 'NAM', '123456', '123456', 'Tên đăng nhập đã tồn tại. Vui lòng chọn tên đăng nhập khác.'"
    })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testRegisterValidationBoundaries(String hoTen, String tenDangNhap, String soDienThoai,
                                          String email, String ngaySinhStr, String gioiTinh,
                                          String password, String confirmPassword, String expectedError) {
        AuthService.AuthResult result = authService.registerPatient(
                hoTen, tenDangNhap, soDienThoai, email, ngaySinhStr, gioiTinh, password, confirmPassword
        );
        assertFalse(result.isSuccess());
        assertEquals(expectedError, result.getError());
    }

    @ParameterizedTest
    @DisplayName("Kiểm tra biên định dạng SĐT & Email qua ValidationUtil")
    @CsvSource({
            "'0912345678', true",
            "'0398765432', true",
            "'0112345678', false",
            "'091234567', false",
            "'09123456789', false"
    })
    void testPhoneNumberBoundaries(String phone, boolean expected) {
        assertEquals(expected, ValidationUtil.isPhoneNumber(phone));
    }

    @Test
    @DisplayName("Exception Testing: Ném IllegalArgumentException khi parse Role không hợp lệ")
    void testInvalidRoleThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Role.valueOf("INVALID_ROLE"));
    }

    @Test
    @DisplayName("Exception Testing: Ném RuntimeException khi tầng DAO gặp sự cố kết nối")
    void testLoginThrowsWhenDaoFails() {
        TaiKhoanDAO failingDao = new TaiKhoanDAO() {
            @Override
            public TaiKhoan findByIdentifier(String identifier) {
                throw new IllegalStateException("Lỗi kết nối CSDL giả lập");
            }
        };
        AuthService brokenAuthService = new AuthService(failingDao, stubBenhNhanDAO, stubBacSiDAO, stubModule1SystemDAO);

        assertThrows(IllegalStateException.class, () ->
                brokenAuthService.login("patient1", "123456", "127.0.0.1", "JUnit")
        );
    }

    // =========================================================================
    // STUB CLASSES (KHÔNG KẾT NỐI DB THẬT)
    // =========================================================================

    private static class StubTaiKhoanDAO extends TaiKhoanDAO {
        private final Map<String, TaiKhoan> byUsername = new HashMap<>();
        private final Map<Long, Role> rolesByVaiTroId = new HashMap<>();

        void addAccount(TaiKhoan tk, Role role) {
            byUsername.put(tk.getTenDangNhap(), tk);
            rolesByVaiTroId.put(tk.getVaiTroId(), role);
        }

        @Override
        public TaiKhoan findByIdentifier(String identifier) {
            return byUsername.get(identifier);
        }

        @Override
        public Role findRoleByVaiTroId(Long vaiTroId) {
            return rolesByVaiTroId.get(vaiTroId);
        }

        @Override
        public boolean existsByUsername(String username) {
            return byUsername.containsKey(username);
        }

        @Override
        public boolean existsByEmail(String email) {
            return byUsername.values().stream().anyMatch(t -> email.equalsIgnoreCase(t.getEmail()));
        }

        @Override
        public boolean existsByPhone(String phone) {
            return byUsername.values().stream().anyMatch(t -> phone.equals(t.getSoDienThoai()));
        }

        @Override
        public void updateLastLogin(Long taiKhoanId) {
            // No-op cho unit test
        }
    }

    private static class StubBenhNhanDAO extends BenhNhanDAO {
        @Override
        public BenhNhan findByTaiKhoanId(Long taiKhoanId) {
            BenhNhan bn = new BenhNhan();
            bn.setBenhNhanId(100L);
            bn.setTaiKhoanId(taiKhoanId);
            bn.setHoTen("Nguyễn Văn Test");
            return bn;
        }
    }

    private static class StubBacSiDAO extends BacSiDAO {
        @Override
        public BacSi findByTaiKhoanId(Long taiKhoanId) {
            return null;
        }
    }

    private static class StubModule1SystemDAO extends Module1SystemDAO {
        @Override
        public boolean insertPhienDangNhap(Long taiKhoanId, String maPhienHash, String ip, String userAgent) {
            return true;
        }

        @Override
        public boolean insertNhatKy(Long taiKhoanId, String hanhDong, String doiTuong,
                                    Long doiTuongId, String chiTiet, String ip) {
            return true;
        }
    }
}
