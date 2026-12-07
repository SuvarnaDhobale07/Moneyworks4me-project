package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Add Transactions -> Cash (/portfolio-management/portfolio/add-cash): radio #add / #reduce, #lqcashamount, #addcashbtn. */
public class AddCashTransactionPage extends BasePage {

    private final By addRadio    = By.id("add");
    private final By reduceRadio = By.id("reduce");
    private final By amount      = By.id("lqcashamount");
    private final By saveButton  = By.id("addcashbtn");
    private final By cancel      = By.xpath("//button[@id='addcashbtn']/preceding-sibling::button[normalize-space()='Cancel']"
            + " | //button[@id='addcashbtn']/ancestor::form//button[normalize-space()='Cancel']");

    public AddCashTransactionPage(WebDriver driver) {
        super(driver);
    }

    public AddCashTransactionPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/portfolio-management/portfolio/add-cash?tab=cash");
        WaitUtils.visible(driver, amount);
        return this;
    }

    public boolean areFieldsDisplayed() {
        return isDisplayed(addRadio) && isDisplayed(reduceRadio) && isDisplayed(amount) && isDisplayed(saveButton);
    }

    public void choose(String addOrReduce) {
        WebElement r = driver.findElement(addOrReduce.equalsIgnoreCase("add") ? addRadio : reduceRadio);
        if (!r.isSelected()) jsClick(r);
    }

    public boolean isSelected(String addOrReduce) {
        return driver.findElement(addOrReduce.equalsIgnoreCase("add") ? addRadio : reduceRadio).isSelected();
    }

    public void enterAmount(String value) {
        replaceText(amount, value);
    }

    public String getAmount() {
        return getValue(amount);
    }

    public void clickSave() {
        click(saveButton);
    }

    public void clickCancel() {
        driver.findElements(cancel).stream().filter(WebElement::isDisplayed).findFirst()
                .ifPresentOrElse(this::jsClick, () -> { throw new IllegalStateException("Cancel button not found"); });
    }

    public String getVisibleErrors() {
        StringBuilder sb = new StringBuilder();
        driver.findElements(By.cssSelector("[id*='error'], .text-danger, .error, .invalid-feedback")).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim()).filter(s -> !s.isEmpty())
                .forEach(s -> sb.append(s).append(" | "));
        return sb.toString();
    }
}
