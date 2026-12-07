package com.moneyworks4me.hooks;

import com.moneyworks4me.base.DriverFactory;
import com.moneyworks4me.stepdefinitions.ScenarioContext;
import com.moneyworks4me.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    @Before
    public void setUp() {
        DriverFactory.initDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverFactory.getDriver() != null) {
                // a leftover JS alert blocks screenshots, so log and close it first
                try {
                    var alert = DriverFactory.getDriver().switchTo().alert();
                    scenario.log("Open alert at failure: " + alert.getText());
                    alert.dismiss();
                } catch (Exception noAlert) {
                    // nothing open
                }
                scenario.attach(ScreenshotUtils.asBytes(DriverFactory.getDriver()), "image/png", scenario.getName());
                ScreenshotUtils.saveToFile(DriverFactory.getDriver(), scenario.getName());
            }
        } catch (Exception e) {
            scenario.log("Could not take failure screenshot: " + e.getMessage());
        } finally {
            DriverFactory.quitDriver();
            ScenarioContext.clear();
        }
    }
}
