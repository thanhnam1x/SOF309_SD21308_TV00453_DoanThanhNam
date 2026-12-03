package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.junit.jupiter.api.*;

/**
 * Kịch bản Selenium UI Test cho màn hình Đăng nhập của Apollo Clinic (Tuần 3 - Y4 P1).
 * Tuân thủ Page Object Model và tái sử dụng DriverManager (đã refactor ở Tuần 6).
 */
public class LoginTest {
    private LoginPage loginPage;
    private static final String LOGIN_URL = "http://localhost:8080/apollo_clinic/auth/login";

    @BeforeEach
    public void setUp() {
        DriverManager.initDriver();
        loginPage = new LoginPage(DriverManager.getDriver());
    }

    @AfterEach
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test
    @DisplayName("UI_AUTH_01: Mở trang đăng nhập Apollo Clinic và kiểm tra hiển thị form")
    public void testLoginPageLoads() {
        DriverManager.getDriver().get(LOGIN_URL);
        Assertions.assertTrue(DriverManager.getDriver().getTitle().contains("Apollo Clinic"),
                "Tiêu đề trang phải chứa 'Apollo Clinic'");
        Assertions.assertTrue(loginPage.isRememberCheckboxVisible(),
                "Checkbox Ghi nhớ đăng nhập phải hiển thị");
    }

    @Test
    @DisplayName("UI_AUTH_02: Đăng nhập thất bại với tài khoản không tồn tại hiển thị thông báo lỗi")
    public void testLoginInvalidCredentialsShowsError() {
        DriverManager.getDriver().get(LOGIN_URL);
        loginPage.login("invalid_user_test", "wrong_pass_123");
        String error = loginPage.getErrorMessage();
        Assertions.assertTrue(error.contains("không chính xác"),
                "Phải hiển thị thông báo lỗi sai tên đăng nhập hoặc mật khẩu, thực tế: " + error);
    }
}
