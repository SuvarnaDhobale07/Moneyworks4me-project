package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Header mega-menus: Stocks, Funds, Portfolio, ... (Bootstrap dropdown buttons). Reusable for every top menu. */
public class TopMenu extends BasePage {

    public TopMenu(WebDriver driver) {
        super(driver);
    }

    private By menuButton(String menu) {
        return By.xpath("//li[contains(@class,'dropdown')]/*[contains(@class,'dropdown-toggle') and normalize-space()='" + menu + "']");
    }

    private By menuLinks(String menu) {
        return By.xpath("//li[contains(@class,'dropdown')][*[contains(@class,'dropdown-toggle') and normalize-space()='" + menu + "']]"
                + "//*[contains(@class,'mega-menu') or contains(@class,'dropdown-menu')]//a[@href]");
    }

    public TopMenu open(String menu) {
        click(menuButton(menu));
        WaitUtils.visible(driver, menuLinks(menu));
        return this;
    }

    public boolean isOpen(String menu) {
        return driver.findElements(menuLinks(menu)).stream().anyMatch(WebElement::isDisplayed);
    }

    /** First line of each link's text, e.g. "Nifty 50" (subtitle and "New"/"Popular" tags removed). */
    public List<String> getItemNames(String menu) {
        return driver.findElements(menuLinks(menu)).stream()
                .filter(WebElement::isDisplayed)
                .map(this::itemName)
                .filter(s -> !s.isBlank())
                .toList();
    }

    /** Clicks a menu item; if the menu re-rendered (stale element), opens the menu again and retries once. */
    public void clickItem(String menu, String item) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement link = driver.findElements(menuLinks(menu)).stream()
                        .filter(a -> itemName(a).equalsIgnoreCase(item))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("'" + item + "' not in " + menu + " menu: " + getItemNames(menu)));
                try {
                    link.click();
                } catch (org.openqa.selenium.StaleElementReferenceException stale) {
                    throw stale;
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
                }
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException stale) {
                if (attempt == 2) throw stale;
                try {
                    Thread.sleep(1500); // header menu re-renders while the page finishes loading
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                open(menu);
            }
        }
    }

    /** Menu title is the link's first <span> (e.g. "Fund Screener"); fall back to the first text line. */
    private String itemName(WebElement a) {
        List<WebElement> spans = a.findElements(By.xpath("./span[normalize-space()]"));
        String name = !spans.isEmpty()
                ? spans.get(0).getAttribute("textContent")
                : a.getAttribute("textContent").trim().split("\\R")[0];
        return name.replaceAll("\\s+", " ").replaceAll("\\s*(Popular|New)$", "").trim();
    }

    /** href of a menu item, e.g. to check an external link without opening it. */
    public String getItemHref(String menu, String item) {
        return driver.findElements(menuLinks(menu)).stream()
                .filter(a -> itemName(a).equalsIgnoreCase(item))
                .map(a -> a.getAttribute("href"))
                .findFirst().orElse("");
    }

    public String getItemTarget(String menu, String item) {
        return driver.findElements(menuLinks(menu)).stream()
                .filter(a -> itemName(a).equalsIgnoreCase(item))
                .map(a -> a.getAttribute("target"))
                .findFirst().orElse("");
    }
}
