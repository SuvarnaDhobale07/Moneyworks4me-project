package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.pages.TransactionsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;

public class TransactionSteps {

    private WebElement companyBody;
    private int notedCount = -1;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private TransactionsPage page() {
        return new TransactionsPage(driver());
    }

    @Then("the transactions page should be shown")
    public void pageShown() {
        page().waitForPage();
    }

    // ================= Toolbar / filters =================
    @Then("the transactions toolbar should have Export Transactions, Delete Selected and Add Transactions")
    public void toolbar() {
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(page().isExportPresent(), "Export Transactions missing");
        soft.assertTrue(page().isDeleteSelectedPresent(), "Delete Selected missing");
        soft.assertFalse(page().openAddTransactionsMenu().isEmpty(), "Add Transactions menu empty");
        soft.assertAll();
    }

    @Then("the transaction view radios should be Current, Historical and Dividend with {string} selected")
    public void viewRadios(String selected) {
        for (String id : List.of("current", "historical", "dividend")) {
            Assert.assertEquals(page().isRadioSelected(id), id.equals(selected), "Radio " + id);
        }
    }

    @Then("the group by radios should be Name and Date with {string} selected")
    public void groupRadios(String selected) {
        for (String id : List.of("name", "date")) {
            Assert.assertEquals(page().isRadioSelected(id), id.equals(selected), "Radio " + id);
        }
    }

    @Then("the transaction portfolio dropdown should contain {string}")
    public void dropdownContains(String option) {
        List<String> options = page().getPortfolioOptions();
        Assert.assertTrue(options.contains(option), "Options: " + options);
    }

    @When("the user selects {string} in the transaction portfolio dropdown")
    public void selectPortfolio(String option) {
        page().selectPortfolio(option);
    }

    @Then("the selected transaction portfolio should be {string}")
    public void selectedPortfolio(String option) {
        Assert.assertEquals(page().getSelectedPortfolio(), option);
    }

    @Then("the broker tabs should include {string}")
    public void brokerTabsInclude(String tab) {
        List<String> tabs = page().getBrokerTabNames();
        Assert.assertTrue(tabs.stream().anyMatch(t -> t.equalsIgnoreCase(tab)), "Tabs: " + tabs);
    }

    @When("the user opens the {string} broker tab")
    public void openBrokerTab(String tab) {
        page().openBrokerTab(tab);
    }

    @Then("the {string} broker tab should be active")
    public void brokerTabActive(String tab) {
        Assert.assertEquals(page().getActiveBrokerTab(), tab);
    }

    @When("the user chooses the {string} transaction option")
    public void chooseOption(String radioId) {
        page().chooseRadio(radioId);
    }

    @Then("the {string} transaction option should be selected")
    public void optionSelected(String radioId) {
        Assert.assertTrue(page().isRadioSelected(radioId), radioId + " not selected");
    }

    // ================= Lists =================
    @When("the user expands the Stocks transactions")
    public void expandStocks() {
        page().expandStocks();
    }

    @When("the user expands the Mutual Funds transactions")
    public void expandFunds() {
        page().expandMutualFunds();
    }

    @Then("at least {int} company should be listed under Stocks")
    public void companiesListed(int min) {
        Assert.assertTrue(page().getStockCompanies().size() >= min, "Companies: " + page().getStockCompanies().size());
    }

    @Then("at least {int} scheme should be listed under Mutual Funds")
    public void schemesListed(int min) {
        Assert.assertTrue(page().getFundSchemes().size() >= min, "Schemes: " + page().getFundSchemes().size());
    }

    @When("the user opens company number {int} in Stocks")
    public void openCompany(int position) {
        companyBody = page().openCompany(position);
    }

    @Then("the company transactions should have these columns:")
    public void columns(List<String> expected) {
        List<String> actual = page().getTransactionColumns(companyBody);
        SoftAssert soft = new SoftAssert();
        expected.forEach(c -> soft.assertTrue(actual.contains(c.trim()), "Column '" + c + "' missing: " + actual));
        soft.assertAll();
    }

    /** Trxn. Amount = Qty × Price (allow 0.5 % for rounding). */
    @Then("every transaction amount should equal quantity times price")
    public void amountIsQtyTimesPrice() {
        List<WebElement> rows = page().getTransactionRows(companyBody);
        Assert.assertFalse(rows.isEmpty(), "No transactions under the company");
        SoftAssert soft = new SoftAssert();
        for (WebElement row : rows) {
            double qty = Math.abs(page().cellNumber(companyBody, row, "Qty"));
            double price = Math.abs(page().cellNumber(companyBody, row, "Price"));
            double amount = Math.abs(page().cellNumber(companyBody, row, "Trxn. Amount"));
            double expected = qty * price;
            soft.assertTrue(Math.abs(amount - expected) <= Math.max(1, expected * 0.005),
                    "Row " + page().cell(companyBody, row, "Date") + ": amount " + amount + " vs qty×price " + expected);
        }
        soft.assertAll();
    }

    @Then("every transaction should have edit, delete and select options")
    public void rowActions() {
        SoftAssert soft = new SoftAssert();
        List<WebElement> rows = page().getTransactionRows(companyBody);
        for (int i = 0; i < rows.size(); i++) {
            soft.assertTrue(page().rowHasEditDeleteAndCheckbox(rows.get(i)), "Row " + (i + 1) + " is missing edit/delete/checkbox");
        }
        soft.assertAll();
    }

    // ================= Row actions (cancelled) =================
    @When("the user clicks edit on transaction {int}")
    public void clickEdit(int n) {
        page().clickEdit(page().getTransactionRows(companyBody).get(n - 1));
    }

    @When("the user clicks delete on transaction {int}")
    public void clickDelete(int n) {
        page().clickDelete(page().getTransactionRows(companyBody).get(n - 1));
    }

