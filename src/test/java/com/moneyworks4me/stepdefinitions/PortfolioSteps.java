package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.PortfolioRiskPage;
import com.moneyworks4me.pages.PortfolioSnapshotPage;
import com.moneyworks4me.pages.PortfolioVerdictPage;
import com.moneyworks4me.pages.StockDetailsPage;
import com.moneyworks4me.pages.WatchlistPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class PortfolioSteps {

    private String verdictTitleBefore;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private PortfolioSnapshotPage snapshot() {
        return new PortfolioSnapshotPage(driver()).waitForPage();
    }

    // ===================== My Portfolio =====================
    @Then("the portfolio page title should be {string}")
    public void portfolioTitle(String expected) {
        Assert.assertEquals(snapshot().getPageTitle(), expected);
    }

    @Then("these portfolio asset cards should be displayed with a value:")
    public void assetCards(List<List<String>> cards) {
        PortfolioSnapshotPage page = snapshot();
        SoftAssert soft = new SoftAssert();
        for (List<String> card : cards) {
            String id = card.get(0), name = card.get(1);
            soft.assertTrue(page.isAssetCardDisplayed(id), name + " card not displayed");
            String text = page.getAssetCardText(id);
            soft.assertTrue(text.toLowerCase().contains(name.toLowerCase()), id + " card text: " + text);
            soft.assertTrue(text.contains("₹"), name + " card has no ₹ value: " + text);
        }
        soft.assertAll();
    }

    @Then("the portfolio sub tabs should be:")
    public void subTabs(List<String> expected) {
        Assert.assertEquals(snapshot().getSubTabNames(), expected);
    }

    @Then("the portfolio dropdown should contain {string}")
    public void dropdownContains(String option) {
        List<String> options = snapshot().getPortfolioOptions();
        Assert.assertTrue(options.contains(option), "Options: " + options);
    }

    @When("the user selects {string} in the portfolio dropdown")
    public void selectPortfolio(String option) {
        snapshot().selectPortfolio(option);
    }

    @Then("the selected portfolio should be {string}")
    public void selectedPortfolio(String expected) {
        Assert.assertEquals(snapshot().getSelectedPortfolio(), expected);
    }

    @When("the user clicks the {string} asset card")
    public void clickAssetCard(String cardId) {
        snapshot().clickAssetCard(cardId);
    }

    @Then("the {string} asset card should be active")
    public void assetCardActive(String cardId) {
        Assert.assertTrue(snapshot().isAssetCardActive(cardId), cardId + " is not active");
    }

    @When("the user opens the {string} portfolio tab")
    public void openPortfolioTab(String tab) {
        snapshot().openSubTab(tab);
    }

    @Then("the active portfolio tab should be {string}")
    public void activePortfolioTab(String tab) {
        Assert.assertEquals(new PortfolioSnapshotPage(driver()).getActiveSubTab(), tab);
    }

    // ===================== Risk =====================
    @Then("the risk page heading should contain {string}")
    public void riskHeading(String text) {
        String h = new PortfolioRiskPage(driver()).waitForPage().getHeading();
        Assert.assertTrue(h.contains(text), "Heading: " + h);
    }

    @Then("these risk charts should be shown:")
    public void riskCharts(List<String> chartIds) {
        PortfolioRiskPage page = new PortfolioRiskPage(driver());
        SoftAssert soft = new SoftAssert();
        for (String id : chartIds) {
            soft.assertTrue(page.isChartPresent(id), "Chart missing: " + id);
            soft.assertTrue(page.isChartRendered(id), "Chart empty: " + id);
        }
        soft.assertAll();
    }

    // ===================== Watchlist =====================
    @Then("the watchlist heading should be {string}")
    public void watchlistHeading(String expected) {
        Assert.assertEquals(new WatchlistPage(driver()).waitForPage().getHeading(), expected);
    }

    @Then("the add-to-watchlist search box should be displayed")
    public void watchlistSearchShown() {
        Assert.assertTrue(new WatchlistPage(driver()).isAddSearchDisplayed(), "Add-to-watchlist search box missing");
    }

    @Then("the watchlist table should have these columns:")
    public void watchlistColumns(List<String> expected) {
        List<String> actual = new WatchlistPage(driver()).getColumnNames();
        SoftAssert soft = new SoftAssert();
        for (String col : expected) {
            soft.assertTrue(actual.stream().anyMatch(a -> a.equalsIgnoreCase(col.trim())),
                    "Column '" + col + "' missing. Columns: " + actual);
        }
        soft.assertAll();
    }

    @When("the user groups the watchlist by {string}")
    public void groupWatchlist(String radioId) {
        new WatchlistPage(driver()).groupBy(radioId);
    }

    @Then("the watchlist group {string} should be selected")
    public void groupSelected(String radioId) {
        Assert.assertTrue(new WatchlistPage(driver()).isGroupSelected(radioId), radioId + " not selected");
    }

    @Given("{string} is not in the watchlist")
    public void ensureNotInWatchlist(String stock) {
        WatchlistPage page = new WatchlistPage(driver()).open();
        if (page.containsStock(stock)) {
            page.removeStock(stock);
        }
        driver().get(com.moneyworks4me.utils.ConfigReader.get("baseUrl"));
    }

    @When("the user adds the stock to the watchlist")
    public void addToWatchlist() {
        new StockDetailsPage(driver()).waitForPage().clickAddToWatchlist();
    }

    @Then("the watchlist should contain {string}")
    public void watchlistContains(String stock) {
        WatchlistPage page = new WatchlistPage(driver()).open();
        Assert.assertTrue(page.containsStock(stock), stock + " not in watchlist: " + page.getStockNames());
    }

    @When("the user removes {string} from the watchlist")
    public void removeFromWatchlist(String stock) {
        new WatchlistPage(driver()).open().removeStock(stock);
    }

    @Then("the watchlist should not contain {string}")
    public void watchlistNotContains(String stock) {
        WatchlistPage page = new WatchlistPage(driver()).open();
        Assert.assertFalse(page.containsStock(stock), stock + " is still in watchlist");
    }

    // ===================== Portfolio Verdict =====================
    @Then("the verdict report title should contain {string}")
    public void verdictTitle(String text) {
        String title = new PortfolioVerdictPage(driver()).waitForReport().getReportTitle();
        Assert.assertTrue(title.contains(text), "Report title: " + title);
    }

    @Then("the verdict table of contents should be displayed")
    public void verdictToc() {
        Assert.assertTrue(new PortfolioVerdictPage(driver()).isTableOfContentsDisplayed(), "Table of contents missing");
    }

    @Then("the verdict aspect table should have at least {int} rows")
    public void verdictAspects(int min) {
        int rows = new PortfolioVerdictPage(driver()).getAspectRowCount();
        Assert.assertTrue(rows >= min, "Aspect table has " + rows + " rows");
    }

    @Then("the verdict page should contain these sections:")
    public void verdictSections(List<String> sections) {
        PortfolioVerdictPage page = new PortfolioVerdictPage(driver());
        SoftAssert soft = new SoftAssert();
        sections.forEach(s -> soft.assertTrue(page.hasSection(s.trim()), "Section missing: " + s));
        soft.assertAll();
    }

    @Then("the Download Report button should be present")
    public void downloadReportPresent() {
        Assert.assertTrue(new PortfolioVerdictPage(driver()).isDownloadReportPresent(), "Download Report button missing");
    }

    @Then("the verdict toggle button should be shown")
    public void toggleShown() {
        PortfolioVerdictPage page = new PortfolioVerdictPage(driver()).waitForReport();
        Assert.assertFalse(page.getToggleButtonText().isBlank(), "Toggle button missing");
        verdictTitleBefore = page.getReportTitle();
    }

    @When("the user clicks the verdict toggle button")
    public void clickToggle() {
        new PortfolioVerdictPage(driver()).clickToggle();
    }

    @Then("the verdict report title should change")
    public void titleChanged() {
        String now = new PortfolioVerdictPage(driver()).getReportTitle();
        Assert.assertNotEquals(now, verdictTitleBefore, "Report title did not change");
    }
}
