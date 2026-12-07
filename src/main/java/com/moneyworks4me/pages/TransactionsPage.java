package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Portfolio -> My Portfolio -> Transactions (/portfolio-management/portfolio/transactions).
 *
 * Layout: portfolio <select id="transactiontype">, broker/demat tabs (ul#top-submain-nav), radios
 * Current/Historical/Dividend (name=detailtransaction) and Group by Name/Date (name=grpbytransaction),
 * collapsible "Stocks" (#accordionContent_stocks) and "Mutual Funds" (#accordionContentmf) sections.
 * Each company is its own table; clicking its header opens the transaction rows:
 *   Cams Id | Date | Trxn. Type | Qty | Price | Trxn. Amount | Action (edit, delete, select checkbox)
 */
public class TransactionsPage extends BasePage {

    private final By portfolioDropdown   = By.id("transactiontype");
    private final By brokerTabs          = By.cssSelector("ul#top-submain-nav a.nav-link");
    private final By activeBrokerTab     = By.cssSelector("ul#top-submain-nav a.nav-link.active");
    private final By stocksHeader        = By.cssSelector("#heading_stocks h2");
    private final By fundsHeader         = By.cssSelector("#heading-funds h2");
    private final By stocksContent       = By.id("accordionContent_stocks");
    private final By fundsContent        = By.id("accordionContentmf");
    private final By exportTransactions  = By.id("export-transactions");
    private final By bulkDelete          = By.id("bulkDeleteBtn");
    private final By addTransactionsBtn  = By.xpath("//button[normalize-space()='Add Transactions']");
    private final By addTransactionsMenu = By.xpath("//button[normalize-space()='Add Transactions']/following-sibling::*[contains(@class,'dropdown-menu')]//a");
    private final By rowCheckboxes       = By.cssSelector("input.delete-checkbox");
    private final By openModal           = By.cssSelector(".modal.show");

    public TransactionsPage(WebDriver driver) {
        super(driver);
    }

    public TransactionsPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/portfolio-management/portfolio/transactions");
        return waitForPage();
    }

    public TransactionsPage waitForPage() {
        WaitUtils.urlContains(driver, "/portfolio/transactions");
        WaitUtils.visible(driver, stocksHeader);
        return this;
    }

    // ================= Portfolio dropdown & broker tabs =================
    public List<String> getPortfolioOptions() {
        return getOptions(portfolioDropdown);
    }

    public String getSelectedPortfolio() {
        return getSelectedText(portfolioDropdown);
    }

    public void selectPortfolio(String text) {
        selectByVisibleText(portfolioDropdown, text);
        waitForPage();
    }

    public List<String> getBrokerTabNames() {
        return driver.findElements(brokerTabs).stream().map(a -> a.getText().replaceAll("\\s+", " ").trim()).toList();
    }

    public void openBrokerTab(String name) {
        WebElement tab = driver.findElements(brokerTabs).stream()
                .filter(a -> a.getText().trim().equalsIgnoreCase(name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Tab '" + name + "' not found: " + getBrokerTabNames()));
        scrollTo(tab);
        jsClick(tab);
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> getActiveBrokerTab().equalsIgnoreCase(name));
    }

    public String getActiveBrokerTab() {
        List<WebElement> l = driver.findElements(activeBrokerTab);
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    // ================= Radio buttons =================
    /** View: current / historical / dividend.  Group by: name / date. */
    public void chooseRadio(String radioId) {
        WebElement radio = driver.findElement(By.id(radioId));
        scrollTo(radio);
        if (!radio.isSelected()) jsClick(radio);
        pause(2500); // list reloads by AJAX
    }

    public boolean isRadioSelected(String radioId) {
        return driver.findElement(By.id(radioId)).isSelected();
    }

    // ================= Sections =================
    public void expandStocks() {
        expand(stocksHeader, stocksContent);
    }

    public void expandMutualFunds() {
        expand(fundsHeader, fundsContent);
    }

    private void expand(By header, By content) {
        WebElement c = driver.findElement(content);
        if (!c.getAttribute("class").contains("show")) {
            jsClick(driver.findElement(header));
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> c.getAttribute("class").contains("show"));
        }
    }

    public boolean isStocksExpanded() {
        return driver.findElement(stocksContent).getAttribute("class").contains("show");
    }

    /** Company names listed in the Stocks section (one table per company). */
    public List<String> getStockCompanies() {
        return driver.findElement(stocksContent).findElements(By.cssSelector("thead th.toggle-head")).stream()
                .map(th -> th.getAttribute("textContent").replaceAll("\\s+", " ").trim())
                .filter(s -> !s.isEmpty()).toList();
    }

    public List<String> getFundSchemes() {
        return driver.findElement(fundsContent).findElements(By.cssSelector("thead th.toggle-head")).stream()
                .map(th -> th.getAttribute("textContent").replaceAll("\\s+", " ").trim())
                .filter(s -> !s.isEmpty()).toList();
    }

    /** Opens a company's transactions (by position, 1-based) and returns the rows container. */
    public WebElement openCompany(int position) {
        List<WebElement> heads = driver.findElement(stocksContent).findElements(By.cssSelector("thead th.toggle-head"));
        WebElement head = heads.get(position - 1);
        String targetId = head.getAttribute("data-bs-target").replace("#", "");
        WebElement body = driver.findElement(By.id(targetId));
        if (!body.getAttribute("class").contains("show")) {
            scrollTo(head);
            jsClick(head);
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> body.getAttribute("class").contains("show"));
        }
        return body;
    }

    public String getCompanyName(int position) {
        return getStockCompanies().get(position - 1);
    }

    public List<String> getTransactionColumns(WebElement companyBody) {
        return companyBody.findElements(By.tagName("th")).stream()
                .map(th -> th.getText().replaceAll("\\s+", " ").trim()).filter(s -> !s.isEmpty()).toList();
    }

    public List<WebElement> getTransactionRows(WebElement companyBody) {
        return companyBody.findElements(By.cssSelector("tbody tr")).stream()
                .filter(r -> r.findElements(By.tagName("td")).size() >= 6).toList();
    }

    /** Cell text of a transaction row by column name. */
    public String cell(WebElement companyBody, WebElement row, String column) {
        List<String> cols = getTransactionColumns(companyBody);
        int idx = cols.indexOf(column);
        if (idx < 0) throw new IllegalArgumentException("No column " + column + " in " + cols);
        // first <td> is a hidden sticky helper cell, so data cells are shifted by one
        List<WebElement> tds = row.findElements(By.tagName("td"));
        int offset = tds.size() - cols.size();
        return tds.get(idx + offset).getText().trim();
    }

    public double cellNumber(WebElement companyBody, WebElement row, String column) {
        return NumberUtils.parseAmount(cell(companyBody, row, column));
    }

    public boolean rowHasEditDeleteAndCheckbox(WebElement row) {
        return !row.findElements(editLink).isEmpty()
                && !row.findElements(deleteLink).isEmpty()
                && !row.findElements(rowCheckboxes).isEmpty();
    }

    // Stock edit -> #transCurrentEditTransactionModal, MF edit -> #myEditMfTransactionModal.
    // Delete -> browser confirm("Do you want to Delete Bought Transaction?") (deleteTransStock / deleteTransMf).
    private final By editLink   = By.cssSelector("a[data-bs-target='#transCurrentEditTransactionModal'], a[data-bs-target='#myEditMfTransactionModal']");
    private final By deleteLink = By.xpath(".//a[contains(@onclick,'deleteTransStock') or contains(@onclick,'deleteTransMf')]");

    // ================= Row actions =================
    public void clickEdit(WebElement row) {
        jsClick(row.findElement(editLink));
    }

    /** Clicks the trash icon. The site then shows a browser confirm() - accept or dismiss it with BasePage helpers. */
    public void clickDelete(WebElement row) {
        jsClick(row.findElement(deleteLink));
    }

    // ================= Section-aware helpers (section = "Stocks" or "Mutual Funds") =================
    private By content(String section) {
        return section.toLowerCase().startsWith("mutual") ? fundsContent : stocksContent;
    }

    public void expand(String section) {
        if (section.toLowerCase().startsWith("mutual")) expandMutualFunds(); else expandStocks();
    }

    /**
     * Opens the company / scheme whose name starts with the text and returns its rows container.
     * Rows are loaded only when the group is opened, so this waits for them.
     */
    public WebElement openGroup(String section, String nameStartsWith) {
        expand(section);
        WebElement head = driver.findElement(content(section)).findElements(By.cssSelector("thead th.toggle-head")).stream()
                .filter(th -> th.getAttribute("textContent").replaceAll("\\s+", " ").trim().toLowerCase()
                        .startsWith(nameStartsWith.toLowerCase()))
                .findFirst().orElse(null);
        if (head == null) return null;
        WebElement body = driver.findElement(By.id(head.getAttribute("data-bs-target").replace("#", "")));
        if (!body.getAttribute("class").contains("show")) {
            scrollTo(head);
            jsClick(head);
        }
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> body.getAttribute("class").contains("show") && !getTransactionRows(body).isEmpty());
        } catch (Exception emptyGroup) {
            // group exists but has no rows
        }
        return body;
    }

    /** Row with this date (as listed, e.g. "27 Nov 2026") and quantity, or null. */
    public WebElement findRow(WebElement body, String listedDate, double qty) {
        if (body == null) return null;
        for (WebElement row : getTransactionRows(body)) {
            if (cell(body, row, "Date").equalsIgnoreCase(listedDate)
                    && Math.abs(cellNumber(body, row, "Qty") - qty) < 0.0001) {
                return row;
            }
        }
        return null;
    }

    // ================= Edit dialogs =================
    private final By stockEditModal = By.id("transCurrentEditTransactionModal");
    private final By mfEditModal    = By.id("myEditMfTransactionModal");

    public boolean isStockEditOpen() {
        return driver.findElement(stockEditModal).getAttribute("class").contains("show");
    }

    public boolean isMfEditOpen() {
        return driver.findElement(mfEditModal).getAttribute("class").contains("show");
    }

    /** Values shown in the stock edit dialog (company and type are read-only). */
    public String stockEditValue(String field) {    // companyname, transType, datepicker, quantity, price
        return getValue(By.id("transCurrent" + field));
    }

    public String mfEditValue(String field) {       // companyname, transType, datepicker, nav, units, amount
        return getValue(By.id("mf" + field));
    }

    public boolean isStockEditFieldReadOnly(String field) {
        WebElement e = driver.findElement(By.id("transCurrent" + field));
        return e.getAttribute("readonly") != null || !e.isEnabled();
    }

    public boolean isMfEditFieldReadOnly(String field) {
        WebElement e = driver.findElement(By.id("mf" + field));
        return e.getAttribute("readonly") != null || !e.isEnabled();
    }

    public void setStockEditValue(String field, String value) {
        replaceText(By.id("transCurrent" + field), value);
    }

    public void setMfEditValue(String field, String value) {
        replaceText(By.id("mf" + field), value);
    }

    /** Clicks Save in the open edit dialog; the site answers with a browser alert (read it with getAlertText). */
    public void saveEditDialog() {
        By dialog = isMfEditOpen() ? mfEditModal : stockEditModal;
        WebElement save = driver.findElement(dialog).findElements(By.xpath(".//button[normalize-space()='Save']")).stream()
                .filter(WebElement::isDisplayed).findFirst().orElseThrow();
        jsClick(save);
    }

    // ================= Bulk delete =================
    public boolean isDeleteSelectedEnabled() {
        return driver.findElement(bulkDelete).isEnabled();
    }

    public int countTickedRows() {
        return (int) driver.findElements(By.cssSelector("input.delete-checkbox")).stream().filter(WebElement::isSelected).count();
    }

    public void untickAll() {
        driver.findElements(By.cssSelector("input.delete-checkbox")).stream()
                .filter(WebElement::isSelected).forEach(this::jsClick);
    }

    /** Real click (not JS) so the page's change handler enables "Delete Selected". */
    public void tickRow(WebElement row) {
        WebElement cb = row.findElement(rowCheckboxes);
        scrollTo(cb);
        if (!cb.isSelected()) {
            try {
                cb.click();
            } catch (Exception covered) {
                jsClick(cb);
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", cb);
            }
        }
    }

    public boolean isRowTicked(WebElement row) {
        return row.findElement(rowCheckboxes).isSelected();
    }

    public String waitForModal() {
        WebElement modal = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> d.findElements(openModal).stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
        return modal.getAttribute("id");
    }

    /** Text inputs / selects inside the open dialog that already hold a value (edit form is pre-filled). */
    public long countPrefilledFieldsInModal() {
        WebElement modal = driver.findElements(openModal).stream().filter(WebElement::isDisplayed).findFirst().orElseThrow();
        return modal.findElements(By.cssSelector("input:not([type=hidden]):not([type=checkbox]):not([type=radio]), select")).stream()
                .filter(WebElement::isDisplayed)
                .filter(e -> e.getAttribute("value") != null && !e.getAttribute("value").isBlank())
                .count();
    }

    /** Closes the open dialog with its Cancel / Close / × button. */
    public void cancelModal() {
        WebElement modal = driver.findElements(openModal).stream().filter(WebElement::isDisplayed).findFirst().orElseThrow();
        List<WebElement> buttons = modal.findElements(By.xpath(".//*[@data-bs-dismiss='modal' or @data-dismiss='modal'"
                + " or normalize-space()='Cancel' or normalize-space()='No' or normalize-space()='Close']"));
        WebElement close = buttons.stream().filter(WebElement::isDisplayed).findFirst()
                .orElseThrow(() -> new IllegalStateException("No cancel/close button in dialog"));
        jsClick(close);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> !modal.isDisplayed());
    }

    /** Confirms the open dialog (Yes / Delete / Confirm / OK). Changes data - used only by @modifies-data scenarios. */
    public void confirmModal() {
        WebElement modal = driver.findElements(openModal).stream().filter(WebElement::isDisplayed).findFirst().orElseThrow();
        List<String> words = List.of("yes", "delete", "confirm", "ok", "remove");
        WebElement btn = modal.findElements(By.xpath(".//button | .//a[contains(@class,'btn')]")).stream()
                .filter(WebElement::isDisplayed)
                .filter(b -> words.stream().anyMatch(w -> b.getText().trim().toLowerCase().startsWith(w)))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No confirm button in dialog " + modal.getAttribute("id")));
        jsClick(btn);
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> !modal.isDisplayed());
    }

    /** 1-based position of the first company whose name contains the text, or -1. */
    public int findCompany(String nameContains) {
        List<String> names = getStockCompanies();
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).toLowerCase().contains(nameContains.toLowerCase())) return i + 1;
        }
        return -1;
    }

    public boolean isAnyModalOpen() {
        return driver.findElements(openModal).stream().anyMatch(WebElement::isDisplayed);
    }

    public void clickDeleteSelected() {
        jsClick(driver.findElement(bulkDelete));
    }

    // ================= Toolbar =================
    public boolean isExportPresent() {
        return isPresent(exportTransactions);
    }

    public boolean isDeleteSelectedPresent() {
        return isPresent(bulkDelete);
    }

    public List<String> openAddTransactionsMenu() {
        click(addTransactionsBtn);
        WaitUtils.visible(driver, addTransactionsMenu);
        return driver.findElements(addTransactionsMenu).stream().map(a -> a.getText().trim()).toList();
    }

    public void chooseAddTransaction(String option) {
        openAddTransactionsMenu();
        WebElement link = driver.findElements(addTransactionsMenu).stream()
                .filter(a -> a.getText().trim().equalsIgnoreCase(option)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No '" + option + "' in Add Transactions menu"));
        link.click();
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
