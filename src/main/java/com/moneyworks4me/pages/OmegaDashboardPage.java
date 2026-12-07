package com.moneyworks4me.pages;

import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * My Premium -> Omega (/roboadvisor/dashboard -> /roboadvisor/dashboard/investment-action).
 * Summary table: Action | Stocks (No.) | Mutual Funds (No.) | Gold | Total, rows Buy and Sell.
 */
public class OmegaDashboardPage extends BasePage {

    private final By heading       = By.xpath("//h1[contains(normalize-space(),'Your Investment Action')]");
    private final By summaryTable  = By.xpath("//table[.//*[normalize-space()='Action'] and .//*[starts-with(normalize-space(),'Stocks (No.)')]]");
    private final By radReport     = By.xpath("//a[contains(@href,'/roboadvisor/dashboard/rad-report')]");
    private final By riskProfile   = By.xpath("//*[starts-with(normalize-space(),'Risk Profile')]");
    private final By networth      = By.xpath("//*[contains(normalize-space(),'Portfolio Networth') and string-length(normalize-space())<60]");
    private final By netCash       = By.xpath("//*[normalize-space()='Net Cash Required :' or normalize-space()='Net Cash Required:']");

    public OmegaDashboardPage(WebDriver driver) {
        super(driver);
    }

    public OmegaDashboardPage waitForPage() {
        WaitUtils.urlContains(driver, "/roboadvisor/dashboard");
        WaitUtils.visible(driver, heading);
        return this;
    }

    public String getHeading() {
        return getText(heading).replaceAll("\\s+", " ");
    }

    public List<String> getSummaryColumns() {
        WebElement t = WaitUtils.visible(driver, summaryTable);
        return t.findElements(By.xpath(".//tr[1]/*")).stream()
                .map(c -> c.getText().replaceAll("\\s+", " ").trim()).toList();
    }

    /** Cells of the "Buy" or "Sell" row, first cell = the action name. */
    public List<String> getSummaryRow(String action) {
        WebElement t = WaitUtils.visible(driver, summaryTable);
        return t.findElements(By.xpath(".//tr[*[1][normalize-space()='" + action + "']]/*")).stream()
                .map(c -> c.getText().replaceAll("\\s+", " ").trim()).toList();
    }

    /** "₹1,15,08,944(12)" -> 11508944 ; "₹- (-)" -> 0 */
    public double amount(String cell) {
        return NumberUtils.parseAmount(cell.replace("₹", ""));
    }

    public boolean isRadReportLinkPresent() {
        return driver.findElements(radReport).stream().anyMatch(WebElement::isDisplayed);
    }

    public void openRadReport() {
        WebElement link = driver.findElements(radReport).stream().filter(WebElement::isDisplayed).findFirst().orElseThrow();
        jsClick(link);
    }

    public String getRiskProfileText() {
        return driver.findElements(riskProfile).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().replaceAll("\\s+", " ").trim()).findFirst().orElse("");
    }

    public String getNetworthText() {
        return driver.findElements(networth).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().replaceAll("\\s+", " ").trim()).findFirst().orElse("");
    }

    public boolean isNetCashShown() {
        return driver.findElements(netCash).stream().anyMatch(WebElement::isDisplayed);
    }

    /** e.g. "Stocks Net Deployment", "Fund Net Deployment", "Gold Deployment" */
    public boolean hasSection(String text) {
        return !driver.findElements(By.xpath("//*[contains(normalize-space(text()),\"" + text + "\")]")).isEmpty();
    }
}
