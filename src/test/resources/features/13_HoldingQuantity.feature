@portfolio @holding
Feature: Holding quantity after Buy and Sell transactions
  As a MoneyWorks4Me user who records buys and sells
  I want the portfolio to show the correct remaining holding
  So that my portfolio value is right

  # Test stock: a low-priced stock the test user does NOT hold (Yes Bank, about Rs. 18), so the holding
  # starts at 0 and every number can be checked exactly. Demat: an option of the "Select Demat" list.
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully

  # ===================== Positive (saves data, cleans up) =====================
  @holding-sequence @modifies-data
  Scenario: Buy 100, Sell 30, Buy 20, Sell 10 leaves a holding of 80
    Given the test user does not hold "Yes Bank Ltd."
    When the user records these "Yes Bank" / "Yes Bank Ltd." transactions with demat "Zerodha":
      | type | quantity | remaining holding |
      | Buy  | 100      | 100               |
      | Sell | 30       | 70                |
      | Buy  | 20       | 90                |
      | Sell | 10       | 80                |
    # before every Sell, the form's "available to sell" quantity is checked against the remaining holding
    Then the Snapshot should show a holding of 80 for "Yes Bank Ltd."
    And the Snapshot invested value of "Yes Bank Ltd." should equal quantity x average buy price
    And today's transaction history of "Yes Bank Ltd." should contain exactly:
      | type | quantity |
      | Buy  | 100      |
      | Sell | 30       |
      | Buy  | 20       |
      | Sell | 10       |
    # clean up - remove every test transaction again
    When the user deletes all of today's "Stocks" transactions of "Yes Bank Ltd."
    Then "Yes Bank Ltd." should no longer be listed in "Stocks" transactions

  # ===================== Negative with a holding (saves only the setup Buy, cleans up) =====================
  @holding-negative @modifies-data
  Scenario: Selling more than held, zero and invalid quantities are rejected
    Given the test user does not hold "Yes Bank Ltd."
    When the user records these "Yes Bank" / "Yes Bank Ltd." transactions with demat "Zerodha":
      | type | quantity | remaining holding |
      | Buy  | 100      | 100               |
    # ---- sell more than available ----
    When the user starts a "Sell" of "Yes Bank" / "Yes Bank Ltd."
    Then the available quantity to sell should be 100
    When the user enters quantity "150" in stock row 1
    And the user clicks Save on the Add Stocks form
    Then the sell quantity error should be "Max. qty. available to sell : 100"
    And the user should stay on the "add-stocks" page
    # ---- zero / negative / text / decimal ----
    And these sell quantities should be rejected:
      | quantity | message on leaving the field | message on save                    |
      | 0        | Quantity must be Integer     | Fields marked in red are mandatory |
      | -5       | Quantity must be Integer     | Fields marked in red are mandatory |
      | abc      | Quantity must be Integer     | Fields marked in red are mandatory |
      | 1.5      | Quantity must be Integer     | Fields marked in red are mandatory |
    And the holding of "Yes Bank Ltd." should still be 100
    # clean up
    When the user deletes all of today's "Stocks" transactions of "Yes Bank Ltd."
    Then "Yes Bank Ltd." should no longer be listed in "Stocks" transactions

  # ===================== Negative without a holding (nothing is saved) =====================
  @holding-negative
  Scenario: Selling a stock that is not held is rejected
    Given the test user does not hold "Yes Bank Ltd."
    When the user starts a "Sell" of "Yes Bank" / "Yes Bank Ltd."
    Then the user should see the message "You don't have enough quantity to sell"
    And the quantity of stock row 1 should be "0" and marked red

  @holding-negative
  Scenario Outline: Buying quantity "<quantity>" is rejected
    When the user starts a "Buy" of "Yes Bank" / "Yes Bank Ltd."
    And the user enters quantity "<quantity>" in stock row 1
    Then the user should see the message "Quantity must be Integer"
    When the user clicks Save on the Add Stocks form
    Then the user should see the message "Fields marked in red are mandatory"
    And the user should stay on the "add-stocks" page

    Examples:
      | quantity |
      | 0        |
      | -10      |
      | abc      |
      | 2.5      |
