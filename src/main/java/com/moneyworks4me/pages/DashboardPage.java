package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page shown after a successful login. */
public class DashboardPage extends BasePage {

    // The logout link exists in the header menu only for logged-in users (it may sit in a hidden dropdown).
    private final By logoutLink = By.cssSelector("a[href*='/login/index/logout']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isUserLoggedIn() {
        return !getCurrentUrl().contains("/login") && !driver.findElements(logoutLink).isEmpty();
    }

    public void logout() {
        driver.get(ConfigReader.get("baseUrl") + "/login/index/logout/");
    }
}
