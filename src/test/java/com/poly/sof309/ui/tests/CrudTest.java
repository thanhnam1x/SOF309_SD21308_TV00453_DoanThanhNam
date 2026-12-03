package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.junit.jupiter.api.*;

/**
 * Kịch bản Selenium UI Test cho màn hình Đăng ký Bệnh nhân của Apollo Clinic (Tuần 3 - Y4 P1).
 * Tuân thủ Page Object Model và tái sử dụng DriverManager (đã refactor ở Tuần 6).
 */
public class CrudTest {
    private RegisterPage registerPage;
    private static final String REGISTER_URL = "http://localhost:8080/apollo_clinic/auth/register";

    @BeforeEach
    public void setUp() {
        DriverManager.initDriver();
        registerPage = new RegisterPage(DriverManager.getDriver());
    }

    @AfterEach
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test
    @DisplayName("UI_REG_01: Đăng ký thất bại khi số điện thoại không hợp lệ hiển thị thông báo lỗi")
    public void testRegisterInvalidPhoneShowsError() {
        DriverManager.getDriver().get(REGISTER_URL);
        registerPage.register(
                "Nguyễn Văn Test",
                "testuser_ui",
                "0112345678",
                "testuser_ui@gmail.com",
                "2000-01-01",
                "NAM",
                "123456",
                "123456"
        );
        String error = registerPage.getErrorMessage();
        Assertions.assertTrue(error.contains("Số điện thoại không hợp lệ"),
                "Phải hiển thị thông báo lỗi số điện thoại không hợp lệ, thực tế: " + error);
    }
}
