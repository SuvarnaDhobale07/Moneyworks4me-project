package com.moneyworks4me.stepdefinitions;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.LinkChecker;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Public pages, menus and links that need no login: page health, broken links, footer and legal pages. */
public class SiteSteps {

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private String userAgent() {
        return (String) ((JavascriptExecutor) driver()).executeScript("return navigator.userAgent;");
    }

    @When("the user opens the page {string}")
    public void openPage(String path) {
        driver().get(ConfigReader.get("baseUrl") + path);
        waitForHeading(driver());
    }

    /**
     * Pages load with EAGER strategy and the site swaps DOM functions while its scripts start, so a find made
     * too early can fail or see nothing. Wait until a heading is visible (pages without one just time out quietly).
     */
    static void waitForHeading(WebDriver driver) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(ConfigReader.getInt("explicitWait")))
                    .ignoreAll(List.of(Exception.class))
                    .until(d -> d.findElements(By.tagName("h1")).stream().anyMatch(WebElement::isDisplayed));
        } catch (Exception ignored) {
            // page has no visible h1 (e.g. Market Pulse); the next step reports any real problem
        }
    }

    @Then("the page should open without a not-found error")
    public void pageNotNotFound() {
        String title = driver().getTitle();
        String h1 = driver().findElements(By.tagName("h1")).stream()
                .filter(WebElement::isDisplayed).map(e -> e.getText().trim()).findFirst().orElse("");
        Assert.assertFalse(title.toLowerCase().contains("page not found") || h1.toLowerCase().contains("couldn"),
                "Not-found page shown for " + driver().getCurrentUrl() + " (title '" + title + "', heading '" + h1 + "')");
        LinkChecker.Result status = LinkChecker.check(driver().getCurrentUrl(), userAgent());
        Assert.assertTrue(status.ok(), "HTTP status: " + status);
    }

    @Then("the page should show the not-found message")
    public void pageShowsNotFound() {
        String title = driver().getTitle();
        Assert.assertTrue(title.toLowerCase().contains("page not found"), "Title was '" + title + "'");
        LinkChecker.Result status = LinkChecker.check(driver().getCurrentUrl(), userAgent());
        Assert.assertEquals(status.status(), 404, "HTTP status for a missing page");
    }

    @Then("the page should have a title")
    public void pageHasTitle() {
        Assert.assertFalse(driver().getTitle().isBlank(), "Browser title is empty on " + driver().getCurrentUrl());
    }

    @Then("the page should link to these pages:")
    public void pageLinksTo(List<String> paths) {
        List<String> hrefs = driver().findElements(By.cssSelector("a[href]")).stream()
                .map(a -> a.getDomAttribute("href")).filter(h -> h != null).toList();
        SoftAssert soft = new SoftAssert();
        for (String path : paths) {
            soft.assertTrue(hrefs.stream().anyMatch(h -> h.contains(path)), "No link to '" + path + "' on the page");
        }
        soft.assertAll();
    }

    /** Sends a request to every moneyworks4me link in the header, menus and footer and fails on 4xx/5xx. */
    @Then("all header, menu and footer links should open a working page")
    public void allSiteLinksWork() {
        Set<String> urls = new LinkedHashSet<>();
        for (WebElement a : driver().findElements(By.cssSelector("header a[href], nav a[href], footer a[href]"))) {
            String href = a.getAttribute("href");
            if (href == null) continue;
            href = href.split("#")[0];
            if (href.matches("https://(www\\.)?moneyworks4me\\.com/.*")) urls.add(href);
        }
        Assert.assertTrue(urls.size() > 30, "Expected many site links, found " + urls.size());

        String ua = userAgent();
        List<String> broken = new ArrayList<>();
        for (String url : urls) {
            LinkChecker.Result r = LinkChecker.check(url, ua);
            if (!r.ok()) broken.add(r.toString());
            LinkChecker.sleep(400); // stay under the site's rate limit
        }
        Assert.assertTrue(broken.isEmpty(), broken.size() + " broken link(s) out of " + urls.size() + ":\n" + String.join("\n", broken));
    }

    /** Catches broken HTML such as href="/page?from=menu><span class=" (a missing closing quote). */
    @Then("every link in the {string} menu should have a valid address")
    public void menuLinksValid(String menu) {
        List<WebElement> links = driver().findElements(By.xpath(
                "//li[contains(@class,'dropdown')][*[contains(@class,'dropdown-toggle') and normalize-space()='" + menu + "']]//a[@href]"));
        Assert.assertFalse(links.isEmpty(), "No links found in the " + menu + " menu");
        SoftAssert soft = new SoftAssert();
        for (WebElement a : links) {
            String href = a.getDomAttribute("href");
            String name = a.getAttribute("textContent").replaceAll("\\s+", " ").trim();
            soft.assertFalse(href == null || href.isBlank() || href.matches(".*[<>\"\\s].*"),
                    menu + " menu link '" + name + "' has a malformed address: " + href);
        }
        soft.assertAll();
    }

    @Then("the footer link {string} should point to {string}")
    public void footerLinkPointsTo(String name, String host) {
        List<WebElement> links = driver().findElements(By.xpath(
                "//footer//a[normalize-space()='" + name + "' or @aria-label='" + name + "' or @title='" + name + "']"));
        Assert.assertFalse(links.isEmpty(), "Footer link '" + name + "' not found");
        String href = links.get(0).getAttribute("href");
        Assert.assertTrue(href != null && href.contains(host), "Footer link '" + name + "' points to " + href);
    }

    @Then("the file {string} should download as a PDF")
    public void fileIsPdf(String path) {
        LinkChecker.Result r = LinkChecker.check(ConfigReader.get("baseUrl") + path, userAgent());
        Assert.assertTrue(r.ok(), "HTTP status: " + r);
        Assert.assertTrue(r.contentType().contains("pdf"), "Content type was '" + r.contentType() + "'");
    }
}
