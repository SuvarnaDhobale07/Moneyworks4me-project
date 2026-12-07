package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.StockDetailsPage;
import com.moneyworks4me.pages.StockListPage;
import com.moneyworks4me.pages.TopMenu;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class StockListSteps {

    private String openedStock;

    private TopMenu menu() {
        return new TopMenu(DriverFactory.getDriver());
    }

    private StockListPage listPage() {
        return new StockListPage(DriverFactory.getDriver());
    }

    // ---------- Menu ----------
    @When("the user opens the {string} menu")
    public void openMenu(String menu) {
        menu().open(menu);
    }

    @Then("the {string} menu should contain these items:")
    public void menuContains(String menu, List<String> expected) {
        List<String> actual = menu().getItemNames(menu);
        SoftAssert soft = new SoftAssert();
        for (String item : expected) {
            soft.assertTrue(actual.stream().anyMatch(a -> a.equalsIgnoreCase(item)),
                    "'" + item + "' missing from " + menu + " menu. Found: " + actual);
        }
        soft.assertAll();
    }

    @When("the user clicks {string} in the {string} menu")
    public void clickMenuItem(String item, String menu) {
        menu().clickItem(menu, item);
    }

    @Then("the page heading should contain {string}")
    public void headingContains(String expected) {
        if (expected == null || expected.isBlank()) return; // page has no fixed heading (e.g. Market Pulse)
        String heading = listPage().getHeading();
        Assert.assertTrue(heading.toLowerCase().contains(expected.toLowerCase()),
                "Heading '" + heading + "' does not contain '" + expected + "'");
    }

    // ---------- Stock list table ----------
    @Then("the stock list table should be displayed")
    public void tableDisplayed() {
        Assert.assertTrue(listPage().hasStockTable(), "Stock list table not displayed");
    }

    @Then("the stock list should have at least {int} stocks")
    public void atLeastRows(int min) {
        List<String> names = listPage().getStockNames();
        Assert.assertTrue(names.size() >= min, "Expected at least " + min + " stocks but found " + names.size());
    }

    @Then("the stock list table should have these columns:")
    public void tableColumns(List<String> expected) {
        List<String> actual = listPage().getColumnNames();
        SoftAssert soft = new SoftAssert();
        for (String col : expected) {
            // "CMP|LTP" = either name is fine (pages differ)
            List<String> options = List.of(col.split("\\|"));
            soft.assertTrue(actual.stream().anyMatch(a -> options.stream().anyMatch(o -> a.equalsIgnoreCase(o.trim()))),
                    "Column '" + col + "' missing. Columns: " + actual);
        }
        soft.assertAll();
    }

    @When("the user opens stock number {int} from the list")
    public void openStockFromList(int row) {
        openedStock = listPage().openStock(row);
    }

    @Then("the stock analysis page for that stock should open")
    public void stockAnalysisOpens() {
        StockDetailsPage page = new StockDetailsPage(DriverFactory.getDriver()).waitForPage();
        String title = page.getCompanyTitle().toLowerCase();
        // list shows "Bharat Electronics Ltd", page shows "Bharat Electronics Ltd (BEL)" - compare first word
        String firstWord = openedStock.toLowerCase().split("\\s+")[0];
        Assert.assertTrue(title.contains(firstWord), "Opened '" + openedStock + "' but page shows '" + title + "'");
        Assert.assertTrue(page.getCurrentPrice() > 0, "No current price on stock page");
    }

    @Then("the page should link to at least {int} stocks")
    public void linksToStocks(int min) {
        int count = listPage().countStockLinks();
        Assert.assertTrue(count >= min, "Only " + count + " stock links found");
    }
}
