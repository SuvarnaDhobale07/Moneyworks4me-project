package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Header search: click the search box -> popup (#searchModal) -> type in #popupsearch -> #search-stock-list. */
public class SearchComponent extends BasePage {

    private final By headerSearchBox = By.id("header-search-box");
    private final By searchTriggers  = By.cssSelector("[data-bs-target='#searchModal']");
    private final By searchModal     = By.id("searchModal");
    private final By popupInput      = By.id("popupsearch");
    private final By resultList      = By.id("search-stock-list");
    private final By resultHeadings  = By.cssSelector("#search-stock-list li.sm-arrange");
    private final By resultRows      = By.cssSelector("#search-stock-list li.d-flex");
    private final By rowNameLink     = By.cssSelector("a.nav-link");
    private final By rowPrice        = By.cssSelector("span.text-darkblue");

    public SearchComponent(WebDriver driver) {
        super(driver);
    }

    /** Opens the search popup from whichever trigger is visible (desktop header box or mobile search icon). */
    public SearchComponent openSearch() {
        if (isDisplayed(popupInput)) return this;
        WaitUtils.visible(driver, searchTriggers);
        WebElement trigger = driver.findElements(headerSearchBox).stream().filter(WebElement::isDisplayed).findFirst()
                .orElseGet(() -> driver.findElements(searchTriggers).stream().filter(WebElement::isDisplayed)
                        .findFirst().orElseThrow(() -> new IllegalStateException("No visible search trigger")));
        try {
            trigger.click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", trigger);
        }
        WaitUtils.visible(driver, popupInput);
        return this;
    }

    public boolean isSearchPopupDisplayed() {
        return isDisplayed(searchModal) && isDisplayed(popupInput);
    }

    /** Types the term and waits for results. The live search can miss the first keystrokes, so it retries once. */
    public SearchComponent search(String term) {
        WebElement input = WaitUtils.visible(driver, popupInput);
        input.clear();
        input.sendKeys(term);
        if (!waitForResults(8)) {
            input.sendKeys(Keys.END, " ");
            input.sendKeys(Keys.BACK_SPACE);
            waitForResults(8);
        }
        return this;
    }

    private boolean waitForResults(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> hasResults());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasResults() {
        List<WebElement> list = driver.findElements(resultList);
        return !list.isEmpty()
                && !list.get(0).getAttribute("class").contains("d-none")
                && !driver.findElements(resultRows).isEmpty();
    }

    public List<String> getResultHeadings() {
        return driver.findElements(resultHeadings).stream().map(e -> e.getText().trim()).toList();
    }

    public List<String> getResultNames() {
        return driver.findElements(resultRows).stream()
                .map(r -> r.findElements(rowNameLink))
                .filter(l -> !l.isEmpty())
                .map(l -> l.get(0).getText().trim())
                .toList();
    }

    /** Price shown next to each result ("" if a row has none). */
    public List<String> getResultPrices() {
        return driver.findElements(resultRows).stream()
                .map(r -> r.findElements(rowPrice))
                .map(l -> l.isEmpty() ? "" : l.get(0).getText().trim())
                .toList();
    }

    /** Clicks the first result whose name contains the given text (case-insensitive). */
    public void selectResult(String nameContains) {
        String want = nameContains.toLowerCase();
        List<WebElement> links = driver.findElements(resultRows).stream()
                .map(r -> r.findElements(rowNameLink))
                .filter(l -> !l.isEmpty())
                .map(l -> l.get(0))
                .filter(a -> !a.getText().contains("(Merged)"))
                .toList();
        // prefer "Infosys Ltd." (starts with) over "Slone Infosystems Ltd." (contains)
        WebElement match = links.stream().filter(a -> a.getText().toLowerCase().startsWith(want)).findFirst()
                .orElseGet(() -> links.stream().filter(a -> a.getText().toLowerCase().contains(want)).findFirst().orElse(null));
        if (match != null) {
            match.click();
            return;
        }
        throw new IllegalStateException("No search result containing '" + nameContains + "'. Results: " + getResultNames());
    }
}
