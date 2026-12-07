package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Stock "company-info" page, e.g. /indianstocks/large-cap/it-ites/it-software/tcs/company-info */
public class StockDetailsPage extends BasePage {

    private final By companyTitle   = By.cssSelector("h1.company-title");
    private final By codeBadges     = By.cssSelector("span.comp-bagde");
    private final By sectorLink     = By.cssSelector("a[href*='/comp-peer/index/index/type/industry']");
    private final By currentPrice   = By.id("chart_current_price");
    private final By addToWatchlist = By.id("addtowatchlist");
    private final By addToPortfolio = By.id("addtoportfolio");

    public StockDetailsPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the new page to finish loading. Errors thrown mid-navigation are retried. */
    public StockDetailsPage waitForPage() {
        WaitUtils.urlContains(driver, "company-info");
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .ignoring(InvalidSelectorException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(NoSuchElementException.class)
                .until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState"))
                        && visibleTitle() != null);
        return this;
    }

    /** The page has two h1.company-title (desktop + mobile); use the visible one. */
    private WebElement visibleTitle() {
        return driver.findElements(companyTitle).stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
    }

    /** "Tata Consultancy Services Ltd (TCS)" - without the watchlist/portfolio icons' text. */
    public String getCompanyTitle() {
        WebElement h1 = visibleTitle();
        if (h1 == null) return "";
        String t = (String) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].firstChild.textContent;", h1);
        return t == null ? "" : t.trim();
    }

    public String getCode(String exchange) {
        for (WebElement b : driver.findElements(codeBadges)) {
            String text = b.getText().trim();
            if (text.toUpperCase().startsWith(exchange.toUpperCase() + ":")) {
                return text.substring(text.indexOf(':') + 1).trim();
            }
        }
        return "";
    }

    public String getSector() {
        List<WebElement> l = driver.findElements(sectorLink);
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    /** "₹2,575" -> 2575.0 */
    public double getCurrentPrice() {
        String raw = WaitUtils.visible(driver, currentPrice).getText().replaceAll("[^0-9.]", "");
        return raw.isEmpty() ? 0 : Double.parseDouble(raw);
    }

    /** Badge text on the Quality / Valuation / Price Trend cards, e.g. "Very Good". */
    public String getRating(String cardName) {
        By badge = By.xpath("//h3[normalize-space()='" + cardName + "']/following-sibling::span[contains(@class,'badge')]");
        List<WebElement> l = driver.findElements(badge);
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    /** True if an h2/h3 heading starting with this text exists on the page. */
    public boolean hasSection(String heading) {
        By h = By.xpath("//*[self::h2 or self::h3][starts-with(normalize-space(), \"" + heading + "\")]");
        return !driver.findElements(h).isEmpty();
    }

    public boolean isWatchlistButtonPresent() {
        return !driver.findElements(addToWatchlist).isEmpty();
    }

    /** Clicks the eye icon next to the company name (adds the stock to the logged-in user's watchlist). */
    public void clickAddToWatchlist() {
        WebElement btn = driver.findElements(addToWatchlist).stream().filter(WebElement::isDisplayed).findFirst()
                .orElseThrow(() -> new IllegalStateException("Add to Watchlist button not visible"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        btn.click();
        try {
            Thread.sleep(2000); // the page saves via AJAX; give it time before leaving
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean isPortfolioButtonPresent() {
        return !driver.findElements(addToPortfolio).isEmpty();
    }
}
