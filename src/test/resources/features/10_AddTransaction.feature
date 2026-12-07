@portfolio @add-transaction
Feature: Add Transaction - Stocks & ETF, MF Lumpsum, MF SIP, Cash
  As a logged-in MoneyWorks4Me user
  I want to add transactions to my portfolio
  So that my holdings stay up to date

  # Validation scenarios never save anything (the site blocks the save).
  # Scenarios tagged @modifies-data really save a transaction and then delete it again; they are
  # skipped by default. Run them only on a test account:  mvn test "-Dcucumber.filter.tags=@modifies-data"
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully

  # ============================== STOCKS & ETF ==============================
  @add-stock
  Scenario: Add Stocks form shows all fields and buttons
    When the user opens the Add Stocks transaction form
    Then the Add Stocks form should be shown with 2 rows
    And row 1 of the Add Stocks form should show Company, Date, Trans.Type, Quantity and Price
    And the Add Stocks transaction types should be "Buy" and "Sell"
    And the Add Another Row, Cancel and Save buttons should be shown

  @add-stock
  Scenario: Add Another Row adds a new row
    When the user opens the Add Stocks transaction form
    And the user clicks Add Another Row on the Add Stocks form
    Then the Add Stocks form should have 3 rows

  @add-stock @validation
  Scenario: Saving an empty stock form asks for a transaction
    When the user opens the Add Stocks transaction form
    And the user clicks Save on the Add Stocks form
    Then the user should see the message "Please Add Transaction to save"

  @add-stock @validation
  Scenario: Company without quantity and price is rejected
    When the user opens the Add Stocks transaction form
    And the user selects company "Infosys" from suggestion "Infosys" in stock row 1
    And the user clicks Save on the Add Stocks form
    Then the user should see the message "Fields marked in red are mandatory"
    And the "quantity" field of stock row 1 should be red
    And the "price" field of stock row 1 should be red

  @add-stock @validation
  Scenario Outline: Invalid Buy quantity "<qty>" is rejected
    When the user opens the Add Stocks transaction form
    And the user selects company "Infosys" from suggestion "Infosys" in stock row 1
    And the user chooses "Buy" as the transaction type in stock row 1
    And the user enters quantity "<qty>" in stock row 1
    Then the user should see the message "Buy Quantity must be Integer"

    Examples:
      | qty  |
      | 1.5  |
      | -2   |
      | 0.25 |

  @add-stock @validation
  Scenario: Price outside the day's range is rejected
    When the user opens the Add Stocks transaction form
    And the user selects company "Infosys" from suggestion "Infosys" in stock row 1
    Then stock row 1 should be auto-filled with today's date, quantity 1 and a price
    When the user enters price "1" in stock row 1
    Then the user should see the message "please insert price between"

  @add-stock @validation
  Scenario: Sell without choosing a demat is rejected
    When the user opens the Add Stocks transaction form
    And the user selects company "Infosys" from suggestion "Infosys" in stock row 1
    And the user chooses "Sell" as the transaction type in stock row 1
    And the user enters quantity "1" in stock row 1
    And the user enters price "1500" in stock row 1
    And the user clicks Save on the Add Stocks form
    Then the user should see one of the messages "Select Demat from which to sell|Fields marked in red are mandatory"

  @add-stock
  Scenario: Cancel leaves the Add Stocks form without saving
    When the user opens the Add Stocks transaction form
    And the user selects company "Infosys" from suggestion "Infosys" in stock row 1
    And the user clicks Cancel on the Add Stocks form
    Then the user should leave the "/add-stocks" page

  # Saving real transactions (add / edit / delete / multi-delete) is in 11_TransactionCRUD.feature

  # ============================== MF LUMPSUM ==============================
  @add-mf-lumpsum
  Scenario: MF Lumpsum form shows all fields and options
    When the user opens the MF Lumpsum transaction form
    Then the MF Lumpsum form should be shown with 2 rows
    And row 1 of the MF Lumpsum form should show Scheme, Date, Type, NAV, Units, Amount and Source
    And the MF Lumpsum transaction types should be:
      | Purchase |
      | Sell     |
    And the MF Lumpsum sources should be:
      | Direct |
      | MFD    |
      | Broker |

  @add-mf-lumpsum
  Scenario: Choosing a scheme fills NAV and calculates Amount = NAV x Units
    When the user opens the MF Lumpsum transaction form
    And the user selects scheme "Parag Parikh Flexi" from suggestion "Parag Parikh Flexi Cap Fund - Growth - Direct Plan" in MF row 1
    Then MF row 1 should be auto-filled with today's date, a NAV and units 1
    And the MF amount in row 1 should equal NAV x units
    When the user enters units "3" in MF row 1
    Then the MF amount in row 1 should equal NAV x units

  @add-mf-lumpsum
  Scenario: MF Lumpsum Add Another Row adds a row
    When the user opens the MF Lumpsum transaction form
    And the user clicks Add Another Row on the MF Lumpsum form
    Then the MF Lumpsum form should have 3 rows

  @add-mf-lumpsum @validation
  Scenario: Saving an empty MF Lumpsum form asks for a transaction
    When the user opens the MF Lumpsum transaction form
    And the user clicks Save on the MF Lumpsum form
    Then the user should see the message "Please Add Transaction to save"

  @add-mf-lumpsum @validation
  Scenario: Scheme without NAV, units and amount is rejected
    When the user opens the MF Lumpsum transaction form
    And the user selects scheme "Parag Parikh Flexi" from suggestion "Parag Parikh Flexi Cap" in MF row 1
    And the user clicks Save on the MF Lumpsum form
    Then the user should see one of the messages "Fields marked in red are mandatory|Enter valid|valid date"

  @add-mf-lumpsum
  Scenario: Cancel leaves the MF Lumpsum form
    When the user opens the MF Lumpsum transaction form
    And the user clicks Cancel on the MF Lumpsum form
    Then the user should leave the "tab=lumpsum" page

  # ============================== MF SIP ==============================
  @add-mf-sip
  Scenario: MF SIP form shows all fields and options
    When the user opens the MF SIP transaction form
    Then the MF SIP form should be shown
    And the MF SIP frequencies should be:
      | Monthly     |
      | Weekly      |
      | Fortnightly |
      | Daily       |
      | Quarterly   |
    And the MF SIP sources should be:
      | Direct |
      | MFD    |
      | Broker |

  @add-mf-sip
  Scenario Outline: MF SIP frequency "<frequency>" can be chosen
    When the user opens the MF SIP transaction form
    And the user chooses SIP frequency "<frequency>"
    Then the selected SIP frequency should be "<frequency>"

    Examples:
      | frequency   |
      | Weekly      |
      | Quarterly   |
      | Monthly     |

  @add-mf-sip
  Scenario: MF SIP end can be set by instalments or by end date
    When the user opens the MF SIP transaction form
    And the user chooses the SIP end option "enddate"
    Then the SIP end option "enddate" should be selected
    When the user chooses the SIP end option "noinstall"
    Then the SIP end option "noinstall" should be selected

  @add-mf-sip @validation
  Scenario: SIP amount below Rs. 500 is rejected
    When the user opens the MF SIP transaction form
    And the user selects SIP scheme "Parag Parikh Flexi" from suggestion "Parag Parikh Flexi Cap"
    And the user enters SIP amount "100"
    And the user clicks Save on the MF SIP form
    Then the user should see one of the messages "SIP starts from Rs. 500|Amount must be an Integer|Fields marked in red are mandatory"

  @add-mf-sip @validation
  Scenario: Saving an empty MF SIP form is rejected
    When the user opens the MF SIP transaction form
    And the user clicks Save on the MF SIP form
    Then the user should stay on the "add-mutualfunds" page

  @add-mf-sip
  Scenario: Cancel leaves the MF SIP form
    When the user opens the MF SIP transaction form
    And the user clicks Cancel on the MF SIP form
    Then the user should leave the "tab=sip" page

  # ============================== CASH ==============================
  @add-cash
  Scenario: Cash form shows Add / Reduce and amount
    When the user opens the Cash transaction form
    Then the Cash form should be shown
    And the Cash option "add" should be selected
    When the user chooses the Cash option "reduce"
    Then the Cash option "reduce" should be selected

  @add-cash @validation
  Scenario: Blank cash amount is not saved
    When the user opens the Cash transaction form
    And the user enters cash amount ""
    And the user clicks Save on the Cash form
    Then the user should stay on the "add-cash" page

  # The Cash form's validation code could not be inspected; if the site does NOT block these values
  # they would be saved, so they only run on a test account with the @modifies-data tag.
  @add-cash @validation @modifies-data
  Scenario Outline: Invalid cash amount "<amount>" is not saved
    When the user opens the Cash transaction form
    And the user enters cash amount "<amount>"
    And the user clicks Save on the Cash form
    Then the user should stay on the "add-cash" page

    Examples:
      | amount |
      | abc    |
      | -500   |

  @add-cash
  Scenario: Cancel leaves the Cash form
    When the user opens the Cash transaction form
    And the user clicks Cancel on the Cash form
    Then the user should leave the "add-cash" page
