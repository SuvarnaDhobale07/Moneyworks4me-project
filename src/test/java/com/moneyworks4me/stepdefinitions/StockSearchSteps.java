package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.SearchComponent;
import com.moneyworks4me.pages.StockDetailsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class StockSearchSteps {

    private SearchComponent search;
    private StockDetailsPage stockPage;

    private SearchComponent search() {
        if (search == null) search = new SearchComponent(DriverFactory.getDriver());
        return search;
    }

    // ---------- Search ----------
    @When("the user opens the search box")
    public void openSearchBox() {
        search().openSearch();
    }

    @Then("the search popup should be displayed")
    public void searchPopupDisplayed() {
        Assert.assertTrue(search().isSearchPopupDisplayed(), "Search popup did not open");
    }

    @When("the user searches for {string}")
    public void searchFor(String term) {
        search().openSearch().search(term);
    }

    @Then("the search results should contain {string}")
    public void resultsContain(String stock) {
        List<String> names = search().getResultNames();
        Assert.assertTrue(names.stream().anyMatch(n -> n.toLowerCase().contains(stock.toLowerCase())),
                "'" + stock + "' not found in results " + names);
    }

    @Then("the results should be under the {string} heading")
    public void resultsHeading(String heading) {
        List<String> headings = search().getResultHeadings();
        Assert.assertTrue(headings.stream().anyMatch(h -> h.equalsIgnoreCase(heading)),
                "Heading '" + heading + "' not found. Headings: " + headings);
    }

    /** Funds and merged/delisted stocks in the list have no price, so only the searched stock is checked. */
    @Then("the {string} result should show a price")
    public void resultHasPrice(String stock) {
        List<String> names = search().getResultNames();
        List<String> prices = search().getResultPrices();
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).toLowerCase().contains(stock.toLowerCase()) && !names.get(i).contains("(Merged)")) {
                Assert.assertTrue(prices.get(i).matches(".*\\d.*"), "'" + names.get(i) + "' has no price");
                return;
            }
        }
        Assert.fail("'" + stock + "' not found in results " + names);
    }

    @Then("the search should return at least {int} stocks")
    public void atLeastNResults(int min) {
        List<String> names = search().getResultNames();
        Assert.assertTrue(names.size() >= min, "Expected at least " + min + " results but got " + names);
    }

    @Then("no stock results should be shown")
    public void noResults() {
        Assert.assertFalse(search().hasResults(), "Unexpected results: " + search().getResultNames());
    }

    @When("the user selects {string} from the results")
    public void selectResult(String stock) {
        search().selectResult(stock);
        stockPage = new StockDetailsPage(DriverFactory.getDriver()).waitForPage();
    }

    // ---------- Stock details ----------
    @Then("the stock details page should open for {string}")
    public void detailsPageFor(String stock) {
        String title = stockPage.getCompanyTitle();
        Assert.assertTrue(title.toLowerCase().contains(stock.toLowerCase()),
                "Page title '" + title + "' does not contain '" + stock + "'");
    }

    @Then("the NSE code should be {string}")
    public void nseCode(String nse) {
        Assert.assertEquals(stockPage.getCode("NSE"), nse, "NSE code");
    }

    @Then("the current price should be greater than {int}")
    public void priceGreaterThan(int min) {
        double price = stockPage.getCurrentPrice();
        Assert.assertTrue(price > min, "Current price was " + price);
    }

    @Then("the {string}, {string} and {string} ratings should be shown")
    public void ratingsShown(String r1, String r2, String r3) {
        SoftAssert soft = new SoftAssert();
        for (String card : List.of(r1, r2, r3)) {
            soft.assertFalse(stockPage.getRating(card).isBlank(), card + " rating is missing");
        }
        soft.assertAll();
    }

    @Then("the Add to Watchlist button should be present")
    public void watchlistButton() {
        Assert.assertTrue(stockPage.isWatchlistButtonPresent(), "Add to Watchlist button missing");
    }

    @Then("the Add to Watchlist and Add to Portfolio buttons should be present")
    public void watchlistPortfolioButtons() {
        Assert.assertTrue(stockPage.isWatchlistButtonPresent(), "Add to Watchlist button missing");
        Assert.assertTrue(stockPage.isPortfolioButtonPresent(), "Add to Portfolio button missing");
    }

    @Then("the stock page should contain these sections:")
    public void pageHasSections(List<String> sections) {
        SoftAssert soft = new SoftAssert();
        for (String s : sections) {
            soft.assertTrue(stockPage.hasSection(s), "Section missing: " + s);
        }
        soft.assertAll();
    }
}
