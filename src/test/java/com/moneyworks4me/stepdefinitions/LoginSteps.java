package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.DashboardPage;
import com.moneyworks4me.pages.LoginPage;
import com.moneyworks4me.utils.TestDataReader;
import com.moneyworks4me.utils.TestDataReader.User;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private LoginPage loginPage;
    private User currentUser;

    @Given("the user is on the login page")
    public void openLoginPage() {
        loginPage = new LoginPage(DriverFactory.getDriver()).open();
    }

    // ---------- UI ----------
    @Then("the login form should be displayed")
    public void loginFormDisplayed() {
        Assert.assertTrue(loginPage.isLoginFormDisplayed(), "Login form is not displayed");
    }

    @Then("the login heading should be {string}")
    public void loginHeading(String expected) {
        Assert.assertEquals(loginPage.getHeading(), expected);
    }

    @Then("the {string} option should be displayed")
    public void socialOptionDisplayed(String option) {
        boolean shown = option.toLowerCase().contains("google")
                ? loginPage.isGoogleLoginDisplayed()
                : loginPage.isAppleLoginDisplayed();
        Assert.assertTrue(shown, option + " is not displayed");
    }

    @When("the user enters password {string}")
    public void enterPassword(String password) {
        loginPage.enterPassword(password);
    }

    @Then("the password field should be masked")
    public void passwordMasked() {
        Assert.assertEquals(loginPage.getPasswordFieldType(), "password");
    }

    @When("the user clicks the show password icon")
    public void clickShowPassword() {
        loginPage.togglePasswordVisibility();
    }

    @Then("the password field should show plain text")
    public void passwordPlainText() {
        Assert.assertEquals(loginPage.getPasswordFieldType(), "text");
    }

    // ---------- Login actions ----------
    @When("the user logs in as {string}")
    public void loginAsUser(String userKey) {
        currentUser = TestDataReader.getUser(userKey);
        ScenarioContext.setUser(currentUser);
        loginPage.loginAs(currentUser.email(), currentUser.password());
    }

    @When("the user logs in with the email of {string} and password {string}")
    public void loginWithUserEmailAndPassword(String userKey, String password) {
        currentUser = TestDataReader.getUser(userKey);
        loginPage.loginAs(currentUser.email(), password);
    }

    @When("the user logs in with email {string} and password {string}")
    public void loginWithEmailAndPassword(String email, String password) {
        loginPage.loginAs(email, password);
    }

    // ---------- Verifications ----------
    @Then("the user should be logged in successfully")
    public void loggedInSuccessfully() {
        String who = currentUser.key() + " (" + currentUser.plan() + ")";
        Assert.assertTrue(loginPage.waitUntilLoggedIn(),
                "Login failed for " + who + ". Errors on page: " + loginPage.getErrorText());
        Assert.assertTrue(new DashboardPage(DriverFactory.getDriver()).isUserLoggedIn(),
                "User " + who + " does not appear to be logged in");
    }

    @Then("the login should fail and an error message should be shown")
    public void loginFailsWithError() {
        Assert.assertFalse(loginPage.waitUntilLoggedIn(), "Login unexpectedly succeeded");
        Assert.assertTrue(loginPage.isOnLoginPage(), "User left the login page");
        Assert.assertFalse(loginPage.getErrorText().isBlank(), "No error message was shown");
    }

    @Then("the user should stay on the login page")
    public void staysOnLoginPage() {
        Assert.assertTrue(loginPage.isOnLoginPage(), "User left the login page");
    }

    @Then("the {string} field should show a required-field message")
    public void requiredFieldMessage(String field) {
        String msg = field.equalsIgnoreCase("email")
                ? loginPage.getEmailValidationMessage()
                : loginPage.getPasswordValidationMessage();
        Assert.assertFalse(msg == null || msg.isBlank(), "No required-field message on " + field);
    }

    // ---------- Links ----------
    @When("the user clicks the forgot password link")
    public void clickForgotPassword() {
        loginPage.clickForgotPassword();
    }

    @When("the user clicks the create free account link")
    public void clickCreateAccount() {
        loginPage.clickCreateAccount();
    }
}
