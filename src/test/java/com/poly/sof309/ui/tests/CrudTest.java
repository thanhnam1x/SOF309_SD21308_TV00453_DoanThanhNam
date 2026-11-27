package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Kịch bản Selenium UI Test cho màn hình Đăng ký Bệnh nhân của Apollo Clinic (Tuần 3 - Y4 P1).
 * Tuân thủ Page Object Model: chỉ gọi phương thức từ RegisterPage, không chứa locator.
 */
public class CrudTest {
    private WebDriver driver;
    private RegisterPage registerPage;
    private static final String REGISTER_URL = "http://localhost:8080/apollo_clinic/auth/register";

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
        registerPage = new RegisterPage(driver);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("UI_REG_01: Đăng ký thất bại khi số điện thoại không hợp lệ hiển thị thông báo lỗi")
    public void testRegisterInvalidPhoneShowsError() {
        driver.get(REGISTER_URL);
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
