package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.CalculatorPage;
import com.moneyworks4me.pages.FundComparePage;
import com.moneyworks4me.pages.FundListPage;
import com.moneyworks4me.pages.FundScreenerPage;
import com.moneyworks4me.pages.TopMenu;
import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

public class FundsSteps {

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    // ===================== Menu =====================
    @Then("the {string} link in the {string} menu should point to {string}")
    public void menuLinkPointsTo(String item, String menu, String host) {
        String href = new TopMenu(driver()).getItemHref(menu, item);
        Assert.assertTrue(href.contains(host), item + " link was '" + href + "'");
    }

    @Then("the {string} link in the {string} menu should open in a new tab")
    public void menuLinkNewTab(String item, String menu) {
        Assert.assertEquals(new TopMenu(driver()).getItemTarget(menu, item), "_blank", item + " target");
    }

    // ===================== Fund Screener =====================
    @Then("the fund screener should show results")
    public void screenerShowsResults() {
        Assert.assertFalse(new FundScreenerPage(driver()).waitForResults().getFundNames().isEmpty(), "No funds listed");
    }

    @Then("the {string} count should match the number of funds listed")
    public void fundsFoundMatches(String label) {
        FundScreenerPage page = new FundScreenerPage(driver());
        int shown = page.getFundsFoundCount();
        int listed = page.getFundNames().size();
        Assert.assertTrue(shown > 0, "'" + label + "' count not shown");
        Assert.assertEquals(listed, shown, "'" + label + "' says " + shown + " but table lists " + listed);
    }

    @Then("the fund screener should have fund house filters")
    public void screenerHasFilters() {
        Assert.assertTrue(new FundScreenerPage(driver()).getFundHouseFilterCount() > 5, "Fund house filters missing");
    }

    @Then("the fund screener table should have these columns:")
    public void screenerColumns(List<String> expected) {
        assertColumns(new FundScreenerPage(driver()).getColumnNames(), expected);
    }

    // ===================== Fund list pages =====================
    @Then("the fund list should show at least {int} funds")
    public void fundListAtLeast(int min) {
        FundListPage page = new FundListPage(driver());
        Assert.assertTrue(page.hasFundTable(), "Fund table (#mfTable) not displayed");
        List<String> funds = page.getFundNames();
        Assert.assertTrue(funds.size() >= min, "Expected at least " + min + " funds, found " + funds.size());
    }

    @Then("the fund list should have Direct, Regular and Both plan filters")
    public void planFilters() {
        Assert.assertTrue(new FundListPage(driver()).arePlanFiltersShown(), "Direct/Regular/Both plan filters missing");
    }

    @Then("the fund list table should have these columns:")
    public void fundListColumns(List<String> expected) {
        assertColumns(new FundListPage(driver()).getColumnNames(), expected);
    }

    @Then("the first fund should open its fund analysis page")
    public void firstFundOpens() {
        String fund = new FundListPage(driver()).openFund(1);
        WaitUtils.urlContains(driver(), "fund-analysis");
        String h1 = WaitUtils.visible(driver(), By.tagName("h1")).getText().toLowerCase();
        String firstWord = fund.toLowerCase().split("\\s+")[0];
        Assert.assertTrue(h1.contains(firstWord), "Opened '" + fund + "' but page heading is '" + h1 + "'");
    }

    // ===================== Fund Compare =====================
    @Then("the Fund 1 and Fund 2 search boxes should be displayed")
    public void compareBoxesShown() {
        Assert.assertTrue(new FundComparePage(driver()).areFundInputsDisplayed(), "Fund search boxes not displayed");
    }

    @When("the user selects fund {int} {string} by typing {string}")
    public void selectFund(int slot, String option, String typed) {
        FundComparePage page = new FundComparePage(driver()).selectFund(slot, typed, option);
        Assert.assertEquals(page.getSelectedFund(slot), option, "Fund " + slot + " not selected");
    }

    @When("the user clicks Compare")
    public void clickCompare() {
        new FundComparePage(driver()).clickCompare();
    }

    @Then("the comparison should show {string} and {string}")
    public void comparisonShows(String fund1, String fund2) {
        List<String> funds = new FundComparePage(driver()).getComparedFunds();
        Assert.assertTrue(funds.contains(fund1) && funds.contains(fund2), "Compared funds: " + funds);
    }

    @Then("the comparison should have values for both funds in these rows:")
    public void comparisonRows(List<String> rows) {
        FundComparePage page = new FundComparePage(driver());
        SoftAssert soft = new SoftAssert();
        for (String row : rows) {
            List<String> values = page.getRowValues(row);
            soft.assertEquals(values.size(), 2, row + " should have 2 values: " + values);
            values.forEach(v -> soft.assertFalse(v.isBlank() || v.equals("-"), row + " has an empty value: " + values));
        }
        soft.assertAll();
    }

    // ===================== Calculators =====================
    @Then("the calculator input {string} should be {string}")
    public void calculatorInputIs(String id, String expected) {
        Assert.assertEquals(new CalculatorPage(driver()).getInputValue(id), expected, id);
    }

