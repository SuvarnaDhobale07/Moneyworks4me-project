package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Add Transactions -> Stocks & ETF (/multi-portfolio-manager/bought-list/add-stocks), form#add-stocks.
 * Each row N has: comp_name_N (autocomplete), date_N (MM/DD/YY), transactiontype_N (Buy/Sell),
 * quantity_N, price_N, brokertype_N ("Select Demat"), error text in #error_msg_N.
 * Buttons: "Add Another Row", #cancel, #submitbtn (Save).
 *
 * Site validation messages:
 *   nothing entered          -> "* Please Add Transaction to save."   (#error_msg_1)
 *   price/qty/demat missing  -> red border + "* Fields marked in red are mandatory."
 *   Buy qty not whole number -> alert "Buy Quantity must be Integer"
 *   invalid price            -> alert "Enter valid transaction Price"
 *   price outside day range  -> "*please insert price between L and H"
 *   Sell without demat       -> alert "Select Demat from which to sell."
 */
public class AddStockTransactionPage extends BasePage {

    private final By form         = By.id("add-stocks");
    private final By heading      = By.xpath("//h1[contains(.,'Add Stocks Transaction')] | //h2[contains(.,'Add Stocks Transaction')] | //h3[contains(.,'Add Stocks Transaction')]");
    private final By addRowButton = By.xpath("//form[@id='add-stocks']//button[normalize-space()='Add Another Row']");
    private final By cancelButton = By.id("cancel");
    private final By saveButton   = By.id("submitbtn");
    private final By companyRows  = By.cssSelector("form#add-stocks input[id^='comp_name_']");
    private final By suggestions  = By.cssSelector("ul.ui-autocomplete li a, ul.ui-autocomplete li div");

    public AddStockTransactionPage(WebDriver driver) {
        super(driver);
    }

    public AddStockTransactionPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/multi-portfolio-manager/bought-list/add-stocks");
        return waitForPage();
    }

    public AddStockTransactionPage waitForPage() {
        WaitUtils.urlContains(driver, "/add-stocks");
        WaitUtils.visible(driver, form);
        return this;
    }

    public boolean isHeadingDisplayed() {
        return isDisplayed(heading);
    }

    private By company(int n)  { return By.id("comp_name_" + n); }
    private By date(int n)     { return By.id("date_" + n); }
    private By type(int n)     { return By.id("transactiontype_" + n); }
    private By qty(int n)      { return By.id("quantity_" + n); }
    private By price(int n)    { return By.id("price_" + n); }
    private By demat(int n)    { return By.id("brokertype_" + n); }
    private By error(int n)    { return By.id("error_msg_" + n); }

    // ================= Row fields =================
    public int getRowCount() {
        return (int) driver.findElements(companyRows).stream().filter(WebElement::isDisplayed).count();
    }

    public boolean areRowFieldsDisplayed(int n) {
        return isDisplayed(company(n)) && isDisplayed(date(n)) && isDisplayed(type(n))
                && isDisplayed(qty(n)) && isDisplayed(price(n));
    }

    /**
     * Types part of the name and clicks the matching autocomplete suggestion.
     * Selecting a company auto-fills Date (today, read-only), Quantity (1) and Price (today's price).
     */
    public void selectCompany(int n, String typed, String suggestionContains) {
        WebElement input = WaitUtils.visible(driver, company(n));
        scrollTo(input);
        input.clear();
        input.sendKeys(typed);
        WebElement option = waitForSuggestion(input, suggestionContains);
        option.click();
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> !getValue(price(n)).isBlank());
    }

    /** The site's autocomplete often misses the first keystrokes: retry with an extra key, then ask jQuery UI directly. */
    private WebElement waitForSuggestion(WebElement input, String contains) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                return new WebDriverWait(driver, Duration.ofSeconds(6)).until(d ->
                        d.findElements(suggestions).stream()
                                .filter(WebElement::isDisplayed)
                                .filter(a -> a.getText().toLowerCase().contains(contains.toLowerCase()))
                                .findFirst().orElse(null));
            } catch (Exception notYet) {
                if (attempt == 0) {
                    input.sendKeys(org.openqa.selenium.Keys.END, " ");
                    input.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
                } else {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                            "var $i=jQuery(arguments[0]); if($i.autocomplete('instance')) $i.autocomplete('search', $i.val().trim());", input);
                }
            }
        }
        throw new IllegalStateException("No autocomplete suggestion containing '" + contains + "'");
    }

    public String getDate(int n)  { return getValue(date(n)); }
    public String getPrice(int n) { return getValue(price(n)); }

    public String getCompany(int n) {
        return getValue(company(n));
    }

    public void enterCompanyText(int n, String text) {
        type(company(n), text);
    }

    public void enterDate(int n, String mmddyy) {
        replaceText(date(n), mmddyy);
    }

    public List<String> getTransactionTypes(int n) {
        return getOptions(type(n));
    }

    public void chooseTransactionType(int n, String buyOrSell) {
        selectByVisibleText(type(n), buyOrSell);
    }

    public void enterQuantity(int n, String q) {
        replaceText(qty(n), q);
    }

    public void enterPrice(int n, String p) {
        replaceText(price(n), p);
    }

    public String getQuantity(int n) {
        return getValue(qty(n));
    }

    /** Demat dropdown may be hidden until a company is chosen. */
    public List<String> getDematOptions(int n) {
        return getOptions(demat(n));
    }

    /**
     * "Select Demat" is a Chosen.js dropdown over a hidden <select>. Set the select and tell Chosen to refresh,
     * then fire change (the site's onchange loads the sell quantity for that demat).
     */
    public void chooseDemat(int n, String visibleText) {
        Object ok = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var s = document.getElementById(arguments[0]), wanted = arguments[1], o = null;"
              + "for (var i = 0; i < s.options.length; i++) { if (s.options[i].text.trim() === wanted) { o = s.options[i]; break; } }"
              + "if (!o) return false;"
              + "jQuery(s).val(o.value).trigger('chosen:updated').trigger('change');"
              + "return true;",
                "brokertype_" + n, visibleText);
        if (!Boolean.TRUE.equals(ok)) {
            throw new IllegalArgumentException("Demat '" + visibleText + "' is not in the Select Demat list");
        }
    }

    public String getSelectedDemat(int n) {
        return getSelectedText(demat(n));
    }

    // ================= Omega / Outside Omega dialog after Save =================
    private final By omegaDialog = By.cssSelector(".modal.show.addTransactionOmega");

    /**
     * For companies held in Omega, Save opens "Choose to manage under Omega or outside Omega".
     * choice = "insideomega" or "outsideomega". Returns true if the dialog was shown.
     */
    public boolean handleOmegaDialog(String choice) {
        boolean shown = false;
        for (int i = 0; i < 5; i++) {
            WebElement dialog;
            try {
                dialog = new WebDriverWait(driver, Duration.ofSeconds(i == 0 ? 6 : 3)).until(d ->
                        d.findElements(omegaDialog).stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
            } catch (Exception none) {
                break;
            }
            shown = true;
            dialog.findElements(By.cssSelector("input[type=radio][value='" + choice + "']")).forEach(r -> {
                if (!r.isSelected()) jsClick(r);
            });
            WebElement save = dialog.findElements(By.xpath(".//button[normalize-space()='Save Transaction']")).stream()
                    .filter(WebElement::isDisplayed).findFirst()
                    .orElseThrow(() -> new IllegalStateException("No Save Transaction button in Omega dialog"));
            jsClick(save);
        }
        return shown;
    }

    public boolean isFieldRed(String field, int n) {
        By by = switch (field.toLowerCase()) {
            case "quantity" -> qty(n);
            case "price" -> price(n);
            case "demat" -> demat(n);
            case "company" -> company(n);
            case "date" -> date(n);
            default -> throw new IllegalArgumentException(field);
        };
        return hasRedBorder(by);
    }

    /** Sell-quantity error under the row, e.g. "Max. qty. available to sell : 100". */
    public String getQtyError(int n) {
        List<WebElement> l = driver.findElements(By.id("qty_error_msg_" + n));
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    /**
     * Chooses "Sell". The site then asks the server for the holding: if the stock is held, Quantity is filled with the
     * available quantity and the demat is selected; if not, Quantity becomes 0 (red) and an alert explains why.
     * Returns the auto-filled quantity (the alert, if any, is left open for the caller).
     */
    public String chooseSellAndWaitForAvailable(int n) {
        String before = getValue(qty(n));
        chooseTransactionType(n, "Sell");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> {
                try {
                    d.switchTo().alert();
                    return true;            // "You don't have enough quantity to sell"
                } catch (org.openqa.selenium.NoAlertPresentException e) {
                    String now = getValue(qty(n));
                    return !now.equals(before);
                }
            });
        } catch (Exception noChange) {
            // quantity happened to equal the holding already
        }
        try {
            driver.switchTo().alert();
            return "";                      // alert open: caller reads it
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            return getValue(qty(n));
        }
    }

    public String getRowError(int n) {
        List<WebElement> l = driver.findElements(error(n));
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    /** "*please insert price between 1580.1 and 1601.9" -> {1580.1, 1601.9}; null if not shown. */
    public double[] getAllowedPriceRange(int n) {
        Matcher m = Pattern.compile("between\\s+([\\d.]+)\\s+and\\s+([\\d.]+)").matcher(getRowError(n));
        return m.find() ? new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2))} : null;
    }

    // ================= Buttons =================
    public void clickAddAnotherRow() {
        click(addRowButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    public void clickSave() {
        click(saveButton);
    }

    public boolean areButtonsDisplayed() {
        return isDisplayed(addRowButton) && isDisplayed(cancelButton) && isDisplayed(saveButton);
    }
}
