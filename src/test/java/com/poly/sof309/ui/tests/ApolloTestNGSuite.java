package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.TestListener;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * Bộ TestNG nâng cao cho Apollo Clinic (Tuần 4 - Y4 Phần 2):
 * - Phân nhóm smoke / regression
 * - Phụ thuộc dependsOnMethods
 * - Data-Driven Testing với @DataProvider
 * - Tự động chụp ảnh lỗi qua TestListener
 */
@Listeners(TestListener.class)
public class ApolloTestNGSuite {

    private static final String LOGIN_URL = "http://localhost:8080/apollo_clinic/auth/login";
    private static final String REGISTER_URL = "http://localhost:8080/apollo_clinic/auth/register";

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @DataProvider(name = "invalidLoginAccounts")
    public Object[][] getInvalidLoginData() {
        return new Object[][] {
                {"invalid_user_1", "wrongPass1"},
                {"invalid_user_2", "wrongPass2"},
                {"not_found_patient", "123456"}
        };
    }

    @Test(groups = "smoke", priority = 1)
    public void testLoginPageAccessible() {
        DriverManager.getDriver().get(LOGIN_URL);
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        Assert.assertTrue(DriverManager.getDriver().getTitle().contains("Apollo Clinic"),
                "Trang đăng nhập phải hiển thị tiêu đề Apollo Clinic");
        Assert.assertTrue(loginPage.isRememberCheckboxVisible(),
                "Checkbox Ghi nhớ đăng nhập phải hiển thị");
    }

    @Test(dataProvider = "invalidLoginAccounts", groups = "smoke", dependsOnMethods = {"testLoginPageAccessible"})
    public void testLoginInvalidDataDriven(String username, String password) {
        DriverManager.getDriver().get(LOGIN_URL);
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.login(username, password);
        String error = loginPage.getErrorMessage();
        Assert.assertTrue(error.contains("không chính xác"),
                "Phải báo lỗi sai tên đăng nhập hoặc mật khẩu, thực tế: " + error);
    }

    @Test(groups = "regression", dependsOnMethods = {"testLoginPageAccessible"})
    public void testRegisterInvalidPhoneRegression() {
        DriverManager.getDriver().get(REGISTER_URL);
        RegisterPage registerPage = new RegisterPage(DriverManager.getDriver());
        registerPage.register(
                "Nguyễn Văn TestNG",
                "testng_user",
                "0112345678",
                "testng_user@gmail.com",
                "2000-01-01",
                "NAM",
                "123456",
                "123456"
        );
        String error = registerPage.getErrorMessage();
        Assert.assertTrue(error.contains("Số điện thoại không hợp lệ"),
                "Phải báo lỗi số điện thoại không hợp lệ, thực tế: " + error);
    }
}
