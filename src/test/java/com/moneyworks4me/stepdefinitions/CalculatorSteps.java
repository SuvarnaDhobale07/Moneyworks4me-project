package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.CalculatorPage;
import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.NumberUtils;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

/** FD, Lumpsum, RD, PPF and Reverse CAGR calculators (SIP, CAGR and Retirement are in FundsSteps). */
public class CalculatorSteps {

    private CalculatorPage calc() {
        return new CalculatorPage(DriverFactory.getDriver());
    }

    private double input(String id) {
        return Double.parseDouble(calc().getInputValue(id));
    }

    /** Opens e.g. "fd" -> /calculators/fd-calculator */
    @When("the user opens the {string} calculator")
    public void openCalculator(String slug) {
        DriverFactory.getDriver().get(ConfigReader.get("baseUrl") + "/calculators/" + slug + "-calculator");
        SiteSteps.waitForHeading(DriverFactory.getDriver());
    }

    @When("the user chooses {string} compounding")
    public void chooseCompounding(String frequency) {
        calc().chooseSegment(frequency);
    }

    @Then("the selected compounding should be {string}")
    public void selectedCompounding(String expected) {
        Assert.assertEquals(calc().getActiveSegment(), expected, "Active compounding");
    }

    /** FD maturity = P × (1 + r/m)^(m × years), m = compounding periods per year. */
    @Then("the FD result should match the FD formula")
    public void fdMatchesFormula() {
        double p = input("fd-investment-in");
        double r = input("fd-rate-in") / 100;
        double years = input("fd-tenure-in");
        int m = switch (calc().getActiveSegment()) {
            case "Half-Yearly" -> 2;
            case "Quarterly" -> 4;
            case "Monthly" -> 12;
            default -> 1;
        };
        double maturity = p * Math.pow(1 + r / m, m * years);
        assertResult("Maturity amount", maturity, "Total Investment", p, "Total Interest", maturity - p);
    }

    /** Lumpsum future value = P × (1 + r)^years. */
    @Then("the Lumpsum result should match the Lumpsum formula")
    public void lumpsumMatchesFormula() {
        double p = input("investment-amount-in");
        double r = input("expected-returns-in") / 100;
        double years = input("time-period-in");
        double total = p * Math.pow(1 + r, years);
        assertResult("Total amount", total, "Total Investment", p, "Est. Returns", total - p);
    }

    /** RD maturity with quarterly compounding (Indian bank method): Σ P × (1 + r/4)^(k/3), k = 1..months. */
    @Then("the RD result should match the RD formula")
    public void rdMatchesFormula() {
        double p = input("rd-monthly-in");
        double r = input("rd-rate-in") / 100;
        int months = (int) input("rd-tenure-in");
        double maturity = 0;
        for (int k = 1; k <= months; k++) {
            maturity += p * Math.pow(1 + r / 4, k / 3.0);
        }
        double invested = p * months;
        assertResult("Maturity amount", maturity, "Total Invested", invested, "Interest Earned", maturity - invested);
    }

    /** PPF maturity (deposit at start of each year) = P × ((1 + r)^n − 1) / r × (1 + r). */
    @Then("the PPF result should match the PPF formula")
    public void ppfMatchesFormula() {
        double p = input("ppf-yearly-in");
        double r = input("ppf-rate-in") / 100;
        double n = input("ppf-tenure-in");
        double maturity = p * ((Math.pow(1 + r, n) - 1) / r) * (1 + r);
        double invested = p * n;
        assertResult("Maturity amount", maturity, "Total Investment", invested, "Total Interest", maturity - invested);
    }

    /** Reverse CAGR final value = initial × (1 + cagr)^years; absolute return = gain / initial. */
    @Then("the Reverse CAGR result should match the formula")
    public void reverseCagrMatchesFormula() {
        double initial = input("rcagr-initial");
        double rate = input("rcagr-rate") / 100;
        double years = input("rcagr-duration");
        double fin = initial * Math.pow(1 + rate, years);
        assertResult("Final value", fin, "Invested", initial, "Gain", fin - initial);

        double absReturn = NumberUtils.parseAmount(calc().getTileValue("Absolute Return"));
        double expectedAbs = (fin - initial) / initial * 100;
        Assert.assertTrue(Math.abs(absReturn - expectedAbs) <= 0.2,
                String.format("Absolute return shown %.1f%% vs expected %.1f%%", absReturn, expectedAbs));
    }

    @Then("the calculator result should be shown as {string}")
    public void resultShownAs(String expected) {
        Assert.assertEquals(calc().getSummaryValue(), expected, "Calculator result");
    }

    // ---------------- helper ----------------
    /** Checks the big result and the two tiles under it; on-screen values are rounded, so allow 0.5–1 %. */
    private void assertResult(String heroName, double heroExpected,
                              String tile1, double tile1Expected,
                              String tile2, double tile2Expected) {
        CalculatorPage c = calc();
        double hero = NumberUtils.parseAmount(c.getSummaryValue());
        double t1 = NumberUtils.parseAmount(c.getTileValue(tile1));
        double t2 = NumberUtils.parseAmount(c.getTileValue(tile2));

        SoftAssert soft = new SoftAssert();
        soft.assertTrue(NumberUtils.closeTo(hero, heroExpected, 0.5),
                heroName + " shown " + c.getSummaryValue() + " vs expected " + Math.round(heroExpected));
        soft.assertTrue(NumberUtils.closeTo(t1, tile1Expected, 0.5),
                tile1 + " shown " + c.getTileValue(tile1) + " vs expected " + Math.round(tile1Expected));
        soft.assertTrue(NumberUtils.closeTo(t2, tile2Expected, 1.0),
                tile2 + " shown " + c.getTileValue(tile2) + " vs expected " + Math.round(tile2Expected));
        soft.assertAll();
    }
}
