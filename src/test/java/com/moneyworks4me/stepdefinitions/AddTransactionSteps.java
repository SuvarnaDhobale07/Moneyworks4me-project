package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.AddCashTransactionPage;
import com.moneyworks4me.pages.AddMutualFundTransactionPage;
import com.moneyworks4me.pages.AddStockTransactionPage;
import com.moneyworks4me.pages.TransactionsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddTransactionSteps {

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private AddStockTransactionPage stock() {
        return new AddStockTransactionPage(driver());
    }

    private AddMutualFundTransactionPage mf() {
        return new AddMutualFundTransactionPage(driver());
    }

    private AddCashTransactionPage cash() {
        return new AddCashTransactionPage(driver());
    }

    // ============================== Messages (alert or on-page text) ==============================
    @Then("the user should see the message {string}")
    public void seeMessage(String expected) {
        String seen = waitForMessage(List.of(expected));
        Assert.assertTrue(seen.toLowerCase().contains(expected.toLowerCase()), "Expected '" + expected + "' but saw: '" + seen + "'");
    }

    /** Pipe-separated alternatives, e.g. "Select Demat from which to sell|Fields marked in red are mandatory". */
    @Then("the user should see one of the messages {string}")
    public void seeOneOf(String alternatives) {
        List<String> options = Arrays.stream(alternatives.split("\\|")).map(String::trim).toList();
        String seen = waitForMessage(options);
        Assert.assertTrue(options.stream().anyMatch(o -> seen.toLowerCase().contains(o.toLowerCase())),
                "Expected one of " + options + " but saw: '" + seen + "'");
    }

    /** Polls up to 10 s for a browser alert (accepted and returned) or matching on-page error text. */
    private String waitForMessage(List<String> expected) {
        long end = System.currentTimeMillis() + 10_000;
        String last = "";
        while (System.currentTimeMillis() < end) {
            try {
                Alert alert = driver().switchTo().alert();
                String text = alert.getText();
                alert.accept();
                return text;
            } catch (NoAlertPresentException ignored) {
                // no alert yet
            }
            last = pageErrors();
            String lower = last.toLowerCase();
            if (expected.stream().anyMatch(e -> lower.contains(e.toLowerCase()))) return last;
            sleep(500);
        }
        return last;
    }

    private String pageErrors() {
        StringBuilder sb = new StringBuilder();
        driver().findElements(By.cssSelector("[id^='error_msg_'], [id*='error'], .text-danger, .invalid-feedback")).stream()
                .filter(e -> {
                    try { return e.isDisplayed(); } catch (Exception ex) { return false; }
                })
                .map(e -> e.getText().trim()).filter(s -> !s.isEmpty())
                .forEach(s -> sb.append(s).append(" | "));
        return sb.toString();
    }

    @Then("the user should leave the {string} page")
    public void leavePage(String urlPart) {
        new WebDriverWait(driver(), Duration.ofSeconds(20)).until(d -> !d.getCurrentUrl().contains(urlPart));
    }

    @Then("the user should stay on the {string} page")
    public void stayOnPage(String urlPart) {
        String alert = acceptAlertIfAny();
        sleep(2000);
        Assert.assertTrue(driver().getCurrentUrl().contains(urlPart),
                "Page changed to " + driver().getCurrentUrl() + (alert.isEmpty() ? "" : " (alert: " + alert + ")"));
    }

    private String acceptAlertIfAny() {
        try {
            Alert a = driver().switchTo().alert();
            String t = a.getText();
            a.accept();
            return t;
        } catch (NoAlertPresentException e) {
            return "";
        }
    }

    // ============================== STOCKS & ETF ==============================
    @When("the user opens the Add Stocks transaction form")
    public void openStockForm() {
        stock().open();
    }

    @Then("the Add Stocks form should be shown with {int} rows")
    public void stockFormShown(int rows) {
        Assert.assertTrue(stock().isHeadingDisplayed(), "Add Stocks Transaction heading missing");
        stockRows(rows);
    }

    @Then("the Add Stocks form should have {int} rows")
    public void stockRows(int rows) {
        Assert.assertEquals(stock().getRowCount(), rows, "Rows on Add Stocks form");
    }

    @Then("row {int} of the Add Stocks form should show Company, Date, Trans.Type, Quantity and Price")
    public void stockRowFields(int n) {
        Assert.assertTrue(stock().areRowFieldsDisplayed(n), "Row " + n + " fields missing");
    }

    @Then("the Add Stocks transaction types should be {string} and {string}")
    public void stockTypes(String a, String b) {
        Assert.assertEquals(stock().getTransactionTypes(1), List.of(a, b));
    }

    @Then("the Add Another Row, Cancel and Save buttons should be shown")
    public void stockButtons() {
        Assert.assertTrue(stock().areButtonsDisplayed(), "Add Another Row / Cancel / Save missing");
    }

    @When("the user clicks Add Another Row on the Add Stocks form")
    public void stockAddRow() {
        stock().clickAddAnotherRow();
    }

    @When("the user clicks Save on the Add Stocks form")
    public void stockSave() {
        stock().clickSave();
    }

    @When("the user clicks Cancel on the Add Stocks form")
    public void stockCancel() {
        stock().clickCancel();
        acceptAlertIfAny();
    }

    @When("the user selects company {string} from suggestion {string} in stock row {int}")
    public void selectCompany(String typed, String suggestion, int n) {
        stock().selectCompany(n, typed, suggestion);
    }

    @When("the user chooses {string} as the transaction type in stock row {int}")
    public void chooseType(String type, int n) {
        stock().chooseTransactionType(n, type);
    }

    @When("the user enters quantity {string} in stock row {int}")
    public void enterQty(String q, int n) {
        stock().enterQuantity(n, q);
    }

    @When("the user enters price {string} in stock row {int}")
    public void enterPrice(String p, int n) {
        stock().enterPrice(n, p);
    }

    /** Selecting a company fills Date with today ("Nov 27,2026", read-only), Quantity 1 and today's price. */
    @Then("stock row {int} should be auto-filled with today's date, quantity 1 and a price")
    public void stockRowAutoFilled(int n) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd,yyyy", Locale.ENGLISH));
        String today2 = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d,yyyy", Locale.ENGLISH));
        String date = stock().getDate(n);
        Assert.assertTrue(date.equals(today) || date.equals(today2), "Date was '" + date + "'");
        Assert.assertEquals(Double.parseDouble(stock().getQuantity(n)), 1.0, "Quantity");
        Assert.assertTrue(Double.parseDouble(stock().getPrice(n)) > 0, "Price not filled");
    }

    @When("the user chooses demat {string} in stock row {int}")
    public void chooseDemat(String demat, int n) {
        stock().chooseDemat(n, demat);
    }

    @Then("the {string} field of stock row {int} should be red")
    public void fieldRed(String field, int n) {
        Assert.assertTrue(stock().isFieldRed(field, n), field + " in row " + n + " is not marked red");
    }

    // ---------- adding several rows in one save (used by 11_TransactionCRUD) ----------
    /** Table columns: search | suggestion. Rows beyond the 2 shown are added with "Add Another Row". */
    @When("the user adds these stock transactions with demat {string}:")
    public void addStockRows(String demat, List<Map<String, String>> rows) {
        for (int i = 0; i < rows.size(); i++) {
            int n = i + 1;
            if (n > stock().getRowCount()) stock().clickAddAnotherRow();
            stock().selectCompany(n, rows.get(i).get("search"), rows.get(i).get("suggestion"));
            stock().chooseDemat(n, demat);
        }
    }

    @When("the user answers the Omega dialog with {string} if it appears")
    public void omegaDialog(String choice) {
        stock().handleOmegaDialog(choice);
    }

    /** Table columns: search | suggestion. Units stay at the auto-filled 1. */
    @When("the user adds these mutual fund lumpsum transactions:")
    public void addMfRows(List<Map<String, String>> rows) {
        for (int i = 0; i < rows.size(); i++) {
            int n = i + 1;
            if (n > mf().getLumpsumRowCount()) mf().clickLumpsumAddRow();
            mf().selectScheme(n, rows.get(i).get("search"), rows.get(i).get("suggestion"));
        }
    }

    // ---------- MF auto-fill ----------
    @Then("MF row {int} should be auto-filled with today's date, a NAV and units 1")
    public void mfAutoFilled(int n) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd,yyyy", Locale.ENGLISH));
        String today2 = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d,yyyy", Locale.ENGLISH));
        String date = driver().findElement(By.id("date_" + n)).getAttribute("value");
        Assert.assertTrue(date.equals(today) || date.equals(today2), "Date was '" + date + "'");
        Assert.assertTrue(Double.parseDouble(mf().getNav(n)) > 0, "NAV not filled");
        Assert.assertEquals(Double.parseDouble(mf().getUnits(n)), 1.0, "Units");
    }

    @When("the user enters units {string} in MF row {int}")
    public void mfUnits(String units, int n) {
        mf().enterUnits(n, units);
        sleep(800);
    }

    /** Amount is calculated by the page: NAV x Units (allow rounding to 1 rupee). */
    @Then("the MF amount in row {int} should equal NAV x units")
    public void mfAmount(int n) {
        double nav = Double.parseDouble(mf().getNav(n));
        double units = Double.parseDouble(mf().getUnits(n));
        double amount = Double.parseDouble(mf().getAmount(n));
        Assert.assertTrue(Math.abs(amount - nav * units) <= 1, "Amount " + amount + " vs NAV x Units " + nav * units);
    }

    // ============================== MF LUMPSUM ==============================
    @When("the user opens the MF Lumpsum transaction form")
    public void openLumpsum() {
        mf().openLumpsum();
    }

    @Then("the MF Lumpsum form should be shown with {int} rows")
    public void lumpsumShown(int rows) {
        Assert.assertTrue(mf().isLumpsumFormDisplayed(), "MF Lumpsum form missing");
        lumpsumRows(rows);
    }

    @Then("the MF Lumpsum form should have {int} rows")
    public void lumpsumRows(int rows) {
        Assert.assertEquals(mf().getLumpsumRowCount(), rows, "Rows on MF Lumpsum form");
    }

    @Then("row {int} of the MF Lumpsum form should show Scheme, Date, Type, NAV, Units, Amount and Source")
    public void lumpsumRowFields(int n) {
        Assert.assertTrue(mf().areLumpsumRowFieldsDisplayed(n), "MF row " + n + " fields missing");
    }

    @Then("the MF Lumpsum transaction types should be:")
    public void lumpsumTypes(List<String> expected) {
        Assert.assertEquals(mf().getLumpsumTypes(1), expected);
    }

    @Then("the MF Lumpsum sources should be:")
    public void lumpsumSources(List<String> expected) {
        Assert.assertEquals(mf().getLumpsumSources(1), expected);
    }

    @When("the user clicks Add Another Row on the MF Lumpsum form")
    public void lumpsumAddRow() {
        mf().clickLumpsumAddRow();
    }

    @When("the user clicks Save on the MF Lumpsum form")
    public void lumpsumSave() {
        mf().clickLumpsumSave();
    }

    @When("the user clicks Cancel on the MF Lumpsum form")
    public void lumpsumCancel() {
        mf().clickLumpsumCancel();
        acceptAlertIfAny();
    }

    @When("the user selects scheme {string} from suggestion {string} in MF row {int}")
    public void selectScheme(String typed, String suggestion, int n) {
        mf().selectScheme(n, typed, suggestion);
    }

    // ============================== MF SIP ==============================
    @When("the user opens the MF SIP transaction form")
    public void openSip() {
        mf().openSip();
    }

    @Then("the MF SIP form should be shown")
    public void sipShown() {
        Assert.assertTrue(mf().isSipFormDisplayed() && mf().areSipFieldsDisplayed(), "MF SIP form/fields missing");
    }

    @Then("the MF SIP frequencies should be:")
    public void sipFrequencies(List<String> expected) {
        Assert.assertEquals(mf().getSipFrequencies(), expected);
    }

    @Then("the MF SIP sources should be:")
    public void sipSources(List<String> expected) {
        Assert.assertEquals(mf().getSipSources(), expected);
    }

    @When("the user chooses SIP frequency {string}")
    public void chooseFrequency(String f) {
        mf().chooseSipFrequency(f);
    }

    @Then("the selected SIP frequency should be {string}")
    public void selectedFrequency(String f) {
        Assert.assertEquals(mf().getSelectedFrequency(), f);
    }

    @When("the user chooses the SIP end option {string}")
    public void chooseEnd(String radioId) {
        mf().chooseSipEndOption(radioId);
    }

    @Then("the SIP end option {string} should be selected")
    public void endSelected(String radioId) {
        Assert.assertTrue(mf().isSipEndOptionSelected(radioId), radioId + " not selected");
    }

    @When("the user selects SIP scheme {string} from suggestion {string}")
    public void selectSipScheme(String typed, String suggestion) {
        mf().selectSipScheme(typed, suggestion);
    }

    @When("the user enters SIP amount {string}")
    public void sipAmount(String amount) {
        mf().enterSipAmount(amount);
    }

    @When("the user clicks Save on the MF SIP form")
    public void sipSave() {
        mf().clickSipSave();
    }

    @When("the user clicks Cancel on the MF SIP form")
    public void sipCancel() {
        mf().clickSipCancel();
        acceptAlertIfAny();
    }

    // ============================== CASH ==============================
    @When("the user opens the Cash transaction form")
    public void openCash() {
        cash().open();
    }

    @Then("the Cash form should be shown")
    public void cashShown() {
        Assert.assertTrue(cash().areFieldsDisplayed(), "Cash form fields missing");
    }

    @Then("the Cash option {string} should be selected")
    public void cashSelected(String option) {
        Assert.assertTrue(cash().isSelected(option), option + " not selected");
    }

    @When("the user chooses the Cash option {string}")
    public void chooseCash(String option) {
        cash().choose(option);
    }

    @When("the user enters cash amount {string}")
    public void cashAmount(String amount) {
        cash().enterAmount(amount);
    }

    @When("the user clicks Save on the Cash form")
    public void cashSave() {
        cash().clickSave();
    }

    @When("the user clicks Cancel on the Cash form")
    public void cashCancel() {
        cash().clickCancel();
        acceptAlertIfAny();
    }

    // ============================== helpers ==============================
    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
