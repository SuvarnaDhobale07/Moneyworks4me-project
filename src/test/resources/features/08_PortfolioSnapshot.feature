@portfolio @snapshot
Feature: My Portfolio - Snapshot
  As a logged-in MoneyWorks4Me user
  I want the Snapshot to show my Total, Stocks, Mutual Fund, Debt & Cash and Gold & Commodities holdings correctly
  So that I can trust the numbers I invest with

  # User key from testdata/users.json (must have a portfolio). Read-only: nothing is changed.
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    And the user selects "Master Portfolio" in the portfolio dropdown

  # ============================== PAGE ==============================
  @snapshot-page
  Scenario: Snapshot page shows the title, XIRR, sub tabs and toolbar
    Then the portfolio page title should be "Snapshot"
    And the XIRR value should be shown
    And the portfolio sub tabs should be:
      | Snapshot            |
      | Transactions        |
      | Boughtlist          |
      | Performance Summary |
    And these snapshot toolbar items should be shown:
      | Auto Import         |
      | Add Transactions    |
      | Upload Transactions |
      | Export Holdings     |
      | Expected Dividend   |
      | Portfolio Verdict   |

  @snapshot-cards
  Scenario: All five asset cards show a value and a gain/loss
    Then these portfolio asset cards should be displayed with a value:
      | allstocktab | Total Portfolio       |
      | stocktab    | Stocks Portfolio      |
      | mutualfund  | Mutual Fund Portfolio |
      | liquidtab   | Debt & Cash           |
      | goldtab     | Gold & Commodities    |
    And the "allstocktab" asset card should be active

  # ============================== TOTAL PORTFOLIO ==============================
  @total-portfolio
  Scenario: Total Portfolio shows the allocation across asset classes
    When the user clicks the "allstocktab" asset card
    Then the "allstocktab" asset card should be active
    And the "totalportfolio" section should be shown
    And the "totalportfolio" section should have these columns:
      | Particulars                     |
      | DeciZen                         |
      | Allocation % of Total Portfolio |
      | Allocation % from Direct Stocks |
      | Allocation % from Mutual Funds  |
      | Market Value                    |
    And the "totalportfolio" section should list these groups:
      | Stocks |
      | Debt   |
    And the allocation of the "totalportfolio" groups should add up to 100%
    And opening the first group in "totalportfolio" should show its holdings

  @total-portfolio
  Scenario: Show All and Hide All open and close every group
    When the user clicks the "allstocktab" asset card
    And the user clicks Show All on the snapshot
    Then more groups should be open in "totalportfolio" than before
    When the user clicks Hide All on the snapshot
    Then the groups in "totalportfolio" should be closed again

  # ============================== STOCKS PORTFOLIO - SECTOR ==============================
  @stocks-portfolio @stocks-sector
  Scenario Outline: Stocks Portfolio by Sector (<portfolio>)
    When the user selects "<portfolio>" in the portfolio dropdown
    And the user clicks the "stocktab" asset card
    And the user groups the stock holdings by "sector-tab"
    Then the "stocktab" asset card should be active
    And the "sector-tab" stock grouping should be active
    And the "stocks" section should have these columns:
      | Sector         |
      | DeciZen        |
      | Allocation(%)  |
      | Quantity       |
      | Avg. Buy Price |
      | CMP            |
      | Invested Value |
      | Market Value   |
      | Total Return   |
    And the "sector" section should list at least 1 group
    And every "sector" row's Total Return should equal (Market Value - Invested Value) / Invested Value
    And the "sector" allocations plus the Stock Liquid Amount % should add up to 100%
    And the Stocks Portfolio card should equal the "sector" Market Value total plus the Stock Liquid Amount
    And opening the first group in "sector" should show its holdings

    Examples:
      | portfolio        |
      | Master Portfolio |
      | Omega            |

  # ============================== STOCKS PORTFOLIO - MARKET CAP ==============================
  @stocks-portfolio @stocks-marketcap
  Scenario Outline: Stocks Portfolio by Market Cap (<portfolio>)
    When the user selects "<portfolio>" in the portfolio dropdown
    And the user clicks the "stocktab" asset card
    And the user groups the stock holdings by "marketcap-tab"
    Then the "marketcap-tab" stock grouping should be active
    And every "marketcap" group should be one of "Large Cap, Mid Cap, Small Cap, Micro Cap, Others"
    And every "marketcap" row's Total Return should equal (Market Value - Invested Value) / Invested Value
    And the "marketcap" allocations plus the Stock Liquid Amount % should add up to 100%
    And the "marketcap" Invested Value total should equal the "sector" Invested Value total

    Examples:
      | portfolio        |
      | Master Portfolio |
      | Omega            |

  # ============================== STOCKS PORTFOLIO - COMPANY ==============================
  @stocks-portfolio @stocks-company
  Scenario Outline: Stocks Portfolio by Company (<portfolio>)
    When the user selects "<portfolio>" in the portfolio dropdown
    And the user clicks the "stocktab" asset card
    And the user groups the stock holdings by "company-tab"
    Then the "company-tab" stock grouping should be active
    And at least 1 company should be listed in the Company view
    And every company's Invested Value should equal Quantity x Avg. Buy Price
    And every company's Market Value should equal Quantity x CMP
    And every company's Total Return should equal (Market Value - Invested Value) / Invested Value
    And the Company view Invested Value total should equal the "sector" Invested Value total

    Examples:
      | portfolio        |
      | Master Portfolio |
      | Omega            |

  # ============================== MUTUAL FUND PORTFOLIO ==============================
  @mutual-fund-portfolio
  Scenario Outline: Mutual Fund Portfolio shows correct fund values (<portfolio>)
    When the user selects "<portfolio>" in the portfolio dropdown
    And the user clicks the "mutualfund" asset card
    Then the "mutualfund" asset card should be active
    And the "equityMF" section should be shown
    And the "equityMF" section should have these columns:
      | Fund Name      |
      | DeciZen        |
      | Allocation(%)  |
      | Units          |
      | Avg. Buy NAV   |
      | Current NAV    |
      | Invested Value |
      | Market Value   |
      | Overall Gain   |
    And at least 1 fund should be listed in the Mutual Fund Portfolio
    And every fund's Invested Value should equal Units x Avg. Buy NAV
    And every fund's Market Value should equal Units x Current NAV
    And every fund's Overall Gain should equal Market Value - Invested Value with the right percentage
    And every fund should show its DeciZen ratings
    And the fund allocations should not exceed 100%
    And the MF Liquid Amount should be shown

    Examples:
      | portfolio        |
      | Master Portfolio |
      | Omega            |

  # ============================== DEBT & CASH ==============================
  @debt-cash
  Scenario: Debt & Cash shows debt and cash holdings
    When the user clicks the "liquidtab" asset card
    Then the "liquidtab" asset card should be active
    And the "debt-company-list-div-id" section should be shown
    And the "debt-company-list-div-id" section should have these columns:
      | Name           |
      | Allocation(%)  |
      | Quantity       |
      | Avg. Buy Price |
      | Current Price  |
      | Invested Value |
      | Market Value   |
      | Total Return   |

  # ============================== GOLD & COMMODITIES ==============================
  @gold-commodities
  Scenario: Gold & Commodities shows gold and commodity holdings
    When the user clicks the "goldtab" asset card
    Then the "goldtab" asset card should be active
    And the "gold-company-list-div-id" section should be shown
    And the "gold-company-list-div-id" section should have these columns:
      | Name           |
      | Allocation(%)  |
      | Qty            |
      | Avg. Buy Price |
      | Current Price  |
      | Invested Value |
      | Market Value   |
      | Total Return   |

  # ============================== PORTFOLIO DROPDOWN ==============================
  @snapshot-dropdown
  Scenario: Portfolio dropdown lists the main portfolios
    Then the portfolio dropdown should contain "Master Portfolio"
    And the portfolio dropdown should contain "Omega"
    And the portfolio dropdown should contain "Outside Omega"
    And the portfolio dropdown should have at least 3 options

  @snapshot-dropdown
  Scenario Outline: Switching to "<portfolio>" reloads the snapshot
    When the user selects "<portfolio>" in the portfolio dropdown
    Then the selected portfolio should be "<portfolio>"
    And the "allstocktab" asset card should be displayed

    Examples:
      | portfolio        |
      | Omega            |
      | Outside Omega    |
      | Master Portfolio |

  @snapshot-links
  Scenario: Portfolio Verdict link on the snapshot opens the verdict
    When the user clicks the Portfolio Verdict link on the snapshot
    Then the page URL should contain "/portfolio-verdict"
