package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model cho trang Đăng nhập (/auth/login) của Apollo Clinic.
 * Sử dụng WebDriverWait, không dùng Thread.sleep().
 */
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By chkRemember = By.id("remember");
    private final By btnLogin = By.cssSelector("button[type='submit']");
    private final By alertError = By.cssSelector(".alert.alert-danger");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void enterUsername(String username) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        el.clear();
        el.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnLogin));
        btn.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        WebElement alert = wait.until(ExpectedConditions.visibilityOfElementLocated(alertError));
        return alert.getText().trim();
    }

    public boolean isRememberCheckboxVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(chkRemember)).isDisplayed();
    }
}
