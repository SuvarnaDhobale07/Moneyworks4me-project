package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Fund list pages with #mfTable: Find Best Funds, Best Small Cap Funds, Best Flexi Cap Funds,
 * Best Large Cap Funds, Nifty Index Funds.
 */
public class FundListPage extends BasePage {

    private final By heading     = By.tagName("h1");
    private final By fundTable   = By.id("mfTable");
    private final By headerCells = By.cssSelector("#mfTable thead th");
    private final By rows        = By.cssSelector("#mfTable tbody tr");
    private final By fundLink    = By.cssSelector("a[href*='fund-analysis']");
    private final By directPlan  = By.id("pt_direct");
    private final By regularPlan = By.id("pt_regular");
    private final By bothPlans   = By.id("pt_both");

    public FundListPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        return driver.findElements(heading).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim()).findFirst().orElse("");
    }

    public boolean hasFundTable() {
        try {
            WaitUtils.visible(driver, fundTable);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Header text is cleaned: only the first line of each cell (cells also hold tooltip scripts). */
    public List<String> getColumnNames() {
        return driver.findElements(headerCells).stream()
                .map(th -> th.getText().trim().split("\\R")[0].trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public List<WebElement> getFundRows() {
        return driver.findElements(rows).stream()
                .filter(r -> !r.findElements(fundLink).isEmpty())
                .toList();
    }

    public List<String> getFundNames() {
        return getFundRows().stream()
                .map(r -> r.findElement(fundLink).getText().trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public boolean arePlanFiltersShown() {
        return !driver.findElements(directPlan).isEmpty()
                && !driver.findElements(regularPlan).isEmpty()
                && !driver.findElements(bothPlans).isEmpty();
    }

    /** Clicks the fund name in row N (1-based), in the same tab, and returns the name. */
    public String openFund(int rowNumber) {
        WebElement link = getFundRows().get(rowNumber - 1).findElement(fundLink);
        String name = link.getText().trim();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].removeAttribute('target'); arguments[0].scrollIntoView({block:'center'});", link);
        js.executeScript("arguments[0].click();", link);
        return name;
    }
}
