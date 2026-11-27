package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model cho trang Hồ sơ cá nhân Bệnh nhân (/patient/profile) của Apollo Clinic.
 * Sử dụng WebDriverWait, không dùng Thread.sleep().
 */
public class ProfilePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtHoTen = By.name("hoTen");
    private final By txtNgheNghiep = By.name("ngheNghiep");
    private final By txtDiaChiChiTiet = By.name("diaChiChiTiet");
    private final By btnSave = By.cssSelector("button[type='submit']");
    private final By alertSuccess = By.cssSelector(".alert.alert-success");
    private final By alertError = By.cssSelector(".alert.alert-danger");

    public ProfilePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void updateProfile(String hoTen, String ngheNghiep, String diaChiChiTiet) {
        type(txtHoTen, hoTen);
        type(txtNgheNghiep, ngheNghiep);
        type(txtDiaChiChiTiet, diaChiChiTiet);
        wait.until(ExpectedConditions.elementToBeClickable(btnSave)).click();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(alertSuccess)).getText().trim();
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
