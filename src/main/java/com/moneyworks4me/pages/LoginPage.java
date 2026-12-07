package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage extends BasePage {

    // ---------- Locators ----------
    private final By emailInput        = By.id("emailid");
    private final By passwordInput     = By.id("password");
    private final By loginButton       = By.cssSelector("form#contact button.login-btn");
    private final By showHidePassword  = By.cssSelector("#show_hide_password a.pass-hide-show");
    private final By usernameError     = By.id("error_username");
    private final By passwordError     = By.id("error_password");
    private final By anyErrorMessage   = By.cssSelector("form#contact .text-danger, .alert-danger, .error");
    private final By forgotPassword    = By.linkText("Forgot your password?");
    private final By createAccount     = By.cssSelector("form#contact a[href*='/registration']");
    private final By googleLogin       = By.cssSelector("a[href*='google-login']");
    private final By appleLogin        = By.id("apple-login-btn");
    private final By welcomeHeading    = By.cssSelector("form#contact h1");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------
    public LoginPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/login/");
        WaitUtils.visible(driver, emailInput);
        return this;
    }

    public LoginPage enterEmail(String email) {
        type(emailInput, email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
    }

    public void loginAs(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public void togglePasswordVisibility() {
        click(showHidePassword);
    }

    public void clickForgotPassword() {
        click(forgotPassword);
    }

    public void clickCreateAccount() {
        click(createAccount);
    }

    // ---------- Verifications ----------
    public boolean isLoginFormDisplayed() {
        return isDisplayed(emailInput) && isDisplayed(passwordInput) && isDisplayed(loginButton);
    }

    public String getHeading() {
        return getText(welcomeHeading);
    }

    public boolean isGoogleLoginDisplayed() {
        return isDisplayed(googleLogin);
    }

    public boolean isAppleLoginDisplayed() {
        return isDisplayed(appleLogin);
    }

    public String getPasswordFieldType() {
        return WaitUtils.visible(driver, passwordInput).getAttribute("type");
    }

    /** True while the browser is still on the login page. */
    public boolean isOnLoginPage() {
        return driver.getCurrentUrl().contains("/login");
    }

    /** Waits until the browser leaves the /login page (successful login). */
    public boolean waitUntilLoggedIn() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWait")))
                    .until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** HTML5 "required" validation message (shown when a field is blank). */
    public String getEmailValidationMessage() {
        return validationMessage(emailInput);
    }

    public String getPasswordValidationMessage() {
        return validationMessage(passwordInput);
    }

    private String validationMessage(By locator) {
        WebElement el = driver.findElement(locator);
        return (String) ((JavascriptExecutor) driver).executeScript("return arguments[0].validationMessage;", el);
    }

    /** Collects the text of every visible error message on the login page. */
    public String getErrorText() {
        StringBuilder sb = new StringBuilder();
        for (By by : new By[]{usernameError, passwordError, anyErrorMessage}) {
            driver.findElements(by).stream()
                    .filter(WebElement::isDisplayed)
                    .map(e -> e.getText().trim())
                    .filter(t -> !t.isEmpty())
                    .forEach(t -> sb.append(t).append(" | "));
        }
        return sb.toString();
    }
}
