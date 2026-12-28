package com.moneyworks4me.pages;

import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * SIP, CAGR and Retirement calculators.
 * Inputs are number boxes (SIP/Retirement ids end with "-in", e.g. monthly-investment-in; CAGR uses initial-investment).
 * Results: SIP/CAGR use .calc-summary-hero and .calc-tile; Retirement shows values under text labels.
 */
public class CalculatorPage extends BasePage {

    private final By summaryHero = By.cssSelector(".calc-summary-hero");
    private final By heading     = By.tagName("h1");

    public CalculatorPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        return driver.findElements(heading).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim()).findFirst().orElse("");
    }

    public boolean isInputDisplayed(String inputId) {
        return isDisplayed(By.id(inputId));
    }

    public String getInputValue(String inputId) {
        return driver.findElement(By.id(inputId)).getAttribute("value");
    }

    /** Replaces the value of a number box and fires input/change so the calculator recalculates. */
    public void setInput(String inputId, String value) {
        WebElement input = WaitUtils.visible(driver, By.id(inputId));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
        input.sendKeys(Keys.TAB);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));"
              + "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", input);
        pause(800);
    }

    // ---------- SIP / CAGR ----------
    /** Big result, e.g. "26.21 Lakhs" (SIP total) or "12.47%" (CAGR). */
    public String getSummaryValue() {
        return WaitUtils.visible(driver, summaryHero).getText().trim();
    }

    /** Value of a tile by its label, e.g. "Total Investment", "Est. Returns", "Absolute Gain". */
    public String getTileValue(String label) {
        return tileOrLabelValue(label);
    }

    // ---------- Retirement ----------
    /** Retirement values sit in the element after a label, e.g. "Corpus Required" -> "7.64 Crores". */
    public String getLabelValue(String label) {
        return tileOrLabelValue(label);
    }

    public String getRetirementReadiness() {
        List<WebElement> l = driver.findElements(By.xpath(
                "//*[normalize-space()='Retirement Readiness']/ancestor::div[1]/following-sibling::div[1]//span[contains(@class,'badge')]"));
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    private String tileOrLabelValue(String label) {
        // label text may contain <br> ("Corpus<br>Required"), so compare with spaces normalised
        By value = By.xpath("//div[normalize-space(translate(.,' ',' '))=\"" + label + "\"]/following-sibling::div[1]");
        List<WebElement> l = driver.findElements(value);
        if (l.isEmpty()) {
            // labels written as "Corpus<br>Required" have no space in textContent
            value = By.xpath("//div[normalize-space(.)=\"" + label.replace(" ", "") + "\"]/following-sibling::div[1]");
            l = driver.findElements(value);
        }
        return l.stream().filter(WebElement::isDisplayed).map(e -> e.getText().trim()).findFirst()
                .orElse(l.isEmpty() ? "" : l.get(0).getAttribute("textContent").trim());
    }

    // ---------- FD compounding (segmented buttons: Yearly / Half-Yearly / Quarterly / Monthly) ----------
    private By segment(String name) {
        return By.xpath("//button[contains(@class,'calc-segmented__item') and normalize-space()='" + name + "']");
    }

    public void chooseSegment(String name) {
        click(segment(name));
        pause(800);
    }

    /** Text of the active segmented button, e.g. "Yearly". */
    public String getActiveSegment() {
        return driver.findElements(By.cssSelector(".calc-segmented__item.is-active")).stream()
                .map(e -> e.getText().trim()).findFirst().orElse("");
    }

    public double getAmount(String text) {
        return NumberUtils.parseAmount(text);
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
