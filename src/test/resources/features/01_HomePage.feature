@smoke @home
Feature: MoneyWorks4Me Home Page
  As a visitor
  I want to open the MoneyWorks4Me website
  So that I can access its features

  Scenario: Home page loads successfully
    Given the user opens the MoneyWorks4Me home page
    Then the page URL should contain "moneyworks4me"
    And the page title should not be empty
