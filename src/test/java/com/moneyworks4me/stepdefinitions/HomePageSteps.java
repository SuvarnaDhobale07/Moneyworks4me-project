package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.HomePage;
import com.moneyworks4me.utils.WaitUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class HomePageSteps {

    private HomePage homePage;

    @Given("the user opens the MoneyWorks4Me home page")
    public void openHomePage() {
        homePage = new HomePage(DriverFactory.getDriver()).open();
    }

    @Then("the page URL should contain {string}")
    public void urlShouldContain(String expected) {
        var driver = DriverFactory.getDriver();
        try {
            WaitUtils.urlContains(driver, expected.toLowerCase());
        } catch (Exception ignored) {
            // assertion below reports the actual URL
        }
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains(expected.toLowerCase()),
                "URL was: " + driver.getCurrentUrl());
    }

    @Then("the page title should not be empty")
    public void titleShouldNotBeEmpty() {
        Assert.assertFalse(homePage.getTitle().isBlank(), "Page title is empty");
    }
}
