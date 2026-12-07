package com.moneyworks4me.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** /mutual-fund/screener - filters on the left, result table and "N Funds found". */
public class FundScreenerPage extends BasePage {

    private final By resultRows   = By.cssSelector("table.list-table tbody tr");
    private final By headerCells  = By.cssSelector("table.list-table thead th");
    private final By fundLink     = By.cssSelector("a[href*='fund-analysis']");
    // "37 Funds found" may be split across tags (<b>37</b> Funds found): take the innermost element holding the whole phrase
    private final By fundsFound   = By.xpath("//*[contains(normalize-space(.),'Funds found')][not(*[contains(normalize-space(.),'Funds found')])]");
    private final By fundHouseBox = By.cssSelector("input[id^='fundHouse-']");

    public FundScreenerPage(WebDriver driver) {
        super(driver);
    }

    public FundScreenerPage waitForResults() {
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> !getFundNames().isEmpty());
        return this;
    }

    /** Number in "37 Funds found". */
    public int getFundsFoundCount() {
        List<WebElement> l = driver.findElements(fundsFound);
        if (l.isEmpty()) return -1;
        Matcher m = Pattern.compile("(\\d+)").matcher(l.get(0).getText());
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    public List<String> getFundNames() {
        return driver.findElements(resultRows).stream()
                .map(r -> r.findElements(fundLink))
                .filter(l -> !l.isEmpty())
                .map(l -> l.get(0).getText().trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public List<String> getColumnNames() {
        return driver.findElements(headerCells).stream()
                .map(th -> th.getText().trim().split("\\R")[0].trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public int getFundHouseFilterCount() {
        return driver.findElements(fundHouseBox).size();
    }
}
