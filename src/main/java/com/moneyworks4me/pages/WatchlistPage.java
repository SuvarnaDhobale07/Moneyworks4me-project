package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Portfolio -> Watchlist (/portfolio-management/watch-list). */
public class WatchlistPage extends BasePage {

    private final By heading      = By.tagName("h1");
    private final By searchInput  = By.id("stocksearchinput");
    private final By table        = By.cssSelector("table.watchlist-table");
    private final By headerCells  = By.cssSelector("table.watchlist-table thead th");
    private final By rows         = By.cssSelector("table.watchlist-table tbody tr");
    private final By stockLink    = By.cssSelector("a[href*='company-info']");
    private final By removeButton = By.cssSelector("button.remove-stock");

    public WatchlistPage(WebDriver driver) {
        super(driver);
    }

    public WatchlistPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/portfolio-management/watch-list/");
        return waitForPage();
    }

    public WatchlistPage waitForPage() {
        WaitUtils.urlContains(driver, "/watch-list");
        WaitUtils.visible(driver, heading);
        return this;
    }

    public String getHeading() {
        return getText(heading);
    }

    public boolean isAddSearchDisplayed() {
        return isDisplayed(searchInput);
    }

    public boolean isTableDisplayed() {
        return isDisplayed(table);
    }

    public List<String> getColumnNames() {
        return driver.findElements(headerCells).stream()
                .map(th -> th.getText().replaceAll("\\s+", " ").trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public List<String> getStockNames() {
        return driver.findElements(rows).stream()
                .flatMap(r -> r.findElements(stockLink).stream())
                .map(a -> a.getText().trim())
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }

    public boolean containsStock(String name) {
        return getStockNames().stream().anyMatch(s -> s.toLowerCase().contains(name.toLowerCase()));
    }

    // ---------- Group by radio buttons: company / sector / marketcap ----------
    public void groupBy(String radioId) {
        WebElement radio = driver.findElement(By.id(radioId));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", radio);
        if (!radio.isSelected()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        }
    }

    public boolean isGroupSelected(String radioId) {
        return driver.findElement(By.id(radioId)).isSelected();
    }

    // ---------- Remove (changes account data) ----------
    /** Clicks the X in the row of this stock and accepts the confirmation (browser alert or modal) if shown. */
    public void removeStock(String name) {
        WebElement row = driver.findElements(rows).stream()
                .filter(r -> r.findElements(stockLink).stream().anyMatch(a -> a.getText().toLowerCase().contains(name.toLowerCase())))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("'" + name + "' not in watchlist: " + getStockNames()));
        WebElement remove = row.findElement(removeButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", remove);
        acceptConfirmation();
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> !containsStock(name));
    }

    private void acceptConfirmation() {
        try {
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                try {
                    return d.switchTo().alert();
                } catch (NoAlertPresentException e) {
                    return null;
                }
            });
            alert.accept();
            return;
        } catch (Exception ignored) {
            // no browser alert - try a Bootstrap / SweetAlert confirm button
        }
        By modalButtons = By.xpath("//div[contains(@class,'modal') and contains(@class,'show')]//button"
                + " | //div[contains(@class,'swal2-popup')]//button");
        List<String> confirmWords = List.of("yes", "remove", "delete", "ok", "confirm");
        driver.findElements(modalButtons).stream()
                .filter(WebElement::isDisplayed)
                .filter(b -> confirmWords.stream().anyMatch(w -> b.getText().trim().toLowerCase().startsWith(w)))
                .findFirst()
                .ifPresent(WebElement::click);
    }
}
