package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.get("baseUrl"));
        return this;
    }
}
