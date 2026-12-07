package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Portfolio -> Portfolio Verdict (/portfolio-verdict). */
public class PortfolioVerdictPage extends BasePage {

    private final By reportTitle     = By.xpath("//h4[contains(normalize-space(),'Portfolio Analysis Report')]");
    private final By tocTitle        = By.id("portfolio-verdict-toc-title");
    private final By aspectTable     = By.xpath("//table[.//th[normalize-space()='Aspect'] and .//th[normalize-space()='Flag']]");
    private final By aspectRows      = By.xpath("//table[.//th[normalize-space()='Aspect'] and .//th[normalize-space()='Flag']]/tbody/tr");
    private final By downloadReport  = By.id("openPdfBtn");
    private final By toggleButton    = By.id("togglePortfolioBtn");

    public PortfolioVerdictPage(WebDriver driver) {
        super(driver);
    }

    public PortfolioVerdictPage waitForReport() {
        WaitUtils.urlContains(driver, "/portfolio-verdict");
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> !d.findElements(reportTitle).isEmpty());
        return this;
    }

    /** e.g. "Master Portfolio Analysis Report" */
    public String getReportTitle() {
        return driver.findElements(reportTitle).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim()).findFirst().orElse("");
    }

    public boolean isTableOfContentsDisplayed() {
        return isDisplayed(tocTitle);
    }

    public int getAspectRowCount() {
        WaitUtils.visible(driver, aspectTable);
        return driver.findElements(aspectRows).size();
    }

    public boolean hasSection(String heading) {
        return !driver.findElements(By.xpath("//*[self::h2 or self::h3][starts-with(normalize-space(),\"" + heading + "\")]")).isEmpty();
    }

    public boolean isDownloadReportPresent() {
        return !driver.findElements(downloadReport).isEmpty();
    }

    public String getToggleButtonText() {
        List<WebElement> l = driver.findElements(toggleButton);
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    /** "Change To Omega" / back to Master: switches which portfolio the report shows (view only). */
    public void clickToggle() {
        String before = getReportTitle();
        click(toggleButton);
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> !getReportTitle().isEmpty() && !getReportTitle().equals(before));
    }
}
