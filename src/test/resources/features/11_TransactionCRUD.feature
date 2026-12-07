@portfolio @transaction-crud @modifies-data
Feature: Add, edit, delete and multi-delete transactions (Stocks and Mutual Funds)
  As a logged-in MoneyWorks4Me user
  I want to add, change and remove transactions
  So that my portfolio records stay correct

  # These scenarios REALLY change the portfolio of the test user, and clean up after themselves:
  # every transaction they add (today's date, small quantity) is deleted again at the end.
  # Skipped by default. Run:  mvn test "-Dcucumber.filter.tags=@transaction-crud"
  # Safety: each scenario first checks that the test user has NO existing transaction today with the
  # same name and quantity, so it can never edit or delete a real transaction by mistake.
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully

  # ============================== STOCKS ==============================
  @crud-stocks
  Scenario: Add 3 stocks, edit one, delete one, then delete two together
    Given there are no transactions dated today with quantity 1 in "Stocks" for:
      | ITC Ltd.                       |
      | Infosys Ltd.                   |
      | Tata Consultancy Services Ltd. |

    # ---------- Add (3 rows in one save) ----------
    When the user opens the Add Stocks transaction form
    And the user adds these stock transactions with demat "Zerodha":
      | search           | suggestion                     |
      | ITC              | ITC Ltd.                       |
      | Infosys          | Infosys Ltd.                   |
      | Tata Consultancy | Tata Consultancy Services Ltd. |
    And the user clicks Save on the Add Stocks form
    And the user answers the Omega dialog with "outsideomega" if it appears
    Then the user should leave the "/add-stocks" page
    And today's "Stocks" transactions with quantity 1 should be listed for:
      | ITC Ltd.                       |
      | Infosys Ltd.                   |
      | Tata Consultancy Services Ltd. |

    # ---------- Edit ----------
    When the user edits today's "Stocks" transaction of "ITC Ltd." with quantity 1, setting "quantity" to "2"
    Then the pop-up should say "Transaction Modified Successfully"
    And today's "Stocks" transaction of "ITC Ltd." should have quantity 2 and amount equal to quantity times price

    # ---------- Delete one (trash icon + confirm pop-up) ----------
    When the user clicks delete on today's "Stocks" transaction of "Infosys Ltd." with quantity 1
    Then the pop-up should ask "Do you want to Delete Bought Transaction?"
    When the user clicks OK on the pop-up
    Then the pop-up should say "Deleted Successfully"
    And today's "Stocks" transactions should not be listed for:
      | Infosys Ltd. | 1 |

    # ---------- Delete two together (checkboxes + Delete Selected + confirm pop-up) ----------
    When the user ticks today's "Stocks" transactions:
      | ITC Ltd.                       | 2 |
      | Tata Consultancy Services Ltd. | 1 |
    Then 2 transactions should be ticked
    And Delete Selected should be enabled
    When the user clicks Delete Selected
    Then the pop-up should ask "Are you sure you want to delete the selected transactions?"
    When the user clicks OK on the pop-up
    Then today's "Stocks" transactions should not be listed for:
      | ITC Ltd.                       | 2 |
      | Tata Consultancy Services Ltd. | 1 |

  @crud-stocks
  Scenario: Cancelling the delete pop-up keeps the transaction (then clean up)
    Given there are no transactions dated today with quantity 1 in "Stocks" for:
      | ITC Ltd. |
    When the user opens the Add Stocks transaction form
    And the user adds these stock transactions with demat "Zerodha":
      | search | suggestion |
      | ITC    | ITC Ltd.   |
    And the user clicks Save on the Add Stocks form
    And the user answers the Omega dialog with "outsideomega" if it appears
    Then the user should leave the "/add-stocks" page
    When the user clicks delete on today's "Stocks" transaction of "ITC Ltd." with quantity 1
    Then the pop-up should ask "Do you want to Delete Bought Transaction?"
    When the user clicks Cancel on the pop-up
    Then today's "Stocks" transactions with quantity 1 should be listed for:
      | ITC Ltd. |
    # clean up
    When the user clicks delete on today's "Stocks" transaction of "ITC Ltd." with quantity 1
    And the user clicks OK on the pop-up
    Then the pop-up should say "Deleted Successfully"

  # ============================== MUTUAL FUNDS ==============================
  @crud-mutual-funds
  Scenario: Add 3 mutual funds, edit one, delete one, then delete two together
    Given there are no transactions dated today with quantity 1 in "Mutual Funds" for:
      | Parag Parikh Flexi Cap Fund - Growth - Direct Plan      |
      | HDFC Flexi Cap Fund - Growth - Direct Plan              |
      | Parag Parikh ELSS Tax Saver Fund - Growth - Direct Plan |

    # ---------- Add (3 rows in one save) ----------
    When the user opens the MF Lumpsum transaction form
    And the user adds these mutual fund lumpsum transactions:
      | search            | suggestion                                              |
      | Parag Parikh Flexi | Parag Parikh Flexi Cap Fund - Growth - Direct Plan      |
      | HDFC Flexi        | HDFC Flexi Cap Fund - Growth - Direct Plan              |
      | Parag Parikh ELSS | Parag Parikh ELSS Tax Saver Fund - Growth - Direct Plan |
    And the user clicks Save on the MF Lumpsum form
    Then the user should leave the "add-mutualfunds" page
    And today's "Mutual Funds" transactions with quantity 1 should be listed for:
      | Parag Parikh Flexi Cap Fund - Growth - Direct Plan      |
      | HDFC Flexi Cap Fund - Growth - Direct Plan              |
      | Parag Parikh ELSS Tax Saver Fund - Growth - Direct Plan |

    # ---------- Edit (units; NAV/amount editable, scheme/type/date read-only) ----------
    When the user edits today's "Mutual Funds" transaction of "Parag Parikh Flexi Cap Fund - Growth - Direct Plan" with quantity 1, setting "units" to "3"
    Then the pop-up should say "Transaction Modified Successfully"
    And today's "Mutual Funds" transaction of "Parag Parikh Flexi Cap Fund - Growth - Direct Plan" should have quantity 3 and amount equal to quantity times price

    # ---------- Delete one ----------
    When the user clicks delete on today's "Mutual Funds" transaction of "HDFC Flexi Cap Fund - Growth - Direct Plan" with quantity 1
    Then the pop-up should ask "Do you want to Delete Bought Transaction?"
    When the user clicks OK on the pop-up
    Then the pop-up should say "Deleted Successfully"
    And today's "Mutual Funds" transactions should not be listed for:
      | HDFC Flexi Cap Fund - Growth - Direct Plan | 1 |

    # ---------- Delete two together ----------
    When the user ticks today's "Mutual Funds" transactions:
      | Parag Parikh Flexi Cap Fund - Growth - Direct Plan      | 3 |
      | Parag Parikh ELSS Tax Saver Fund - Growth - Direct Plan | 1 |
    Then 2 transactions should be ticked
    And Delete Selected should be enabled
    When the user clicks Delete Selected
    Then the pop-up should ask "Are you sure you want to delete the selected transactions?"
    When the user clicks OK on the pop-up
    Then today's "Mutual Funds" transactions should not be listed for:
      | Parag Parikh Flexi Cap Fund - Growth - Direct Plan      | 3 |
      | Parag Parikh ELSS Tax Saver Fund - Growth - Direct Plan | 1 |
