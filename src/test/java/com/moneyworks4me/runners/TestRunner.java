package com.moneyworks4me.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.moneyworks4me.stepdefinitions", "com.moneyworks4me.hooks"},
        // @modifies-data scenarios change account data (e.g. watchlist); run them explicitly with -Dcucumber.filter.tags
        tags = "not @ignore and not @modifies-data",
        plugin = {
                "pretty",
                "html:reports/cucumber-report.html",
                "json:reports/cucumber-report.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /** Set parallel = true to run scenarios in parallel. */
    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
