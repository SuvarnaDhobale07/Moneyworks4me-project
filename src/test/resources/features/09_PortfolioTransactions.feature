@portfolio @transactions
Feature: My Portfolio - Transactions
  As a logged-in MoneyWorks4Me user
  I want to view, filter and manage my transactions
  So that my portfolio records are correct

  # Dialogs (edit / delete / bulk delete) are opened and CANCELLED - no transaction is changed.
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    And the user opens the "Transactions" portfolio tab
    Then the transactions page should be shown

  # ===================== Page =====================
  @transactions-page
  Scenario: Transactions page shows filters, tabs and toolbar
    Then the active portfolio tab should be "Transactions"
    And the transactions toolbar should have Export Transactions, Delete Selected and Add Transactions
    And the transaction view radios should be Current, Historical and Dividend with "current" selected
    And the group by radios should be Name and Date with "name" selected
    And the transaction portfolio dropdown should contain "Master Portfolio"
    And the broker tabs should include "All Transactions"
    And the "All Transactions" broker tab should be active

  # ===================== Dropdown / broker tabs =====================
  @transactions-filter
  Scenario: Switch transactions to another portfolio
    When the user selects "Omega" in the transaction portfolio dropdown
    Then the selected transaction portfolio should be "Omega"
    When the user selects "Master Portfolio" in the transaction portfolio dropdown
    Then the selected transaction portfolio should be "Master Portfolio"

  @transactions-filter
  Scenario: Open a broker tab
    When the user opens the "Omega" broker tab
    Then the "Omega" broker tab should be active
    When the user opens the "All Transactions" broker tab
    Then the "All Transactions" broker tab should be active

  # ===================== Radios =====================
  @transactions-filter
  Scenario Outline: Transaction view "<view>"
    When the user chooses the "<radio>" transaction option
    Then the "<radio>" transaction option should be selected
    And the transactions page should be shown

    Examples:
      | view                | radio      |
      | Historical          | historical |
      | Dividend            | dividend   |
      | Group by Date       | date       |
      | Group by Name       | name       |
      | Current             | current    |

  # ===================== Lists =====================
  @transactions-list
  Scenario: Stocks section lists companies and their transactions
    When the user expands the Stocks transactions
    Then at least 1 company should be listed under Stocks
    When the user opens company number 1 in Stocks
    Then the company transactions should have these columns:
      | Date         |
      | Trxn. Type   |
      | Qty          |
      | Price        |
      | Trxn. Amount |
      | Action       |
    And every transaction amount should equal quantity times price
    And every transaction should have edit, delete and select options

  @transactions-list
  Scenario: Mutual Funds section lists schemes
    When the user expands the Mutual Funds transactions
    Then at least 1 scheme should be listed under Mutual Funds

  # ===================== Row actions (cancelled) =====================
  @transactions-actions
  Scenario: Edit dialog opens pre-filled and can be cancelled
    When the user expands the Stocks transactions
    And the user opens company number 1 in Stocks
    And the user clicks edit on transaction 1
    Then a dialog should open with pre-filled values
    When the user cancels the dialog
    Then no dialog should be open

  @transactions-actions
  Scenario: Delete asks for confirmation and Cancel keeps the transaction
    When the user expands the Stocks transactions
    And the user opens company number 1 in Stocks
    And the user notes the number of transactions
    And the user clicks delete on transaction 1
    Then the pop-up should ask "Do you want to Delete"
    When the user clicks Cancel on the pop-up
    Then the number of transactions should be unchanged

  @transactions-actions
  Scenario: Delete Selected is disabled until a transaction is ticked
    When the user expands the Stocks transactions
    And the user opens company number 1 in Stocks
    Then Delete Selected should be disabled
    When the user ticks transaction 1
    Then Delete Selected should be enabled

  # ---------- Edit validations (the site blocks the save, nothing changes) ----------
  @transactions-edit-validation
  Scenario Outline: Stock edit rejects <field> "<value>"
    When the user expands the Stocks transactions
    And the user opens company number 1 in Stocks
    And the user notes the number of transactions
    And the user clicks edit on transaction 1
    Then the stock edit dialog should show company and type as read-only
    When the user sets the stock edit "<field>" to "<value>" and saves
    Then the pop-up should say "<message>"
    When the user closes the edit dialog
    Then the number of transactions should be unchanged

    Examples:
      | field    | value | message                      |
      | quantity | 0     | Enter Quantity greater than 0 |
      | quantity | abc   | Quantity                      |
      | price    | 0     | Enter Price greater than 0    |
      | price    | abc   | Price                         |

  @transactions-edit-validation
  Scenario Outline: Mutual fund edit rejects <field> "<value>"
    When the user expands the Mutual Funds transactions
    And the user opens scheme number 1 in Mutual Funds
    And the user notes the number of transactions
    And the user clicks edit on transaction 1
    Then the MF edit dialog should show scheme, type and date as read-only
    When the user sets the MF edit "<field>" to "<value>" and saves
    Then the pop-up should say "<message>"
    When the user closes the edit dialog
    Then the number of transactions should be unchanged

    Examples:
      | field | value | message       |
      | units | 0     | Invalid Units |
      | nav   | 0     | Invalid Nav   |

  @transactions-actions
  Scenario: Select a transaction for bulk delete and cancel
    When the user expands the Stocks transactions
    And the user opens company number 1 in Stocks
    And the user notes the number of transactions
    And the user ticks transaction 1
    Then transaction 1 should be ticked
    When the user clicks Delete Selected and cancels the confirmation
    Then the number of transactions should be unchanged

  # ===================== Add Transactions menu =====================
  @transactions-add-menu
  Scenario: Add Transactions menu lists all transaction types
    Then the Add Transactions menu should contain:
      | Stocks & ETF |
      | MF-Lumpsum   |
      | MF-SIP       |
      | Cash         |

  @transactions-add-menu
  Scenario Outline: Add Transactions "<option>" opens its form
    When the user chooses "<option>" from Add Transactions
    Then the page URL should contain "<url>"

    Examples:
      | option       | url                                   |
      | Stocks & ETF | /bought-list/add-stocks               |
      | MF-Lumpsum   | /bought-list/add-mutualfunds?tab=lumpsum |
      | MF-SIP       | /bought-list/add-mutualfunds?tab=sip  |
      | Cash         | /portfolio/add-cash                   |
