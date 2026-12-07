package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Stock list pages under /best-index/ (Nifty 50, Nifty 500, BSE Sensex, Large/Mid/Small Cap, Top Pharma)
 * share #stock-list-table. Top Gainers and others list stocks in other tables.
 */
public class StockListPage extends BasePage {

    private final By heading        = By.tagName("h1");
    private final By stockTable     = By.id("stock-list-table");
    private final By headerCells    = By.cssSelector("#stock-list-table thead th");
    private final By rows           = By.cssSelector("#stock-list-table tbody tr");
    private final By rowStockLink   = By.cssSelector("a[href*='company-info']");
    private final By anyStockLink   = By.cssSelector("main a[href*='company-info'], table a[href*='company-info']");

    public StockListPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        return driver.findElements(heading).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim())
                .findFirst().orElse("");
    }

    public boolean hasStockTable() {
        try {
            WaitUtils.visible(driver, stockTable);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getColumnNames() {
        return driver.findElements(headerCells).stream()
                .map(th -> th.getText().replaceAll("\\s+", " ").trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Rows that contain a link to a stock page (skips ad / "view more" rows). */
    public List<WebElement> getStockRows() {
        return driver.findElements(rows).stream()
                .filter(r -> !r.findElements(rowStockLink).isEmpty())
                .toList();
    }

    public List<String> getStockNames() {
        return getStockRows().stream()
                .map(r -> r.findElements(rowStockLink).stream()
                        .map(a -> a.getText().trim()).filter(t -> t.length() > 2).findFirst().orElse(""))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Any visible link to a stock analysis page (for pages without #stock-list-table, e.g. Top Gainers). */
    public int countStockLinks() {
        return (int) driver.findElements(anyStockLink).stream().filter(WebElement::isDisplayed).count();
    }

    /** Clicks the stock in row N (1-based) and returns its name. */
    public String openStock(int rowNumber) {
        // a row has several company-info links (name, Q/V/PT badges, hidden mobile copy) - use the visible one with the name
        WebElement link = getStockRows().get(rowNumber - 1).findElements(rowStockLink).stream()
                .filter(a -> a.isDisplayed() && a.getText().trim().length() > 2)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No visible stock name link in row " + rowNumber));
        String name = link.getText().trim();
        // force same tab, then JS click so sticky headers/ads can't swallow it
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].removeAttribute('target'); arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", link);
        return name;
    }
}
