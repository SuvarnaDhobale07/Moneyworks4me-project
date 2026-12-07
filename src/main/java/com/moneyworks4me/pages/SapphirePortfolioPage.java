package com.moneyworks4me.pages;

import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * My Premium -> Sapphire Diversified / Sapphire Concentrated Portfolio
 * (/stock-advisory/sapphire/sapphire-diversified-portfolio | sapphire-concentrated-portfolio).
 * Sections (h1): BUY (table with checkboxes + "Build Order Now"), Hold, SELL.
 * BUY / Hold columns: Company Name | Market Cap ( Cr.) | Allocation(%) | Buy Date | Trigger Price | Current Price | Return (%)
 * SELL columns: Sr.No. | Company Name | Trigger Percent(%) | BuyDate | Buy Price | Sell Date | Sell Price | Return(%)
 */
public class SapphirePortfolioPage extends BasePage {

    private final By buildOrder = By.id("proceedbuystock");

    public SapphirePortfolioPage(WebDriver driver) {
        super(driver);
    }

    public SapphirePortfolioPage waitForPage() {
        WaitUtils.urlContains(driver, "/stock-advisory/sapphire/");
        WaitUtils.visible(driver, By.tagName("h1"));
        return this;
    }

    public String getTitle() {
        return driver.findElements(By.tagName("h1")).stream().filter(WebElement::isDisplayed)
                .map(h -> h.getText().trim()).findFirst().orElse("");
    }

    public boolean hasSection(String name) {   // BUY / Hold / SELL
        return driver.findElements(By.xpath("//h1[normalize-space()='" + name + "']")).stream().anyMatch(WebElement::isDisplayed);
    }

    /** The table that follows a section heading (BUY / Hold / SELL). */
    private WebElement table(String section) {
        return driver.findElement(By.xpath("(//h1[normalize-space()='" + section + "']/following::table)[1]"));
    }

    public List<String> getColumns(String section) {
        return table(section).findElements(By.xpath("./thead//th")).stream()
                .map(th -> th.getText().replaceAll("\\s+", " ").trim()).filter(s -> !s.isEmpty()).toList();
    }

    /** Rows that are stocks (have a link to the stock page). */
    public List<WebElement> getStockRows(String section) {
        return table(section).findElements(By.xpath("./tbody/tr[.//a[contains(@href,'company-info')]]"));
    }

    /** Value of a column (header text starts with columnStart) in a row. */
    public String cell(String section, WebElement row, String columnStart) {
        List<WebElement> headers = table(section).findElements(By.xpath("./thead//th"));
        int idx = -1;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getAttribute("textContent").replaceAll("\\s+", " ").trim().startsWith(columnStart)) { idx = i; break; }
        }
        if (idx < 0) throw new IllegalArgumentException("No column starting with '" + columnStart + "'");
        List<WebElement> tds = row.findElements(By.tagName("td"));
        int offset = tds.size() - headers.size();
        return tds.get(idx + offset).getAttribute("textContent").replaceAll("\\s+", " ").trim();
    }

    public double number(String section, WebElement row, String columnStart) {
        return NumberUtils.parseAmount(cell(section, row, columnStart));
    }

    public String stockName(WebElement row) {
        return row.findElement(By.cssSelector("a[href*='company-info']")).getText().trim();
    }

    public boolean isBuildOrderPresent() {
        return isPresent(buildOrder);
    }

    /** Ticks the BUY checkbox of a row (selection only - does NOT build/place an order). */
    public void tickBuyRow(WebElement row) {
        WebElement cb = row.findElement(By.cssSelector("input[type=checkbox]"));
        scrollTo(cb);
        if (!cb.isSelected()) jsClick(cb);
    }

    public boolean isBuyRowTicked(WebElement row) {
        return row.findElement(By.cssSelector("input[type=checkbox]")).isSelected();
    }

    public void openStock(WebElement row) {
        WebElement link = row.findElement(By.cssSelector("a[href*='company-info']"));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].removeAttribute('target');", link);
        jsClick(link);
    }
}