    @Then("a dialog should open with pre-filled values")
    public void dialogPrefilled() {
        page().waitForModal();
        Assert.assertTrue(page().countPrefilledFieldsInModal() > 0, "Edit dialog has no pre-filled values");
    }

    @Then("a confirmation dialog should open")
    public void confirmationOpen() {
        Assert.assertFalse(page().waitForModal().isBlank(), "No dialog opened");
    }

    @When("the user cancels the dialog")
    public void cancelDialog() {
        page().cancelModal();
    }

    @Then("no dialog should be open")
    public void noDialog() {
        Assert.assertFalse(page().isAnyModalOpen(), "A dialog is still open");
    }

    @When("the user notes the number of transactions")
    public void noteCount() {
        notedCount = page().getTransactionRows(companyBody).size();
    }

    @Then("the number of transactions should be unchanged")
    public void countUnchanged() {
        Assert.assertEquals(page().getTransactionRows(companyBody).size(), notedCount, "Transaction count changed");
    }

    @When("the user ticks transaction {int}")
    public void tick(int n) {
        page().tickRow(page().getTransactionRows(companyBody).get(n - 1));
    }

    @Then("transaction {int} should be ticked")
    public void ticked(int n) {
        Assert.assertTrue(page().isRowTicked(page().getTransactionRows(companyBody).get(n - 1)), "Row not ticked");
    }

    /** Bulk delete asks for confirmation with a browser confirm() or a dialog - either way we say No. */
    @When("the user clicks Delete Selected and cancels the confirmation")
    public void bulkDeleteCancel() {
        page().clickDeleteSelected();
        try {
            Alert alert = new WebDriverWait(driver(), Duration.ofSeconds(4)).until(d -> {
                try {
                    return d.switchTo().alert();
                } catch (NoAlertPresentException e) {
                    return null;
                }
            });
            alert.dismiss();
            return;
        } catch (Exception ignored) {
            // no browser confirm - look for a dialog
        }
        page().waitForModal();
        page().cancelModal();
    }

    // ================= Browser pop-ups (confirm / alert) =================
    @Then("the pop-up should ask {string}")
    public void popupAsks(String text) {
        String shown = page().getAlertText(8);
        Assert.assertTrue(shown.toLowerCase().contains(text.toLowerCase()), "Pop-up text: '" + shown + "'");
    }

    @When("the user clicks OK on the pop-up")
    public void okPopup() {
        String text = page().acceptAlertIfPresent(8);
        Assert.assertFalse(text.isEmpty(), "No pop-up to confirm");
        sleep(3000); // the site deletes by AJAX and may show a success alert next
    }

    @When("the user clicks Cancel on the pop-up")
    public void cancelPopup() {
        page().dismissAlertIfPresent(5);
        sleep(1500);
    }

    @Then("the pop-up should say {string}")
    public void popupSays(String text) {
        String shown = page().acceptAlertIfPresent(8);
        Assert.assertTrue(shown.toLowerCase().contains(text.toLowerCase()), "Pop-up text: '" + shown + "'");
    }

    @Then("Delete Selected should be disabled")
    public void deleteSelectedDisabled() {
        page().untickAll();
        Assert.assertFalse(page().isDeleteSelectedEnabled(), "Delete Selected is enabled with nothing ticked");
    }

    @Then("Delete Selected should be enabled")
    public void deleteSelectedEnabled() {
        Assert.assertTrue(page().isDeleteSelectedEnabled(), "Delete Selected still disabled after ticking");
    }

    // ================= Edit dialogs =================
    @When("the user opens scheme number {int} in Mutual Funds")
    public void openScheme(int position) {
        String name = page().getFundSchemes().get(position - 1);
        companyBody = page().openGroup("Mutual Funds", name);
    }

    @Then("the stock edit dialog should show company and type as read-only")
    public void stockEditReadOnly() {
        page().waitForModal();
        Assert.assertTrue(page().isStockEditOpen(), "Stock edit dialog not open");
        Assert.assertTrue(page().isStockEditFieldReadOnly("companyname"), "Company should be read-only");
        Assert.assertTrue(page().isStockEditFieldReadOnly("transType"), "Type should be read-only");
        Assert.assertFalse(page().stockEditValue("quantity").isBlank(), "Quantity not pre-filled");
    }

    @Then("the MF edit dialog should show scheme, type and date as read-only")
    public void mfEditReadOnly() {
        page().waitForModal();
        Assert.assertTrue(page().isMfEditOpen(), "MF edit dialog not open");
        for (String f : List.of("companyname", "transType", "datepicker")) {
            Assert.assertTrue(page().isMfEditFieldReadOnly(f), f + " should be read-only");
        }
        Assert.assertFalse(page().mfEditValue("units").isBlank(), "Units not pre-filled");
    }

    @When("the user sets the stock edit {string} to {string} and saves")
    public void setStockEdit(String field, String value) {
        page().setStockEditValue(field, value);
        page().saveEditDialog();
    }

    @When("the user sets the MF edit {string} to {string} and saves")
    public void setMfEdit(String field, String value) {
        page().setMfEditValue(field, value);
        page().saveEditDialog();
    }

    @When("the user closes the edit dialog")
    public void closeEdit() {
        page().acceptAlertIfPresent(1);
        if (page().isAnyModalOpen()) page().cancelModal();
        sleep(1000);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ================= Add Transactions menu =================
    @Then("the Add Transactions menu should contain:")
    public void addMenu(List<String> expected) {
        List<String> actual = page().openAddTransactionsMenu();
        Assert.assertEquals(actual, expected);
    }

    @When("the user chooses {string} from Add Transactions")
    public void chooseAdd(String option) {
        page().chooseAddTransaction(option);
    }
}
