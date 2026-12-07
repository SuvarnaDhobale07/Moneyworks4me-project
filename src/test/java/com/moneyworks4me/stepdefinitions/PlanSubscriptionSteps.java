package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.DashboardPage;
import com.moneyworks4me.pages.MyAccountPage;
import com.moneyworks4me.pages.MyAccountPage.Subscription;
import com.moneyworks4me.utils.TestDataReader.User;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PlanSubscriptionSteps {

    private MyAccountPage myAccountPage;
    private Scenario scenario;

    @Before
    public void keepScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @When("the user opens Plan Subscription Details on My Account")
    public void openPlanSubscriptionDetails() {
        myAccountPage = new MyAccountPage(DriverFactory.getDriver()).open().openPlanSubscriptionDetails();
        scenario.log("Account type: " + myAccountPage.getAccountType());
        scenario.log("Subscriptions found:\n" + describe(myAccountPage.getSubscriptions()));
    }

    @Then("the account type should match the test data")
    public void accountTypeMatches() {
        String expected = ScenarioContext.getUser().accountType();
        if (expected.isBlank()) return;
        String actual = myAccountPage.getAccountType();
        Assert.assertTrue(actual.toLowerCase().contains(expected.toLowerCase()),
                "Account type: expected '" + expected + "' but was '" + actual + "'");
    }

    @Then("every expected plan should be listed and active")
    public void expectedPlansActive() {
        User user = ScenarioContext.getUser();
        List<Subscription> active = myAccountPage.getActiveSubscriptions();
        List<String> missing = user.expectedPlans().stream()
                .filter(expected -> active.stream().noneMatch(s -> planMatches(s.plan(), expected)))
                .toList();
        Assert.assertTrue(missing.isEmpty(),
                user.key() + ": missing or expired plans " + missing
                        + "\nActive subscriptions on page:\n" + describe(active));
    }

    @Then("every listed subscription should have valid dates")
    public void subscriptionDatesValid() {
        for (Subscription s : myAccountPage.getSubscriptions()) {
            Assert.assertNotNull(s.startDate(), "No/invalid subscription date for " + s.plan());
            Assert.assertNotNull(s.expiryDate(), "No/invalid expiry date for " + s.plan());
            Assert.assertTrue(s.expiryDate().isAfter(s.startDate()),
                    "Expiry is not after start date for " + s.plan());
        }
    }

    @Then("the user should have no active plan subscription")
    public void noActivePlans() {
        List<Subscription> active = myAccountPage.getActiveSubscriptions();
        Assert.assertTrue(active.isEmpty(), "Registered user has active plans:\n" + describe(active));
    }

    @When("the user logs out")
    public void logout() {
        new DashboardPage(DriverFactory.getDriver()).logout();
    }

    @Then("the user should be logged out")
    public void loggedOut() {
        DashboardPage dashboard = new DashboardPage(DriverFactory.getDriver());
        DriverFactory.getDriver().navigate().refresh();
        Assert.assertFalse(dashboard.isUserLoggedIn(), "User still appears logged in after logout");
    }

    /** "Sapphire Concentrated" matches "Sapphire Concentrated Portfolio" (all words, any case). */
    private static boolean planMatches(String actualPlan, String expected) {
        String actual = actualPlan.toLowerCase();
        return Arrays.stream(expected.toLowerCase().split("\\s+")).allMatch(actual::contains);
    }

    private static String describe(List<Subscription> subs) {
        if (subs.isEmpty()) return "  (none)";
        return subs.stream()
                .map(s -> "  - " + s.plan() + " | " + s.startDate() + " -> " + s.expiryDate()
                        + (s.isActive() ? " (active)" : " (expired)"))
                .collect(Collectors.joining("\n"));
    }
}
