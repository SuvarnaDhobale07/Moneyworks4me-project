# MoneyWorks4Me Automation (Selenium + Cucumber BDD + TestNG)

## Project structure
```
MoneyWorks4MeAutomation
├── pom.xml                         Maven dependencies (Selenium, Cucumber, TestNG, Extent, POI)
├── testng.xml                      TestNG suite -> runs TestRunner
├── src/main/java/com/moneyworks4me
│   ├── base/DriverFactory.java     Browser setup (ThreadLocal, Chrome/Edge/Firefox)
│   ├── pages/                      Page Object classes (BasePage, HomePage, ...)
│   └── utils/                      ConfigReader, WaitUtils, ScreenshotUtils
├── src/test/java/com/moneyworks4me
│   ├── hooks/Hooks.java            @Before open browser / @After screenshot + quit
│   ├── stepdefinitions/            Step definition classes (one per feature)
│   └── runners/TestRunner.java     Cucumber + TestNG runner
├── src/test/resources
│   ├── features/                   .feature files (Gherkin scenarios)
│   ├── config/config.properties    URL, browser, waits
│   ├── testdata/                   Excel / JSON test data
│   └── extent.properties           Extent report settings
├── reports/                        Generated HTML/JSON reports
└── screenshots/                    Failure screenshots
```

## Login credentials
Never put them in files. Set environment variables:
```powershell
$env:MW4M_USERNAME = "your-user"
$env:MW4M_PASSWORD = "your-password"
```

## Run
```powershell
mvn clean test
mvn clean test -Dbrowser=edge -Dheadless=true
mvn clean test "-Dcucumber.filter.tags=@smoke"
```
Reports: `reports/cucumber-report.html`, `reports/ExtentReport.html`
