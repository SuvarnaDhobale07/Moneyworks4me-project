package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Add Transactions -> MF-Lumpsum / MF-SIP (/multi-portfolio-manager/bought-list/add-mutualfunds?tab=lumpsum|sip).
 *
 * Lumpsum form#addmf, row N: scheme_name_N, date_N (DD-MM-YYYY), transactiontype_N (Purchase/Sell), nav_N, units_N,
 *   amount_N, source_N (Direct/MFD/Broker), sourcename_N, error #error_msg_N. Buttons: Add Another Row, #cancelmf, #mfsubmitbtn.
 * SIP form#addsip: sip_scheme_name_1, sip_amount_1, sip_frequency_1 (Monthly/Weekly/Fortnightly/Daily/Quarterly),
 *   sip_start_date_1, radio #noinstall (number of instalments) / #enddate, instalment_1, sip_source_1, sip_sourcename_1.
 *   Buttons: #cancelsip, #sipsubmitbtn.
 *
 * Site messages include: "* Please Add Transaction to save.", "* Fields marked in red are mandatory.",
 *   "Enter valid Units", "Enter valid transaction NAV", "Amount must be an Integer", "SIP starts from Rs. 500.",
 *   "Installments must be Integers", "End date should be greater than start date.", "Select account from which to sell".
 */
public class AddMutualFundTransactionPage extends BasePage {

    private final By lumpsumTab   = By.id("mflumpsum");
    private final By sipTab       = By.id("mfsip");
    private final By lumpsumForm  = By.id("addmf");
    private final By sipForm      = By.id("addsip");
    private final By lsAddRow     = By.xpath("//form[@id='addmf']//button[normalize-space()='Add Another Row']");
    private final By lsCancel     = By.id("cancelmf");
    private final By lsSave       = By.id("mfsubmitbtn");
    private final By lsRows       = By.cssSelector("form#addmf input[id^='scheme_name_']");
    private final By sipCancel    = By.id("cancelsip");
    private final By sipSave      = By.id("sipsubmitbtn");
    private final By suggestions  = By.cssSelector("ul.ui-autocomplete li a, ul.ui-autocomplete li div");

    public AddMutualFundTransactionPage(WebDriver driver) {
        super(driver);
    }

    public AddMutualFundTransactionPage openLumpsum() {
        driver.get(ConfigReader.get("baseUrl") + "/multi-portfolio-manager/bought-list/add-mutualfunds?tab=lumpsum");
        WaitUtils.visible(driver, lumpsumForm);
        return this;
    }

    public AddMutualFundTransactionPage openSip() {
        driver.get(ConfigReader.get("baseUrl") + "/multi-portfolio-manager/bought-list/add-mutualfunds?tab=sip");
        switchToSipTab();
        return this;
    }

    public void switchToSipTab() {
        click(sipTab);
        WaitUtils.visible(driver, sipForm);
    }

    public void switchToLumpsumTab() {
        click(lumpsumTab);
        WaitUtils.visible(driver, lumpsumForm);
    }

    public boolean isLumpsumFormDisplayed() { return isDisplayed(lumpsumForm); }
    public boolean isSipFormDisplayed()     { return isDisplayed(sipForm); }

    // ================= Lumpsum =================
    public int getLumpsumRowCount() {
        return (int) driver.findElements(lsRows).stream().filter(WebElement::isDisplayed).count();
    }

    public boolean areLumpsumRowFieldsDisplayed(int n) {
        return isDisplayed(By.id("scheme_name_" + n)) && isDisplayed(By.id("date_" + n))
                && isDisplayed(By.id("transactiontype_" + n)) && isDisplayed(By.id("nav_" + n))
                && isDisplayed(By.id("units_" + n)) && isDisplayed(By.id("amount_" + n))
                && isDisplayed(By.id("source_" + n));
    }

    public List<String> getLumpsumTypes(int n)   { return getOptions(By.id("transactiontype_" + n)); }
    public List<String> getLumpsumSources(int n) { return getOptions(By.id("source_" + n)); }

    public void selectScheme(int n, String typed, String suggestionContains) {
        WebElement input = WaitUtils.visible(driver, By.id("scheme_name_" + n));
        scrollTo(input);
        input.clear();
        input.sendKeys(typed);
        pickSuggestion(suggestionContains);
    }

