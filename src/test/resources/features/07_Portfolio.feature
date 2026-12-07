@portfolio
Feature: Portfolio menu - each page checked individually
  As a logged-in MoneyWorks4Me subscriber
  I want to see my portfolio, its risks, my watchlist and the portfolio verdict
  So that I can manage my investments

  # Portfolio pages show the user's own data, so every scenario logs in first.
  # The user key comes from testdata/users.json - pick one that has a portfolio.
  Background:
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully

  @portfolio-menu
  Scenario: Portfolio menu shows all items
    When the user opens the "Portfolio" menu
    Then the "Portfolio" menu should contain these items:
      | My Portfolio                         |
      | Portfolio Risk Analysis              |
      | Watchlist                            |
      | Portfolio Verdict                    |
      | How many stocks to own in portfolio? |
      | Market Timing Strategies             |

  # ===================== MY PORTFOLIO =====================
  @my-portfolio
  Scenario: My Portfolio shows the snapshot with asset cards
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    Then the page URL should contain "/portfolio-management/portfolio/snapshot"
    And the portfolio page title should be "Snapshot"
    And these portfolio asset cards should be displayed with a value:
      | allstocktab | Total Portfolio       |
      | stocktab    | Stocks Portfolio      |
      | mutualfund  | Mutual Fund Portfolio |
      | liquidtab   | Debt & Cash           |
      | goldtab     | Gold & Commodities    |
    And the portfolio sub tabs should be:
      | Snapshot            |
      | Transactions        |
      | Boughtlist          |
      | Performance Summary |

  @my-portfolio @dropdown
  Scenario: Switch portfolio using the dropdown
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    Then the portfolio dropdown should contain "Master Portfolio"
    When the user selects "Outside Omega" in the portfolio dropdown
    Then the selected portfolio should be "Outside Omega"
    When the user selects "Master Portfolio" in the portfolio dropdown
    Then the selected portfolio should be "Master Portfolio"

  @my-portfolio
  Scenario: Clicking an asset card makes it active
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    And the user clicks the "stocktab" asset card
    Then the "stocktab" asset card should be active

  @my-portfolio
  Scenario Outline: My Portfolio sub tab "<tab>" opens
    When the user opens the "Portfolio" menu
    And the user clicks "My Portfolio" in the "Portfolio" menu
    And the user opens the "<tab>" portfolio tab
    Then the page URL should contain "<url>"
    And the active portfolio tab should be "<tab>"

    Examples:
      | tab                 | url                                              |
      | Transactions        | /portfolio-management/portfolio/transactions     |
      | Boughtlist          | /portfolio-management/portfolio/boughtlist       |
      | Performance Summary | /portfolio-management/portfolio/performance-summary |

  # ===================== PORTFOLIO RISK ANALYSIS =====================
  @portfolio-risk
  Scenario: Portfolio Risk Analysis shows all risk charts
    When the user opens the "Portfolio" menu
    And the user clicks "Portfolio Risk Analysis" in the "Portfolio" menu
    Then the page URL should contain "/portfolio-management/portfolio/risk"
    And the risk page heading should contain "My Risks"
    And these risk charts should be shown:
      | summary_asset_chart       |
      | portfolio_strength_chart  |
      | portfolio_valuation_chart |
      | downside_potential_chart  |
      | summary_business_chart    |
      | summary_liquidity_chart   |
      | summary_valuation_chart   |
      | summary_mcap_chart        |

  # ===================== WATCHLIST =====================
  @watchlist
  Scenario: Watchlist page shows the user's stocks
    When the user opens the "Portfolio" menu
    And the user clicks "Watchlist" in the "Portfolio" menu
    Then the page URL should contain "/portfolio-management/watch-list"
    And the watchlist heading should be "My Watchlist"
    And the add-to-watchlist search box should be displayed
    And the watchlist table should have these columns:
      | Stock                  |
      | DeciZen                |
      | CMP (Change%)          |
      | Price (Date) When Added|
      | Change % Since Added   |
      | Action                 |

  @watchlist
  Scenario Outline: Watchlist can be grouped by <group>
    When the user opens the "Portfolio" menu
    And the user clicks "Watchlist" in the "Portfolio" menu
    And the user groups the watchlist by "<radio>"
    Then the watchlist group "<radio>" should be selected

    Examples:
      | group      | radio     |
      | Sector     | sector    |
      | Market Cap | marketcap |
      | Company    | company   |

  # Changes the account's watchlist (adds then removes the stock). Excluded from default runs.
  # Run with: mvn test "-Dcucumber.filter.tags=@modifies-data"
  @watchlist @modifies-data
  Scenario: Add a stock to the watchlist and remove it
    Given "ITC" is not in the watchlist
    When the user searches for "ITC"
    And the user selects "ITC" from the results
    And the user adds the stock to the watchlist
    Then the watchlist should contain "ITC"
    When the user removes "ITC" from the watchlist
    Then the watchlist should not contain "ITC"

  # ===================== PORTFOLIO VERDICT =====================
  @portfolio-verdict
  Scenario: Portfolio Verdict shows the analysis report
    When the user opens the "Portfolio" menu
    And the user clicks "Portfolio Verdict" in the "Portfolio" menu
    Then the page URL should contain "/portfolio-verdict"
    And the verdict report title should contain "Portfolio Analysis Report"
    And the verdict table of contents should be displayed
    And the verdict aspect table should have at least 5 rows
    And the verdict page should contain these sections:
      | Direct Stocks Analysis      |
      | Areas that need your attention |
      | Actions Required            |
      | Concentration and Valuation |
    And the Download Report button should be present

  @portfolio-verdict
  Scenario: Portfolio Verdict can switch portfolio view
    When the user opens the "Portfolio" menu
    And the user clicks "Portfolio Verdict" in the "Portfolio" menu
    Then the verdict toggle button should be shown
    When the user clicks the verdict toggle button
    Then the verdict report title should change