    @When("the user sets calculator input {string} to {string}")
    public void setCalculatorInput(String id, String value) {
        new CalculatorPage(driver()).setInput(id, value);
    }

    /** Future value of a monthly SIP (payment at start of each month): P × ((1+i)^n − 1) / i × (1+i) */
    @Then("the SIP result should match the SIP formula")
    public void sipMatchesFormula() {
        CalculatorPage calc = new CalculatorPage(driver());
        double p = Double.parseDouble(calc.getInputValue("monthly-investment-in"));
        double i = Double.parseDouble(calc.getInputValue("expected-returns-in")) / 12 / 100;
        int n = Integer.parseInt(calc.getInputValue("time-period-in")) * 12;
        double expectedTotal = p * ((Math.pow(1 + i, n) - 1) / i) * (1 + i);
        double expectedInvested = p * n;

        double total = NumberUtils.parseAmount(calc.getSummaryValue());
        double invested = NumberUtils.parseAmount(calc.getTileValue("Total Investment"));
        double returns = NumberUtils.parseAmount(calc.getTileValue("Est. Returns"));

        SoftAssert soft = new SoftAssert();
        soft.assertTrue(NumberUtils.closeTo(total, expectedTotal, 0.5),
                "Total amount " + total + " vs expected " + Math.round(expectedTotal));
        soft.assertTrue(NumberUtils.closeTo(invested, expectedInvested, 0.5),
                "Total investment " + invested + " vs expected " + expectedInvested);
        soft.assertTrue(NumberUtils.closeTo(returns, expectedTotal - expectedInvested, 1.0),
                "Est. returns " + returns + " vs expected " + Math.round(expectedTotal - expectedInvested));
        soft.assertAll();
    }

    /** CAGR = (final / initial)^(1 / years) − 1 */
    @Then("the CAGR result should match the CAGR formula")
    public void cagrMatchesFormula() {
        CalculatorPage calc = new CalculatorPage(driver());
        double initial = Double.parseDouble(calc.getInputValue("initial-investment"));
        double fin = Double.parseDouble(calc.getInputValue("final-investment"));
        double years = Double.parseDouble(calc.getInputValue("cagr-duration"));
        double expected = (Math.pow(fin / initial, 1 / years) - 1) * 100;
        double shown = NumberUtils.parseAmount(calc.getSummaryValue());
        Assert.assertTrue(Math.abs(shown - expected) <= 0.02,
                String.format("CAGR shown %.2f%% vs expected %.2f%%", shown, expected));
        double gain = NumberUtils.parseAmount(calc.getTileValue("Absolute Gain"));
        Assert.assertTrue(NumberUtils.closeTo(gain, fin - initial, 0.5), "Absolute gain " + gain + " vs " + (fin - initial));
    }

    @Then("the retirement readiness status should be shown")
    public void readinessShown() {
        Assert.assertFalse(new CalculatorPage(driver()).getRetirementReadiness().isBlank(), "Readiness badge missing");
    }

    @Then("the shortfall should equal corpus required minus corpus accumulated")
    public void shortfallMatches() {
        CalculatorPage calc = new CalculatorPage(driver());
        double required = NumberUtils.parseAmount(calc.getLabelValue("Corpus Required"));
        double accumulated = NumberUtils.parseAmount(calc.getLabelValue("Corpus Accumulated"));
        String shortfallText = calc.getLabelValue("Shortfall");
        Assert.assertTrue(required > 0 && accumulated > 0,
                "Corpus values missing: required=" + required + " accumulated=" + accumulated);
        if (required <= accumulated) return; // surplus - no shortfall to check
        double shortfall = NumberUtils.parseAmount(shortfallText);
        // each value is rounded to 0.01 Crore on screen, so allow 0.02 Crore
        Assert.assertTrue(Math.abs(shortfall - (required - accumulated)) <= 2_00_000,
                "Shortfall " + shortfallText + " vs required-accumulated " + (required - accumulated));
    }

    /** Expense at retirement = today's expense × (1 + inflation)^(retirement age − current age) */
    @Then("the monthly expense at retirement should include inflation")
    public void expenseAtRetirement() {
        CalculatorPage calc = new CalculatorPage(driver());
        double expense = Double.parseDouble(calc.getInputValue("monthly-expenses-in"));
        double inflation = Double.parseDouble(calc.getInputValue("inflation-rate-in")) / 100;
        int years = Integer.parseInt(calc.getInputValue("retirement-age-in")) - Integer.parseInt(calc.getInputValue("current-age-in"));
        double expected = expense * Math.pow(1 + inflation, years);
        double shown = NumberUtils.parseAmount(calc.getLabelValue("Monthly expense at retirement"));
        Assert.assertTrue(NumberUtils.closeTo(shown, expected, 1.0),
                "Expense at retirement " + shown + " vs expected " + Math.round(expected));
    }

    // ===================== helpers =====================
    private void assertColumns(List<String> actual, List<String> expected) {
        SoftAssert soft = new SoftAssert();
        for (String col : expected) {
            soft.assertTrue(actual.stream().anyMatch(a -> a.equalsIgnoreCase(col)),
                    "Column '" + col + "' missing. Columns: " + actual);
        }
        soft.assertAll();
    }
}
