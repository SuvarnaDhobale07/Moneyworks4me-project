package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.AddStockTransactionPage;
import com.moneyworks4me.pages.PortfolioSnapshotPage;
import com.moneyworks4me.pages.TransactionsPage;
import com.moneyworks4me.utils.NumberUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Steps for 13_HoldingQuantity.feature (Buy/Sell sequence -> remaining holding, and sell/quantity negatives). */
public class HoldingSteps {

    private String availableToSell;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private AddStockTransactionPage form() {
        return new AddStockTransactionPage(driver());
    }

    private static String today() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
    }

    // ===================== Safety / precondition =====================
    @Given("the test user does not hold {string}")
    public void notHeld(String company) {
        TransactionsPage tp = new TransactionsPage(driver()).open();
        Assert.assertNull(tp.openGroup("Stocks", company),
                "STOP: the test user already has transactions for '" + company + "'. Use a stock the test user does not hold,"
                        + " otherwise holding numbers cannot be checked exactly and clean-up could remove real data.");
    }

    // ===================== Record a sequence =====================
    /**
     * Table: type | quantity | remaining holding. Each row is saved separately (sells are checked against the
     * holding at that moment). Before each Sell, the form's auto-filled "available to sell" must equal the holding.
     */
    @When("the user records these {string} \\/ {string} transactions with demat {string}:")
    public void record(String typed, String suggestion, String demat, List<Map<String, String>> rows) {
        int holding = 0;
        for (Map<String, String> r : rows) {
            String type = r.get("type").trim();
            int qty = Integer.parseInt(r.get("quantity").trim());
            int expectedAfter = Integer.parseInt(r.get("remaining holding").trim());
            int calculated = type.equalsIgnoreCase("Buy") ? holding + qty : holding - qty;
            Assert.assertEquals(expectedAfter, calculated, "Test data error in row " + r + " (holding before was " + holding + ")");

            AddStockTransactionPage f = form().open();
            f.selectCompany(1, typed, suggestion);
            if (type.equalsIgnoreCase("Sell")) {
                String available = f.chooseSellAndWaitForAvailable(1);
                Assert.assertEquals(NumberUtils.parseAmount(available), (double) holding,
                        "Available to sell before '" + type + " " + qty + "'");
                f.enterQuantity(1, String.valueOf(qty));
            } else {
                f.chooseTransactionType(1, "Buy");
                f.enterQuantity(1, String.valueOf(qty));
                f.chooseDemat(1, demat);
            }
            f.clickSave();
            f.handleOmegaDialog("outsideomega");
            try {
                new WebDriverWait(driver(), Duration.ofSeconds(25)).until(d -> !d.getCurrentUrl().contains("/add-stocks"));
            } catch (Exception notSaved) {
                Assert.fail(type + " " + qty + " was not saved. Row error: '" + f.getRowError(1)
                        + "' Qty error: '" + f.getQtyError(1) + "' Alert: '" + f.acceptAlertIfPresent(1) + "'");
            }
            holding = calculated;
        }
    }

    // ===================== Holding checks =====================
    private Map<String, String> holdingRow(String company) {
        PortfolioSnapshotPage snap = new PortfolioSnapshotPage(driver()).open();
        if (!snap.getSelectedPortfolio().equals("Master Portfolio")) snap.selectPortfolio("Master Portfolio");
        return snap.getCompanyHolding(company);
    }

    @Then("the Snapshot should show a holding of {int} for {string}")
    public void snapshotHolding(int expected, String company) {
        Map<String, String> row = holdingRow(company);
        Assert.assertFalse(row.isEmpty(), company + " not shown in Snapshot -> Stocks Portfolio -> Company");
        Assert.assertEquals(NumberUtils.parseAmount(row.get("Quantity")), (double) expected, "Holding of " + company + " " + row);
    }

    @Then("the holding of {string} should still be {int}")
    public void holdingStill(String company, int expected) {
        snapshotHolding(expected, company);
    }

    @Then("the Snapshot invested value of {string} should equal quantity x average buy price")
    public void investedValue(String company) {
        Map<String, String> row = holdingRow(company);
        double qty = NumberUtils.parseAmount(row.get("Quantity"));
        double avg = NumberUtils.parseAmount(row.get("Avg. Buy Price"));
        double invested = NumberUtils.parseAmount(row.get("Invested Value"));
        // avg price is shown rounded to 1 decimal, so allow 0.1 x quantity + Rs. 1
        Assert.assertTrue(Math.abs(invested - qty * avg) <= qty * 0.1 + 1,
                "Invested " + invested + " vs " + qty + " x " + avg + " = " + qty * avg + " " + row);
    }

    /** Table: type | quantity. Order is not checked (the list shows Buys first, then Sells). */
    @Then("today's transaction history of {string} should contain exactly:")
    public void history(String company, List<Map<String, String>> expected) {
        TransactionsPage tp = new TransactionsPage(driver()).open();
        WebElement body = tp.openGroup("Stocks", company);
        Assert.assertNotNull(body, company + " not listed in Transactions");
        List<String> actual = new ArrayList<>();
        for (WebElement row : tp.getTransactionRows(body)) {
            if (!tp.cell(body, row, "Date").equalsIgnoreCase(today())) continue;
            actual.add(tp.cell(body, row, "Trxn. Type") + "|" + (int) tp.cellNumber(body, row, "Qty"));
        }
        List<String> wanted = new ArrayList<>(expected.stream()
                .map(r -> r.get("type").trim() + "|" + Integer.parseInt(r.get("quantity").trim())).toList());
        List<String> sortedActual = new ArrayList<>(actual);
        sortedActual.sort(String::compareTo);
        wanted.sort(String::compareTo);
        Assert.assertEquals(sortedActual, wanted, "Today's history of " + company);
    }

    // ===================== Clean-up =====================
    @When("the user deletes all of today's {string} transactions of {string}")
    public void deleteAllToday(String section, String company) {
        TransactionsPage tp = new TransactionsPage(driver()).open();
        WebElement body = tp.openGroup(section, company);
        if (body == null) return;
        tp.untickAll();
        int ticked = 0;
        for (WebElement row : tp.getTransactionRows(body)) {
            if (tp.cell(body, row, "Date").equalsIgnoreCase(today())) {
                tp.tickRow(row);
                ticked++;
            }
        }
        if (ticked == 0) return;
        tp.clickDeleteSelected();
        String confirm = tp.acceptAlertIfPresent(8);
        Assert.assertTrue(confirm.contains("delete the selected"), "Unexpected pop-up: '" + confirm + "'");
        sleep(4000);
        tp.acceptAlertIfPresent(2);
    }

    @Then("{string} should no longer be listed in {string} transactions")
    public void notListedAnyMore(String company, String section) {
        TransactionsPage tp = new TransactionsPage(driver()).open();
        Assert.assertNull(tp.openGroup(section, company), company + " is still listed after clean-up");
    }

    // ===================== Negatives =====================
    @When("the user starts a {string} of {string} \\/ {string}")
    public void startTransaction(String type, String typed, String suggestion) {
        AddStockTransactionPage f = form().open();
        f.selectCompany(1, typed, suggestion);
        if (type.equalsIgnoreCase("Sell")) {
            availableToSell = f.chooseSellAndWaitForAvailable(1);
        } else {
            f.chooseTransactionType(1, "Buy");
        }
    }

    @Then("the available quantity to sell should be {int}")
    public void available(int expected) {
        Assert.assertEquals(NumberUtils.parseAmount(availableToSell), (double) expected, "Available to sell");
    }

    @Then("the sell quantity error should be {string}")
    public void sellQtyError(String expected) {
        String shown = new WebDriverWait(driver(), Duration.ofSeconds(10)).until(d -> {
            String t = form().getQtyError(1);
            return t.isEmpty() ? null : t;
        });
        Assert.assertEquals(shown, expected);
    }

    /** Table: quantity | message on leaving the field | message on save. */
    @Then("these sell quantities should be rejected:")
    public void rejected(List<Map<String, String>> rows) {
        AddStockTransactionPage f = form();
        for (Map<String, String> r : rows) {
            String qty = r.get("quantity").trim();
            f.enterQuantity(1, qty);
            String onLeave = f.acceptAlertIfPresent(6);
            Assert.assertTrue(onLeave.toLowerCase().contains(r.get("message on leaving the field").trim().toLowerCase()),
                    "Quantity '" + qty + "': pop-up on leaving the field was '" + onLeave + "'");
            f.clickSave();
            String alert = f.acceptAlertIfPresent(2);
            String wanted = r.get("message on save").trim().toLowerCase();
            String shown = new WebDriverWait(driver(), Duration.ofSeconds(8)).until(d -> {
                String t = f.getRowError(1);
                return t.toLowerCase().contains(wanted) ? t : null;
            });
            Assert.assertNotNull(shown, "Quantity '" + qty + "': save message missing (alert: '" + alert + "')");
            Assert.assertTrue(driver().getCurrentUrl().contains("/add-stocks"), "Quantity '" + qty + "' was saved!");
        }
    }

    @Then("the quantity of stock row {int} should be {string} and marked red")
    public void qtyZeroRed(int n, String expected) {
        Assert.assertEquals(form().getQuantity(n), expected, "Quantity");
        Assert.assertTrue(form().isFieldRed("quantity", n), "Quantity not marked red");
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
