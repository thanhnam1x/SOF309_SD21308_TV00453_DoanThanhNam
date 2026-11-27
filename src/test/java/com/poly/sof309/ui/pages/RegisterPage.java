package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model cho trang Đăng ký Bệnh nhân (/auth/register) của Apollo Clinic.
 * Sử dụng WebDriverWait, không dùng Thread.sleep().
 */
public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtHoTen = By.id("hoTen");
    private final By txtTenDangNhap = By.id("tenDangNhap");
    private final By txtSoDienThoai = By.id("soDienThoai");
    private final By txtEmail = By.id("email");
    private final By txtNgaySinh = By.id("ngaySinh");
    private final By selGioiTinh = By.id("gioiTinh");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By btnRegister = By.cssSelector("button[type='submit']");
    private final By alertError = By.cssSelector(".alert.alert-danger");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void fillForm(String hoTen, String tenDangNhap, String soDienThoai,
                         String email, String ngaySinh, String gioiTinh,
                         String password, String confirmPassword) {
        type(txtHoTen, hoTen);
        type(txtTenDangNhap, tenDangNhap);
        type(txtSoDienThoai, soDienThoai);
        type(txtEmail, email);
        WebElement ngaySinhEl = wait.until(ExpectedConditions.visibilityOfElementLocated(txtNgaySinh));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", ngaySinhEl, ngaySinh);

        WebElement genderEl = wait.until(ExpectedConditions.elementToBeClickable(selGioiTinh));
        new Select(genderEl).selectByValue(gioiTinh);

        type(txtPassword, password);
        type(txtConfirmPassword, confirmPassword);
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(btnRegister)).click();
    }

    public void register(String hoTen, String tenDangNhap, String soDienThoai,
                         String email, String ngaySinh, String gioiTinh,
                         String password, String confirmPassword) {
        fillForm(hoTen, tenDangNhap, soDienThoai, email, ngaySinh, gioiTinh, password, confirmPassword);
        submit();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(alertError)).getText().trim();
    }

    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }
}
