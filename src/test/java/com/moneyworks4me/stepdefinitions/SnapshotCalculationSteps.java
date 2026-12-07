package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.PortfolioSnapshotPage;
import com.moneyworks4me.utils.NumberUtils;
import io.cucumber.java.en.Then;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Number checks on Snapshot -> Stocks Portfolio (Sector / Market Cap / Company) and Mutual Fund Portfolio.
 * Formulas verified against the live site:
 *   Total Return %  = (Market Value - Invested Value) / Invested Value x 100
 *   Company: Invested = Quantity x Avg. Buy Price, Market Value = Quantity x CMP
 *   Fund:    Invested = Units x Avg. Buy NAV, Market Value = Units x Current NAV, Gain = Market - Invested
 *   Sector (or Market Cap) allocation % + Stock Liquid Amount % = 100
 * Prices / NAVs are shown rounded to 1 decimal, so products are allowed quantity x 0.05 (+ Rs. 1) difference.
 */
public class SnapshotCalculationSteps {

    private PortfolioSnapshotPage page() {
        return new PortfolioSnapshotPage(DriverFactory.getDriver());
    }

    private static double n(Map<String, String> row, String col) {
        return NumberUtils.parseAmount(row.getOrDefault(col, ""));
    }

    // ============================== Groups (sector / marketcap) ==============================
    @Then("every {string} row's Total Return should equal \\(Market Value - Invested Value) \\/ Invested Value")
    public void groupTotalReturn(String pane) {
        List<Map<String, String>> rows = page().getStockGroupRows(pane);
        Assert.assertFalse(rows.isEmpty(), "No rows in " + pane);
        checkTotalReturn(rows);
    }

    private void checkTotalReturn(List<Map<String, String>> rows) {
        SoftAssert soft = new SoftAssert();
        for (Map<String, String> r : rows) {
            double iv = n(r, "Invested Value"), mv = n(r, "Market Value"), shown = n(r, "Total Return");
            if (iv == 0) continue;
            double expected = (mv - iv) / iv * 100;
            soft.assertTrue(Math.abs(shown - expected) <= 0.05,
                    r.get("Name") + ": Total Return " + shown + "% vs calculated " + String.format("%.2f", expected) + "%");
        }
        soft.assertAll();
    }

    @Then("the {string} allocations plus the Stock Liquid Amount % should add up to 100%")
    public void allocationPlusLiquid(String pane) {
        double sum = page().getStockGroupRows(pane).stream().mapToDouble(r -> n(r, "Allocation(%)")).sum();
        double[] liquid = page().getLiquidAmount("Stock");
        double liquidPct = liquid == null ? 0 : liquid[1];
        Assert.assertTrue(Math.abs(sum + liquidPct - 100) <= 0.5,
                pane + " allocations " + String.format("%.2f", sum) + "% + Stock Liquid " + liquidPct + "% = "
                        + String.format("%.2f", sum + liquidPct) + "% (expected 100%)");
    }

    /** Stocks card (e.g. "₹ 4.44 Cr") = sum of Market Value + Stock Liquid Amount. Card is rounded, allow 1 % or Rs. 1 lakh. */
    @Then("the Stocks Portfolio card should equal the {string} Market Value total plus the Stock Liquid Amount")
    public void stocksCard(String pane) {
        double mvTotal = page().getStockGroupRows(pane).stream().mapToDouble(r -> n(r, "Market Value")).sum();
        double[] liquid = page().getLiquidAmount("Stock");
        double expected = mvTotal + (liquid == null ? 0 : liquid[0]);
        double card = page().getAssetCardValue("stocktab");
        Assert.assertTrue(Math.abs(card - expected) <= Math.max(expected * 0.01, 1_00_000),
                "Stocks card " + card + " vs Market Value total " + mvTotal + " + liquid " + (liquid == null ? 0 : liquid[0]));
    }

    @Then("every {string} group should be one of {string}")
    public void groupNamesAllowed(String pane, String allowedCsv) {
        List<String> allowed = Arrays.stream(allowedCsv.split(",")).map(String::trim).toList();
        List<String> names = page().getStockGroupRows(pane).stream().map(r -> r.get("Name")).toList();
        Assert.assertFalse(names.isEmpty(), "No groups in " + pane);
        names.forEach(nm -> Assert.assertTrue(allowed.stream().anyMatch(a -> a.equalsIgnoreCase(nm)),
                "Unexpected group '" + nm + "' in " + pane + "; allowed " + allowed));
    }

    @Then("the {string} Invested Value total should equal the {string} Invested Value total")
    public void investedTotalsMatch(String pane, String otherPane) {
        double total = page().getStockGroupRows(pane).stream().mapToDouble(r -> n(r, "Invested Value")).sum();
        double other = investedTotalOf(otherPane);
        page().groupStocksBy(pane + "-tab");
        Assert.assertTrue(Math.abs(total - other) <= Math.max(other * 0.001, 10),
                pane + " invested total " + total + " vs " + otherPane + " " + other);
    }

    private double investedTotalOf(String pane) {
        page().groupStocksBy(pane + "-tab");
        return page().getStockGroupRows(pane).stream().mapToDouble(r -> n(r, "Invested Value")).sum();
    }

    // ============================== Company view ==============================
    @Then("at least {int} company should be listed in the Company view")
    public void companiesListed(int min) {
        int count = page().getStockCompanyRows().size();
        Assert.assertTrue(count >= min, "Companies listed: " + count);
    }

