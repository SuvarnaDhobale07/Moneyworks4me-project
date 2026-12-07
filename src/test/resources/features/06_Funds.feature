@funds
Feature: Funds menu - each page checked individually
  As a MoneyWorks4Me visitor
  I want every page in the Funds menu to work
  So that I can find, compare and plan mutual fund investments

  Background:
    Given the user opens the MoneyWorks4Me home page

  @funds-menu
  Scenario: Funds menu shows all items
    When the user opens the "Funds" menu
    Then the "Funds" menu should contain these items:
      | Fund Screener         |
      | Find Best Funds       |
      | Fund Compare          |
      | Best Small Cap Funds  |
      | Best Flexi Cap Funds  |
      | Best Large Cap Funds  |
      | Nifty Index Funds     |
      | SIP                   |
      | CAGR                  |
      | Retirement Calculator |
      | Third Rock Wealth     |

  @funds-menu
  Scenario: Third Rock Wealth opens the external site in a new tab
    When the user opens the "Funds" menu
    Then the "Third Rock Wealth" link in the "Funds" menu should point to "thirdrockwealth.com"
    And the "Third Rock Wealth" link in the "Funds" menu should open in a new tab

  # ===================== EXPLORE =====================
  @fund-screener
  Scenario: Fund Screener lists funds with filters
    When the user opens the "Funds" menu
    And the user clicks "Fund Screener" in the "Funds" menu
    Then the page URL should contain "/mutual-fund/screener"
    And the page heading should contain "Mutual Fund Screener"
    And the fund screener should show results
    And the "Funds found" count should match the number of funds listed
    And the fund screener should have fund house filters
    And the fund screener table should have these columns:
      | Fund Name |
      | Category  |
      | Nav (Rs.) |
      | AUM (Cr.) |

  @find-best-funds
  Scenario: Find Best Funds lists top mutual funds
    When the user opens the "Funds" menu
    And the user clicks "Find Best Funds" in the "Funds" menu
    Then the page URL should contain "/mutual-funds/best-mutual-funds/mutual-fund-list"
    And the page heading should contain "Best Mutual Funds"
    And the fund list should show at least 25 funds
    And the fund list should have Direct, Regular and Both plan filters
    And the fund list table should have these columns:
      | Fund Name |
      | Category  |
      | NAV (Rs.) |
      | AUM (Cr.) |

  @fund-compare
  Scenario: Fund Compare compares two funds side by side
    When the user opens the "Funds" menu
    And the user clicks "Fund Compare" in the "Funds" menu
    Then the page URL should contain "/compare-funds/compare-mutual-fund-schemes"
    And the page heading should contain "Compare Mutual Funds"
    And the Fund 1 and Fund 2 search boxes should be displayed
    When the user selects fund 1 "Parag Parikh Flexi Cap Fund(G)-Direct Plan" by typing "Parag Parikh Flexi"
    And the user selects fund 2 "HDFC Flexi Cap Fund(G)-Direct Plan" by typing "HDFC Flexi Cap"
    And the user clicks Compare
    Then the comparison should show "Parag Parikh Flexi Cap Fund(G)-Direct Plan" and "HDFC Flexi Cap Fund(G)-Direct Plan"
    And the comparison should have values for both funds in these rows:
      | Benchmark     |
      | Category      |
      | Assets(Rs.Cr) |
      | Expense(%)    |
      | Fund Manager  |
      | Exit Load(%)  |

  # ===================== CATEGORY =====================
  @best-small-cap-funds
  Scenario: Best Small Cap Funds page
    When the user opens the "Funds" menu
    And the user clicks "Best Small Cap Funds" in the "Funds" menu
    Then the page URL should contain "/small-cap-mutual-funds"
    And the page heading should contain "Small Cap"
    And the fund list should show at least 20 funds
    And the fund list should have Direct, Regular and Both plan filters
    And the first fund should open its fund analysis page

  @best-flexi-cap-funds
  Scenario: Best Flexi Cap Funds page
    When the user opens the "Funds" menu
    And the user clicks "Best Flexi Cap Funds" in the "Funds" menu
    Then the page URL should contain "/equity-flexi-cap-fund-list"
    And the page heading should contain "Flexi Cap"
    And the fund list should show at least 20 funds
    And the fund list should have Direct, Regular and Both plan filters
    And the first fund should open its fund analysis page

  @best-large-cap-funds
  Scenario: Best Large Cap Funds page
    When the user opens the "Funds" menu
    And the user clicks "Best Large Cap Funds" in the "Funds" menu
    Then the page URL should contain "/large-cap-mutual-funds"
    And the page heading should contain "Large Cap"
    And the fund list should show at least 20 funds
    And the fund list should have Direct, Regular and Both plan filters
    And the first fund should open its fund analysis page

  @nifty-index-funds
  Scenario: Nifty Index Funds page
    When the user opens the "Funds" menu
    And the user clicks "Nifty Index Funds" in the "Funds" menu
    Then the page URL should contain "/index-nifty-funds"
    And the page heading should contain "Nifty Index Funds"
    And the fund list should show at least 15 funds
    And the fund list should have Direct, Regular and Both plan filters
    And the first fund should open its fund analysis page

  # ===================== CALCULATORS =====================
  @sip-calculator
  Scenario: SIP calculator shows default values
    When the user opens the "Funds" menu
    And the user clicks "SIP" in the "Funds" menu
    Then the page URL should contain "/calculators/sip-calculator"
    And the calculator input "monthly-investment-in" should be "10000"
    And the calculator input "expected-returns-in" should be "14"
    And the calculator input "time-period-in" should be "10"
    And the SIP result should match the SIP formula

  @sip-calculator
  Scenario Outline: SIP calculator - <amount> per month at <rate>% for <years> years
    When the user opens the "Funds" menu
    And the user clicks "SIP" in the "Funds" menu
    And the user sets calculator input "monthly-investment-in" to "<amount>"
    And the user sets calculator input "expected-returns-in" to "<rate>"
    And the user sets calculator input "time-period-in" to "<years>"
    Then the SIP result should match the SIP formula

    Examples:
      | amount | rate | years |
      | 5000   | 12   | 15    |
      | 25000  | 10   | 20    |

  @cagr-calculator
  Scenario Outline: CAGR calculator - <initial> to <final> in <years> years
    When the user opens the "Funds" menu
    And the user clicks "CAGR" in the "Funds" menu
    Then the page URL should contain "/calculators/cagr-calculator"
    And the page heading should contain "CAGR Calculator"
    When the user sets calculator input "initial-investment" to "<initial>"
    And the user sets calculator input "final-investment" to "<final>"
    And the user sets calculator input "cagr-duration" to "<years>"
    Then the CAGR result should match the CAGR formula

    Examples:
      | initial | final  | years |
      | 5000    | 8000   | 4     |
      | 10000   | 25000  | 5     |
      | 100000  | 300000 | 10    |

  @retirement-calculator
  Scenario: Retirement calculator shows a consistent plan
    When the user opens the "Funds" menu
    And the user clicks "Retirement Calculator" in the "Funds" menu
    Then the page URL should contain "/calculators/retirement-calculator"
    And the page heading should contain "Retirement Calculator"
    And the retirement readiness status should be shown
    And the shortfall should equal corpus required minus corpus accumulated
    And the monthly expense at retirement should include inflation

  @retirement-calculator
  Scenario: Retirement calculator updates when expenses change
    When the user opens the "Funds" menu
    And the user clicks "Retirement Calculator" in the "Funds" menu
    And the user sets calculator input "monthly-expenses-in" to "80000"
    Then the monthly expense at retirement should include inflation
    And the shortfall should equal corpus required minus corpus accumulated
