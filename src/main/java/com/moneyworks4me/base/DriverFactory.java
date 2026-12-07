package com.moneyworks4me.base;

import com.moneyworks4me.utils.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

import java.time.Duration;

/** Creates one WebDriver per thread so scenarios can run in parallel. */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() { }

    public static void initDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        WebDriver driver;

        switch (browser) {
            // IGNORE = leave JS alerts open so tests can read their text (default would auto-dismiss them)
            case "firefox" -> {
                FirefoxOptions fo = new FirefoxOptions();
                if (headless) fo.addArguments("-headless");
                fo.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
                driver = new FirefoxDriver(fo);
            }
            case "edge" -> {
                EdgeOptions eo = new EdgeOptions();
                if (headless) eo.addArguments("--headless=new", "--window-size=1920,1080");
                eo.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
                eo.setPageLoadStrategy(PageLoadStrategy.EAGER);
                driver = new EdgeDriver(eo);
            }
            default -> {
                ChromeOptions co = new ChromeOptions();
                if (headless) co.addArguments("--headless=new", "--window-size=1920,1080");
                co.addArguments("--start-maximized", "--disable-notifications");
                co.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
                // EAGER = continue once the DOM is ready; don't wait for every ad/tracker (avoids renderer timeouts)
                co.setPageLoadStrategy(PageLoadStrategy.EAGER);
                driver = new ChromeDriver(co);
            }
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("implicitWait")));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("pageLoadTimeout")));
        if (headless) {
            // maximize() shrinks headless windows to a small default; force a desktop size instead
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        // Wrap the driver so every find first restores native querySelectorAll (see NativeSelectorListener)
        WebDriver decorated = new EventFiringDecorator<>(new NativeSelectorListener()).decorate(driver);
        DRIVER.set(decorated);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        if (DRIVER.get() != null) {
            DRIVER.get().quit();
            DRIVER.remove();
        }
    }
}
