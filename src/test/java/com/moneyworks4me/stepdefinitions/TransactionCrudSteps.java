package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.TransactionsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Steps for 11_TransactionCRUD.feature. A transaction is identified by section ("Stocks" / "Mutual Funds"),
 * company/scheme name, today's date (listed as "27 Nov 2026") and quantity.
 * Pop-up steps ("the pop-up should ask/say", "the user clicks OK/Cancel on the pop-up") live in TransactionSteps.
 */
public class TransactionCrudSteps {

    private static String today() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
    }

    private TransactionsPage page() {
        return new TransactionsPage(DriverFactory.getDriver());
    }

    /** Opens the Transactions page fresh and returns today's row for this name and quantity (or null). */
    private WebElement todaysRow(TransactionsPage tp, String section, String name, double qty) {
        WebElement body = tp.openGroup(section, name);
        return body == null ? null : tp.findRow(body, today(), qty);
    }

    // ================= Safety pre-check =================
    @Given("there are no transactions dated today with quantity {int} in {string} for:")
    public void noExistingRows(int qty, String section, List<String> names) {
        TransactionsPage tp = page().open();
        for (String name : names) {
            Assert.assertNull(todaysRow(tp, section, name.trim(), qty),
                    "STOP: the test user already has a " + section + " transaction today for '" + name + "' with quantity " + qty
                            + ". The test would not be able to tell it apart from its own, so it will not run.");
        }
    }

    // ================= Listed / not listed =================
    @Then("today's {string} transactions with quantity {int} should be listed for:")
    public void listed(String section, int qty, List<String> names) {
        TransactionsPage tp = page().open();
        for (String name : names) {
            Assert.assertNotNull(todaysRow(tp, section, name.trim(), qty),
                    section + " transaction for '" + name + "' (today, qty " + qty + ") not listed");
        }
    }

    /** Table: name | quantity */
    @Then("today's {string} transactions should not be listed for:")
    public void notListed(String section, List<List<String>> rows) {
        TransactionsPage tp = page().open();
        for (List<String> r : rows) {
            Assert.assertNull(todaysRow(tp, section, r.get(0).trim(), Double.parseDouble(r.get(1).trim())),
                    section + " transaction for '" + r.get(0) + "' (today, qty " + r.get(1) + ") is still listed");
        }
    }

    // ================= Edit =================
    /** field: stock "quantity"/"price", MF "units"/"nav"/"amount". */
    @When("the user edits today's {string} transaction of {string} with quantity {int}, setting {string} to {string}")
    public void edit(String section, String name, int qty, String field, String value) {
        TransactionsPage tp = page().open();
        WebElement row = todaysRow(tp, section, name, qty);
        Assert.assertNotNull(row, "No " + section + " transaction today for '" + name + "' with qty " + qty);
        tp.clickEdit(row);
        tp.waitForModal();
        if (section.toLowerCase().startsWith("mutual")) {
            tp.setMfEditValue(field, value);
        } else {
            tp.setStockEditValue(field, value);
        }
        tp.saveEditDialog();
    }

    @Then("today's {string} transaction of {string} should have quantity {int} and amount equal to quantity times price")
    public void editedRow(String section, String name, int qty) {
        TransactionsPage tp = page().open();
        WebElement body = tp.openGroup(section, name);
        WebElement row = body == null ? null : tp.findRow(body, today(), qty);
        Assert.assertNotNull(row, section + " transaction for '" + name + "' with qty " + qty + " not found after edit");
        double price = tp.cellNumber(body, row, "Price");
        double amount = tp.cellNumber(body, row, "Trxn. Amount");
        Assert.assertTrue(Math.abs(amount - qty * price) <= Math.max(1, qty * price * 0.005),
                "Amount " + amount + " vs qty x price " + qty * price);
    }

    // ================= Delete (single) =================
    @When("the user clicks delete on today's {string} transaction of {string} with quantity {int}")
    public void clickDelete(String section, String name, int qty) {
        TransactionsPage tp = page().open();
        WebElement row = todaysRow(tp, section, name, qty);
        Assert.assertNotNull(row, "No " + section + " transaction today for '" + name + "' with qty " + qty);
        tp.clickDelete(row);
    }

    // ================= Multi-select delete =================
    /** Table: name | quantity. Ticks each row's checkbox (all on one fresh page load). */
    @When("the user ticks today's {string} transactions:")
    public void tick(String section, List<List<String>> rows) {
        TransactionsPage tp = page().open();
        tp.untickAll();
        for (List<String> r : rows) {
            WebElement row = todaysRow(tp, section, r.get(0).trim(), Double.parseDouble(r.get(1).trim()));
            Assert.assertNotNull(row, "No " + section + " transaction today for '" + r.get(0) + "' qty " + r.get(1));
            tp.tickRow(row);
        }
    }

    @Then("{int} transactions should be ticked")
    public void ticked(int expected) {
        Assert.assertEquals(page().countTickedRows(), expected, "Ticked rows");
    }

    @When("the user clicks Delete Selected")
    public void clickDeleteSelected() {
        page().clickDeleteSelected();
    }
}