    public void enterSchemeText(int n, String text) { type(By.id("scheme_name_" + n), text); }
    public void enterLumpsumDate(int n, String ddmmyyyy) { replaceText(By.id("date_" + n), ddmmyyyy); }
    public void chooseLumpsumType(int n, String t) { selectByVisibleText(By.id("transactiontype_" + n), t); }
    public void chooseLumpsumSource(int n, String s) { selectByVisibleText(By.id("source_" + n), s); }
    public void enterNav(int n, String v)     { replaceText(By.id("nav_" + n), v); }
    public void enterUnits(int n, String v)   { replaceText(By.id("units_" + n), v); }
    public void enterAmount(int n, String v)  { replaceText(By.id("amount_" + n), v); }
    public String getAmount(int n)            { return getValue(By.id("amount_" + n)); }
    public String getUnits(int n)             { return getValue(By.id("units_" + n)); }
    public String getNav(int n)               { return getValue(By.id("nav_" + n)); }

    public boolean isLumpsumFieldRed(String field, int n) {
        return hasRedBorder(By.id(field.toLowerCase() + "_" + n));
    }

    public String getLumpsumRowError(int n) {
        List<WebElement> l = driver.findElements(By.id("error_msg_" + n));
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    public void clickLumpsumAddRow() { click(lsAddRow); }
    public void clickLumpsumCancel() { click(lsCancel); }
    public void clickLumpsumSave()   { click(lsSave); }

    // ================= SIP =================
    public boolean areSipFieldsDisplayed() {
        return isDisplayed(By.id("sip_scheme_name_1")) && isDisplayed(By.id("sip_amount_1"))
                && isDisplayed(By.id("sip_frequency_1")) && isDisplayed(By.id("sip_start_date_1"))
                && isDisplayed(By.id("sip_source_1"));
    }

    public List<String> getSipFrequencies() { return getOptions(By.id("sip_frequency_1")); }
    public List<String> getSipSources()     { return getOptions(By.id("sip_source_1")); }

    public void selectSipScheme(String typed, String suggestionContains) {
        WebElement input = WaitUtils.visible(driver, By.id("sip_scheme_name_1"));
        scrollTo(input);
        input.clear();
        input.sendKeys(typed);
        pickSuggestion(suggestionContains);
    }

    public void enterSipAmount(String v)      { replaceText(By.id("sip_amount_1"), v); }
    public void chooseSipFrequency(String f)  { selectByVisibleText(By.id("sip_frequency_1"), f); }
    public void enterSipStartDate(String d)   { replaceText(By.id("sip_start_date_1"), d); }
    public void enterInstalments(String v)    { replaceText(By.id("instalment_1"), v); }
    public void chooseSipSource(String s)     { selectByVisibleText(By.id("sip_source_1"), s); }
    public String getSelectedFrequency()      { return getSelectedText(By.id("sip_frequency_1")); }

    /** "noinstall" = number of instalments, "enddate" = end date. */
    public void chooseSipEndOption(String radioId) {
        WebElement r = driver.findElement(By.id(radioId));
        scrollTo(r);
        if (!r.isSelected()) jsClick(r);
    }

    public boolean isSipEndOptionSelected(String radioId) {
        return driver.findElement(By.id(radioId)).isSelected();
    }

    public void clickSipCancel() { click(sipCancel); }
    public void clickSipSave()   { click(sipSave); }

    // ================= helpers =================
    /**
     * Clicks the scheme suggestion. The site's autocomplete often misses the first keystrokes, so retry with an
     * extra key and finally ask jQuery UI to search. Selecting a scheme auto-fills Date (today), NAV, Units (1) and Amount.
     */
    private void pickSuggestion(String contains) {
        WebElement input = driver.switchTo().activeElement();
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement option = new WebDriverWait(driver, Duration.ofSeconds(6)).until(d ->
                        d.findElements(suggestions).stream()
                                .filter(WebElement::isDisplayed)
                                .filter(a -> a.getText().toLowerCase().contains(contains.toLowerCase()))
                                .findFirst().orElse(null));
                option.click();
                pause(2500); // NAV / amount load by AJAX
                return;
            } catch (org.openqa.selenium.TimeoutException notYet) {
                if (attempt == 0) {
                    input.sendKeys(org.openqa.selenium.Keys.END, " ");
                    input.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
                } else {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                            "var $i=jQuery(arguments[0]); if($i.autocomplete('instance')) $i.autocomplete('search', $i.val().trim());", input);
                }
            }
        }
        throw new IllegalStateException("No scheme suggestion containing '" + contains + "'");
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** All visible error texts on the page (row errors and red helper text). */
    public String getVisibleErrors() {
        StringBuilder sb = new StringBuilder();
        driver.findElements(By.cssSelector("[id^='error_msg_'], .text-danger, .error, .invalid-feedback")).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim()).filter(s -> !s.isEmpty())
                .forEach(s -> sb.append(s).append(" | "));
        return sb.toString();
    }
}
