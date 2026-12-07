package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Common actions every page object inherits: click, type, scroll, hover, dropdowns, alerts, waits. */
public abstract class BasePage {

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    // ---------------- Clicking ----------------
    /** Waits until clickable, scrolls to the centre and clicks; uses a JS click if a banner/overlay covers it. */
    protected void click(By locator) {
        WebElement el = WaitUtils.clickable(driver, locator);
        scrollTo(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            jsClick(el);
        }
    }

    protected void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    // ---------------- Typing ----------------
    protected void type(By locator, String text) {
        WebElement el = WaitUtils.visible(driver, locator);
        el.clear();
        el.sendKeys(text);
    }

    /** Select-all + type + TAB (fires change/blur handlers such as field validation). */
    protected void replaceText(By locator, String text) {
        WebElement el = WaitUtils.visible(driver, locator);
        scrollTo(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        if (!text.isEmpty()) el.sendKeys(text);
        el.sendKeys(Keys.TAB);
    }

    // ---------------- Reading ----------------
    protected String getText(By locator) {
        return WaitUtils.visible(driver, locator).getText().trim();
    }

    protected String getValue(By locator) {
        return driver.findElement(locator).getAttribute("value");
    }

    protected boolean isDisplayed(By locator) {
        try {
            return WaitUtils.visible(driver, locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    // ---------------- Scrolling / hover ----------------
    protected void scrollTo(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    protected void scrollTo(By locator) {
        scrollTo(driver.findElement(locator));
    }

    protected void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,0);");
    }

    protected void hover(By locator) {
        WebElement el = WaitUtils.visible(driver, locator);
        scrollTo(el);
        new Actions(driver).moveToElement(el).perform();
    }

    // ---------------- <select> dropdowns ----------------
    protected void selectByVisibleText(By locator, String text) {
        new Select(WaitUtils.visible(driver, locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(driver.findElement(locator)).selectByValue(value);
    }

    protected String getSelectedText(By locator) {
        return new Select(driver.findElement(locator)).getFirstSelectedOption().getText().trim();
    }

    protected List<String> getOptions(By locator) {
        return new Select(driver.findElement(locator)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    // ---------------- Browser alerts ----------------
    /** Accepts a JS alert/confirm if one appears within the timeout; returns its text or "" if none. */
    public String acceptAlertIfPresent(int seconds) {
        try {
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> {
                try {
                    return d.switchTo().alert();
                } catch (NoAlertPresentException e) {
                    return null;
                }
            });
            String text = alert.getText();
            alert.accept();
            return text;
        } catch (Exception e) {
            return "";
        }
    }

    /** Waits for a JS alert/confirm and returns its text WITHOUT closing it ("" if none appears). */
    public String getAlertText(int seconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> {
                try {
                    return d.switchTo().alert().getText();
                } catch (NoAlertPresentException e) {
                    return null;
                }
            });
        } catch (Exception e) {
            return "";
        }
    }

    /** Clicks Cancel on a JS confirm if one appears; returns its text or "" if none. */
    public String dismissAlertIfPresent(int seconds) {
        String text = getAlertText(seconds);
        if (!text.isEmpty()) driver.switchTo().alert().dismiss();
        return text;
    }

    /** Red border set by the site's validation (style border: 1px solid #ff0000). */
    protected boolean hasRedBorder(By locator) {
        String style = driver.findElement(locator).getAttribute("style");
        String color = driver.findElement(locator).getCssValue("border-top-color");
        return (style != null && style.toLowerCase().contains("ff0000")) || "rgba(255, 0, 0, 1)".equals(color);
    }

    // ---------------- Navigation ----------------
    public void goBack() {
        driver.navigate().back();
    }

    public void refresh() {
        driver.navigate().refresh();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
