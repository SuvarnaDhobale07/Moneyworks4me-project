package com.moneyworks4me.pages;

import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Portfolio -> Portfolio Risk Analysis (/portfolio-management/portfolio/risk). */
public class PortfolioRiskPage extends BasePage {

    private final By heading = By.tagName("h1");

    public PortfolioRiskPage(WebDriver driver) {
        super(driver);
    }

    public PortfolioRiskPage waitForPage() {
        WaitUtils.urlContains(driver, "/portfolio/risk");
        WaitUtils.visible(driver, heading);
        return this;
    }

    public String getHeading() {
        return driver.findElements(heading).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().replaceAll("\\s+", " ").trim()).findFirst().orElse("");
    }

    /**
     * Chart containers by id: summary_asset_chart, portfolio_strength_chart, portfolio_valuation_chart,
     * downside_potential_chart, summary_business_chart, summary_liquidity_chart, summary_valuation_chart, summary_mcap_chart
     */
    public boolean isChartPresent(String chartId) {
        List<WebElement> l = driver.findElements(By.id(chartId));
        return !l.isEmpty();
    }

    /** True once the chart container has drawn something (canvas/svg/iframe or text). */
    public boolean isChartRendered(String chartId) {
        List<WebElement> l = driver.findElements(By.id(chartId));
        if (l.isEmpty()) return false;
        WebElement chart = l.get(0);
        return !chart.findElements(By.xpath(".//*[local-name()='svg' or self::canvas or self::iframe]")).isEmpty()
                || !chart.getText().isBlank();
    }
}
