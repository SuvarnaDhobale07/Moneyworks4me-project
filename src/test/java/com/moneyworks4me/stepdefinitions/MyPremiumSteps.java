package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.OmegaDashboardPage;
import com.moneyworks4me.pages.SapphirePortfolioPage;
import com.moneyworks4me.pages.StockDetailsPage;
import com.moneyworks4me.pages.TopMenu;
import com.moneyworks4me.utils.TestDataReader.User;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.Arrays;
import java.util.List;

public class MyPremiumSteps {

    private String sapphireStock;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private OmegaDashboardPage omega() {
        return new OmegaDashboardPage(driver());
    }

    private SapphirePortfolioPage sapphire() {
        return new SapphirePortfolioPage(driver());
    }

    // ===================== Menu =====================
    /**
     * Each expected plan of the logged-in user (users.json) must match a My Premium item: all words of the plan
     * appear in the item name, e.g. "Sapphire Concentrated" -> "Sapphire Concentrated Portfolio".
     */
    @Then("the My Premium menu should list every plan of the user")
    public void menuListsPlans() {
        User user = ScenarioContext.getUser();
        List<String> items = new TopMenu(driver()).getItemNames("My Premium");
        SoftAssert soft = new SoftAssert();
        for (String plan : user.expectedPlans()) {
            boolean found = items.stream().anyMatch(i ->
                    Arrays.stream(plan.toLowerCase().split("\\s+")).allMatch(w -> i.toLowerCase().contains(w)));
            soft.assertTrue(found, user.key() + ": plan '" + plan + "' not in My Premium menu " + items);
        }
        soft.assertAll();
    }

    // ===================== Omega =====================
    @Then("the Omega page heading should contain {string}")
    public void omegaHeading(String text) {
        Assert.assertTrue(omega().waitForPage().getHeading().contains(text), "Heading: " + omega().getHeading());
    }

    @Then("the Omega risk profile and portfolio networth should be shown")
    public void omegaRiskNetworth() {
        String risk = omega().getRiskProfileText();
        String worth = omega().getNetworthText();
        Assert.assertTrue(risk.length() > "Risk Profile".length(), "Risk profile not shown: '" + risk + "'");
        Assert.assertTrue(worth.contains("₹") && worth.matches(".*\\d.*"), "Networth not shown: '" + worth + "'");
    }

    @Then("the Omega net cash required should be shown")
    public void omegaNetCash() {
        Assert.assertTrue(omega().isNetCashShown(), "Net Cash Required not shown");
    }

    @Then("the Omega summary table should have the columns:")
    public void omegaColumns(List<String> expected) {
        Assert.assertEquals(omega().getSummaryColumns(), expected);
    }

    /** Row: Action | Stocks (No.) | Mutual Funds (No.) | Gold | Total. Amounts are rounded, allow ₹2. */
    @Then("the Omega {string} total should equal stocks + mutual funds + gold")
    public void omegaTotal(String action) {
        List<String> row = omega().getSummaryRow(action);
        Assert.assertEquals(row.size(), 5, action + " row: " + row);
        double stocks = omega().amount(row.get(1)), mf = omega().amount(row.get(2)), gold = omega().amount(row.get(3));
        double total = omega().amount(row.get(4));
        Assert.assertTrue(Math.abs(total - (stocks + mf + gold)) <= 2,
                action + ": total " + total + " vs stocks+mf+gold " + (stocks + mf + gold) + " (row " + row + ")");
    }

    @Then("the Omega page should show the sections:")
    public void omegaSections(List<String> sections) {
        SoftAssert soft = new SoftAssert();
        sections.forEach(s -> soft.assertTrue(omega().hasSection(s), "Section missing: " + s));
        soft.assertAll();
    }

    @Then("the Omega RAD Report link should be shown")
    public void radLink() {
        Assert.assertTrue(omega().waitForPage().isRadReportLinkPresent(), "RAD Report link missing");
    }

