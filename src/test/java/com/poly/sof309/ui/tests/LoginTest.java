package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Kịch bản Selenium UI Test cho màn hình Đăng nhập của Apollo Clinic (Tuần 3 - Y4 P1).
 * Tuân thủ Page Object Model: chỉ gọi phương thức từ LoginPage, không chứa locator.
 */
public class LoginTest {
    private WebDriver driver;
    private LoginPage loginPage;
    private static final String LOGIN_URL = "http://localhost:8080/apollo_clinic/auth/login";

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getenv("CI"))) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        loginPage = new LoginPage(driver);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("UI_AUTH_01: Mở trang đăng nhập Apollo Clinic và kiểm tra hiển thị form")
    public void testLoginPageLoads() {
        driver.get(LOGIN_URL);
        Assertions.assertTrue(driver.getTitle().contains("Apollo Clinic"),
                "Tiêu đề trang phải chứa 'Apollo Clinic'");
        Assertions.assertTrue(loginPage.isRememberCheckboxVisible(),
                "Checkbox Ghi nhớ đăng nhập phải hiển thị");
    }

    @Test
    @DisplayName("UI_AUTH_02: Đăng nhập thất bại với tài khoản không tồn tại hiển thị thông báo lỗi")
    public void testLoginInvalidCredentialsShowsError() {
        driver.get(LOGIN_URL);
        loginPage.login("invalid_user_test", "wrong_pass_123");
        String error = loginPage.getErrorMessage();
        Assertions.assertTrue(error.contains("không chính xác"),
                "Phải hiển thị thông báo lỗi sai tên đăng nhập hoặc mật khẩu, thực tế: " + error);
    }
}