    @Then("every company's Invested Value should equal Quantity x Avg. Buy Price")
    public void companyInvested() {
        SoftAssert soft = new SoftAssert();
        for (Map<String, String> r : page().getStockCompanyRows()) {
            double q = n(r, "Quantity"), avg = n(r, "Avg. Buy Price"), iv = n(r, "Invested Value");
            soft.assertTrue(Math.abs(iv - q * avg) <= q * 0.05 + 1,
                    r.get("Name") + ": Invested " + iv + " vs " + q + " x " + avg + " = " + Math.round(q * avg));
        }
        soft.assertAll();
    }

    @Then("every company's Market Value should equal Quantity x CMP")
    public void companyMarket() {
        SoftAssert soft = new SoftAssert();
        for (Map<String, String> r : page().getStockCompanyRows()) {
            double q = n(r, "Quantity"), cmp = n(r, "CMP"), mv = n(r, "Market Value");
            soft.assertTrue(Math.abs(mv - q * cmp) <= q * 0.05 + 1,
                    r.get("Name") + ": Market Value " + mv + " vs " + q + " x " + cmp + " = " + Math.round(q * cmp));
        }
        soft.assertAll();
    }

    @Then("every company's Total Return should equal \\(Market Value - Invested Value) \\/ Invested Value")
    public void companyReturn() {
        checkTotalReturn(page().getStockCompanyRows());
    }

    @Then("the Company view Invested Value total should equal the {string} Invested Value total")
    public void companyTotalMatches(String otherPane) {
        double total = page().getStockCompanyRows().stream().mapToDouble(r -> n(r, "Invested Value")).sum();
        double other = investedTotalOf(otherPane);
        page().groupStocksBy("company-tab");
        Assert.assertTrue(Math.abs(total - other) <= Math.max(other * 0.001, 10),
                "Company invested total " + total + " vs " + otherPane + " " + other);
    }

    // ============================== Mutual funds ==============================
    @Then("at least {int} fund should be listed in the Mutual Fund Portfolio")
    public void fundsListed(int min) {
        int count = page().getMutualFundRows().size();
        Assert.assertTrue(count >= min, "Funds listed: " + count);
    }

    @Then("every fund's Invested Value should equal Units x Avg. Buy NAV")
    public void fundInvested() {
        SoftAssert soft = new SoftAssert();
        for (Map<String, String> r : page().getMutualFundRows()) {
            double u = n(r, "Units"), avg = n(r, "Avg. Buy NAV"), iv = n(r, "Invested Value");
            soft.assertTrue(Math.abs(iv - u * avg) <= u * 0.05 + 1,
                    r.get("Name") + ": Invested " + iv + " vs " + u + " x " + avg + " = " + Math.round(u * avg));
        }
        soft.assertAll();
    }

    @Then("every fund's Market Value should equal Units x Current NAV")
    public void fundMarket() {
        SoftAssert soft = new SoftAssert();
        for (Map<String, String> r : page().getMutualFundRows()) {
            double u = n(r, "Units"), nav = n(r, "Current NAV"), mv = n(r, "Market Value");
            soft.assertTrue(Math.abs(mv - u * nav) <= u * 0.05 + 1,
                    r.get("Name") + ": Market Value " + mv + " vs " + u + " x " + nav + " = " + Math.round(u * nav));
        }
        soft.assertAll();
    }

    /** "36,850(9.72%)": gain = Market - Invested (±2), % = gain / Invested (±0.05). */
    @Then("every fund's Overall Gain should equal Market Value - Invested Value with the right percentage")
    public void fundGain() {
        SoftAssert soft = new SoftAssert();
        Pattern pct = Pattern.compile("\\((-?[\\d.]+)%\\)");
        for (Map<String, String> r : page().getMutualFundRows()) {
            double iv = n(r, "Invested Value"), mv = n(r, "Market Value");
            String gainText = r.getOrDefault("Overall Gain", "");
            double gain = NumberUtils.parseAmount(gainText);
            if (mv < iv && gain > 0) gain = -gain; // loss may be shown without a minus sign
            soft.assertTrue(Math.abs(gain - (mv - iv)) <= 2, r.get("Name") + ": gain " + gainText + " vs " + (mv - iv));
            Matcher m = pct.matcher(gainText.replace(" ", ""));
            if (m.find() && iv > 0) {
                double shownPct = Double.parseDouble(m.group(1));
                double expectedPct = (mv - iv) / iv * 100;
                soft.assertTrue(Math.abs(Math.abs(shownPct) - Math.abs(expectedPct)) <= 0.05,
                        r.get("Name") + ": gain % " + shownPct + " vs " + String.format("%.2f", expectedPct));
            }
        }
        soft.assertAll();
    }

    @Then("every fund should show its DeciZen ratings")
    public void fundDeciZen() {
        int rows = page().getMutualFundRows().size();
        SoftAssert soft = new SoftAssert();
        for (int i = 0; i < rows; i++) {
            soft.assertTrue(page().countDeciZenBadges(i) >= 1, "Fund row " + (i + 1) + " has no DeciZen badge");
        }
        soft.assertAll();
    }

    @Then("the fund allocations should not exceed 100%")
    public void fundAllocation() {
        double sum = page().getMutualFundRows().stream().mapToDouble(r -> n(r, "Allocation(%)")).sum();
        Assert.assertTrue(sum > 0 && sum <= 100.5, "Fund allocations add up to " + sum + "%");
    }

    @Then("the MF Liquid Amount should be shown")
    public void mfLiquid() {
        Assert.assertNotNull(page().getLiquidAmount("MF"), "MF Liquid Amount not shown");
    }
}
