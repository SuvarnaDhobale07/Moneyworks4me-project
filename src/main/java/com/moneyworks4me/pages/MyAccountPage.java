package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** My Account page -> "Plan Subscription Details" section. */
public class MyAccountPage extends BasePage {

    private final By planSubscriptionTab = By.cssSelector("[data-bs-target='#tabFive'], [data-target='#tabFive']");
    private final By planSection         = By.id("tabFive");
    private final By detailRows          = By.cssSelector("#tabFive .formacc");
    private final By rowLabel            = By.cssSelector(".acclefttext");
    private final By rowValue            = By.cssSelector(".accrighttext");

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM, yyyy", Locale.ENGLISH);

    /** One "Plan Subscribed" block. */
    public record Subscription(String plan, LocalDate startDate, LocalDate expiryDate) {
        public boolean isActive() {
            return expiryDate == null || !expiryDate.isBefore(LocalDate.now());
        }
    }

    public MyAccountPage(WebDriver driver) {
        super(driver);
    }

    public MyAccountPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/my-account/");
        WaitUtils.visible(driver, By.id("myAccountTabs"));
        return this;
    }

    public MyAccountPage openPlanSubscriptionDetails() {
        click(planSubscriptionTab);
        try {
            WaitUtils.visible(driver, planSection);
        } catch (Exception ignored) {
            // section text is still readable through textContent below
        }
        return this;
    }

    public String getAccountType() {
        for (WebElement row : driver.findElements(detailRows)) {
            if (text(row, rowLabel).startsWith("Account Type")) {
                return text(row, rowValue);
            }
        }
        return "";
    }

    /** Reads every Plan Subscribed / Subscription Date / Expires on block. */
    public List<Subscription> getSubscriptions() {
        List<Subscription> list = new ArrayList<>();
        String plan = null;
        LocalDate start = null;
        for (WebElement row : driver.findElements(detailRows)) {
            String label = text(row, rowLabel);
            String value = text(row, rowValue);
            if (label.startsWith("Plan Subscribed")) {
                plan = value;
                start = null;
            } else if (label.startsWith("Subscription Date")) {
                start = parseDate(value);
            } else if (label.startsWith("Subscription Expires") && plan != null) {
                list.add(new Subscription(plan, start, parseDate(value)));
                plan = null;
            }
        }
        if (plan != null) {
            list.add(new Subscription(plan, start, null));
        }
        return list;
    }

    public List<Subscription> getActiveSubscriptions() {
        return getSubscriptions().stream().filter(Subscription::isActive).toList();
    }

    // textContent works even while the accordion section is collapsed
    private String text(WebElement row, By child) {
        List<WebElement> found = row.findElements(child);
        if (found.isEmpty()) return "";
        String t = found.get(0).getAttribute("textContent");
        return t == null ? "" : t.replace(' ', ' ').replaceAll("\\s+", " ").trim();
    }

    /** "08th August, 2025" -> 2025-08-08 */
    private static LocalDate parseDate(String raw) {
        try {
            return LocalDate.parse(raw.replaceAll("(\\d+)(st|nd|rd|th)", "$1").trim(), DATE);
        } catch (Exception e) {
            return null;
        }
    }
}
