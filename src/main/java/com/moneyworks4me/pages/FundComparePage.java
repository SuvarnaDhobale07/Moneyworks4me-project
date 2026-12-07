package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Fund Compare: pick Fund 1 / Fund 2 from autocomplete, click Compare -> /compare-funds/result/... */
public class FundComparePage extends BasePage {

    private final By compareButton = By.id("compare");
    private final By compareTable  = By.xpath("//table[.//td[contains(normalize-space(),'Benchmark')]]");
    private final By headerCells   = By.xpath("//table[.//td[contains(normalize-space(),'Benchmark')]]//thead//th");

    public FundComparePage(WebDriver driver) {
        super(driver);
    }

    private By fundInput(int slot) {
        return By.id("schemename" + slot);
    }

    private By suggestion(String option) {
        return By.xpath("//ul[contains(@class,'ui-autocomplete')]//a[normalize-space()=\"" + option + "\"]");
    }

    public boolean areFundInputsDisplayed() {
        return isDisplayed(fundInput(1)) && isDisplayed(fundInput(2));
    }

    /** Types the search text in Fund 1/2 and clicks the exact suggestion. */
    public FundComparePage selectFund(int slot, String searchText, String option) {
        WebElement input = WaitUtils.visible(driver, fundInput(slot));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        input.clear();
        input.sendKeys(searchText);
        WaitUtils.clickable(driver, suggestion(option)).click();
        return this;
    }

    public String getSelectedFund(int slot) {
        return driver.findElement(fundInput(slot)).getAttribute("value");
    }

    public void clickCompare() {
        click(compareButton);
        WaitUtils.urlContains(driver, "/compare-funds/result/");
    }

    /** Column headers after comparing = the two fund names. */
    public List<String> getComparedFunds() {
        WaitUtils.visible(driver, compareTable);
        return driver.findElements(headerCells).stream()
                .map(th -> th.getText().trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Values of a row, e.g. "Expense(%)" -> ["0.53", "0.57"]. */
    public List<String> getRowValues(String rowLabel) {
        By cells = By.xpath("//table[.//td[contains(normalize-space(),'Benchmark')]]//tr[td[1][starts-with(normalize-space(),\""
                + rowLabel + "\")]]/td[position()>1]");
        return driver.findElements(cells).stream().map(td -> td.getText().trim()).toList();
    }
}