    @When("the user opens the Omega RAD Report")
    public void openRad() {
        omega().openRadReport();
    }

    // ===================== Sapphire =====================
    @Then("the Sapphire page title should be {string}")
    public void sapphireTitle(String title) {
        Assert.assertEquals(sapphire().waitForPage().getTitle(), title);
    }

    @Then("the Sapphire page should have BUY, Hold and SELL sections")
    public void sapphireSections() {
        SoftAssert soft = new SoftAssert();
        for (String s : List.of("BUY", "Hold", "SELL")) soft.assertTrue(sapphire().hasSection(s), "Section missing: " + s);
        soft.assertAll();
    }

    @Then("the Sapphire {string} table should have the columns:")
    public void sapphireColumns(String section, List<String> expected) {
        List<String> actual = sapphire().getColumns(section);
        SoftAssert soft = new SoftAssert();
        expected.forEach(c -> soft.assertTrue(actual.stream().anyMatch(a -> a.equalsIgnoreCase(c.trim())),
                section + " column '" + c + "' missing: " + actual));
        soft.assertAll();
    }

    @Then("the Sapphire {string} list should have at least {int} stock")
    public void sapphireRows(String section, int min) {
        int n = sapphire().getStockRows(section).size();
        Assert.assertTrue(n >= min, section + " has " + n + " stocks");
    }

    /** Return(%) = (Current - Trigger) / Trigger x 100. Prices on screen are rounded, so allow 0.5 points. */
    @Then("every Sapphire {string} return should equal \\(current price - trigger price) \\/ trigger price")
    public void sapphireReturns(String section) {
        SoftAssert soft = new SoftAssert();
        for (WebElement row : sapphire().getStockRows(section)) {
            double trigger = sapphire().number(section, row, "Trigger Price");
            double current = sapphire().number(section, row, "Current Price");
            double shown = sapphire().number(section, row, "Return");
            if (trigger == 0) continue;
            double expected = (current - trigger) / trigger * 100;
            soft.assertTrue(Math.abs(shown - expected) <= 0.5,
                    sapphire().stockName(row) + ": return " + shown + "% vs calculated " + String.format("%.2f", expected) + "%");
        }
        soft.assertAll();
    }

    @Then("the Sapphire {string} allocation should not exceed 100%")
    public void sapphireAllocation(String section) {
        double sum = sapphire().getStockRows(section).stream()
                .mapToDouble(r -> sapphire().number(section, r, "Allocation")).sum();
        Assert.assertTrue(sum > 0 && sum <= 100.5, section + " allocation adds up to " + sum + "%");
    }

    @Then("the Build Order Now button should be present")
    public void buildOrder() {
        Assert.assertTrue(sapphire().isBuildOrderPresent(), "Build Order Now missing");
    }

    @When("the user ticks BUY stock {int} on the Sapphire page")
    public void tickBuy(int n) {
        sapphire().waitForPage();
        sapphire().tickBuyRow(sapphire().getStockRows("BUY").get(n - 1));
    }

    @Then("BUY stock {int} should be ticked on the Sapphire page")
    public void buyTicked(int n) {
        Assert.assertTrue(sapphire().isBuyRowTicked(sapphire().getStockRows("BUY").get(n - 1)), "Not ticked");
    }

    @When("the user opens BUY stock {int} on the Sapphire page")
    public void openBuy(int n) {
        WebElement row = sapphire().getStockRows("BUY").get(n - 1);
        sapphireStock = sapphire().stockName(row);
        sapphire().openStock(row);
    }

    @Then("the stock analysis page for the Sapphire stock should open")
    public void sapphireStockOpens() {
        StockDetailsPage page = new StockDetailsPage(driver()).waitForPage();
        String first = sapphireStock.toLowerCase().split("\\s+")[0];
        Assert.assertTrue(page.getCompanyTitle().toLowerCase().contains(first),
                "Opened '" + sapphireStock + "' but page shows '" + page.getCompanyTitle() + "'");
    }
}
