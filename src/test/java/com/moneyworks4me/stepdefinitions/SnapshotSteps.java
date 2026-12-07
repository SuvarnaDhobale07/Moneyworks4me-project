package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.PortfolioSnapshotPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

/** Snapshot steps. Card / dropdown / sub-tab steps shared with 07_Portfolio live in PortfolioSteps. */
public class SnapshotSteps {

    private int openDetailsBefore;

    private PortfolioSnapshotPage page() {
        return new PortfolioSnapshotPage(DriverFactory.getDriver());
    }

    @Then("the XIRR value should be shown")
    public void xirrShown() {
        String xirr = page().getXirrText();
        Assert.assertTrue(xirr.startsWith("XIRR") && xirr.matches(".*\\d.*"), "XIRR not shown: '" + xirr + "'");
    }

    @Then("these snapshot toolbar items should be shown:")
    public void toolbarItems(List<String> items) {
        SoftAssert soft = new SoftAssert();
        items.forEach(i -> soft.assertTrue(page().isToolbarItemPresent(i), "Toolbar item missing: " + i));
        soft.assertAll();
    }

    @Then("the {string} asset card should be displayed")
    public void cardDisplayed(String cardId) {
        Assert.assertTrue(page().isAssetCardDisplayed(cardId), cardId + " card not displayed");
    }

    @Then("the {string} section should be shown")
    public void sectionShown(String sectionId) {
        Assert.assertTrue(page().isSectionVisible(sectionId), "Section #" + sectionId + " not shown");
    }

    @Then("the {string} section should have these columns:")
    public void sectionColumns(String sectionId, List<String> expected) {
        List<String> actual = page().getSectionColumns(sectionId);
        SoftAssert soft = new SoftAssert();
        expected.forEach(c -> soft.assertTrue(actual.stream().anyMatch(a -> a.equalsIgnoreCase(c.trim())),
                "Column '" + c + "' missing in #" + sectionId + ". Columns: " + actual));
        soft.assertAll();
    }

    @Then("the {string} section should list these groups:")
    public void sectionGroups(String sectionId, List<String> expected) {
        List<String> groups = page().getGroupNames(sectionId);
        SoftAssert soft = new SoftAssert();
        expected.forEach(g -> soft.assertTrue(groups.stream().anyMatch(a -> a.equalsIgnoreCase(g.trim())),
                "Group '" + g + "' missing. Groups: " + groups));
        soft.assertAll();
    }

    @Then("the {string} section should list at least {int} group")
    public void atLeastGroups(String sectionId, int min) {
        List<String> groups = page().getGroupNames(sectionId);
        Assert.assertTrue(groups.size() >= min, "#" + sectionId + " groups: " + groups);
    }

    @Then("the {string} section should list at least {int} holding")
    public void atLeastHoldings(String sectionId, int min) {
        int rows = page().getHoldingRows(sectionId).size();
        Assert.assertTrue(rows >= min, "#" + sectionId + " has " + rows + " holding rows");
    }

    /** Each group's allocation % is rounded on screen, so allow ±1.5 %. */
    @Then("the allocation of the {string} groups should add up to 100%")
    public void allocationAddsUp(String sectionId) {
        double sum = page().sumGroupAllocation(sectionId);
        Assert.assertTrue(Math.abs(sum - 100) <= 1.5, "Allocation in #" + sectionId + " adds up to " + sum + "%");
    }

    @Then("opening the first group in {string} should show its holdings")
    public void openFirstGroup(String sectionId) {
        Assert.assertTrue(page().expandFirstGroup(sectionId), "First group in #" + sectionId + " did not open");
    }

    @When("the user clicks Show All on the snapshot")
    public void showAll() {
        openDetailsBefore = page().countOpenDetails("totalportfolio");
        page().clickShowAll();
    }

    @Then("more groups should be open in {string} than before")
    public void moreOpen(String sectionId) {
        int now = page().countOpenDetails(sectionId);
        Assert.assertTrue(now > openDetailsBefore, "Open groups before " + openDetailsBefore + ", after Show All " + now);
    }

    @When("the user clicks Hide All on the snapshot")
    public void hideAll() {
        page().clickHideAll();
    }

    @Then("the groups in {string} should be closed again")
    public void closedAgain(String sectionId) {
        int now = page().countOpenDetails(sectionId);
        Assert.assertTrue(now <= openDetailsBefore, "Groups still open after Hide All: " + now);
    }

    @When("the user groups the stock holdings by {string}")
    public void groupStocks(String tabId) {
        page().groupStocksBy(tabId);
    }

    @Then("the {string} stock grouping should be active")
    public void groupingActive(String tabId) {
        Assert.assertTrue(page().isStockGroupActive(tabId), tabId + " not active");
    }

    @Then("the portfolio dropdown should have at least {int} options")
    public void dropdownCount(int min) {
        List<String> options = page().getPortfolioOptions();
        Assert.assertTrue(options.size() >= min, "Only " + options.size() + " portfolios");
    }

    @When("the user clicks the Portfolio Verdict link on the snapshot")
    public void clickVerdict() {
        page().clickPortfolioVerdictLink();
    }
}
