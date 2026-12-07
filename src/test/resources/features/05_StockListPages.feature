@stock-lists
Feature: Stocks menu and stock list pages
  As a MoneyWorks4Me visitor
  I want to use the Stocks menu
  So that I can browse stock lists by index, market cap and theme

  Background:
    Given the user opens the MoneyWorks4Me home page

  @menu
  Scenario: Stocks menu shows all sections
    When the user opens the "Stocks" menu
    Then the "Stocks" menu should contain these items:
      | Stock Screener       |
      | Best Stocks          |
      | Popular Screens      |
      | Market Pulse         |
      | Nifty 50             |
      | Nifty 500            |
      | BSE Sensex           |
      | Sapphire Portfolio   |
      | Large Cap            |
      | Mid Cap              |
      | Small Cap            |
      | Company News         |
      | Top Business Houses Group |
      | High Growth Stocks   |
      | Top Gainers Today    |
      | Top Pharma Companies |

  # ---------- Every menu link opens the right page ----------
  @menu-navigation
  Scenario Outline: Stocks menu "<item>" opens the correct page
    When the user opens the "Stocks" menu
    And the user clicks "<item>" in the "Stocks" menu
    Then the page URL should contain "<url>"
    And the page heading should contain "<heading>"

    Examples:
      | item                      | url                                         | heading                          |
      | Stock Screener            | /stock-market/stock-screener                | Stock Screener                   |
      | Best Stocks               | /find-best-stocks-indian-share-market       | best stocks                      |
      | Popular Screens           | /best-fundamental-stock-screener-india      | Stock Screens                    |
      | Market Pulse              | /pulse                                      |                                  |
      | Nifty 50                  | /top-nifty50-companies-list                 | Nifty 50                         |
      | Nifty 500                 | /top-nse500-companies-list                  | Nifty 500                        |
      | BSE Sensex                | /top-bse30-companies-list                   | Sensex                           |
      | Sapphire Portfolio        | /stock-advisory/sapphire/stock-portfolio    | Stock Portfolio                  |
      | Large Cap                 | /top-large-cap-companies-list               | Large Cap                        |
      | Mid Cap                   | /top-mid-cap-companies-list                 | Mid Cap                          |
      | Small Cap                 | /top-small-cap-companies-list               | Small Cap                        |
      | Company News              | /indianstocks/company-news                  | News                             |
      | Top Business Houses Group | /stock-market/business-houses               | Business Houses                  |
      | High Growth Stocks        | /high-growth-stocks                         | High Growth Stocks               |
      | Top Gainers Today         | /best-index/intraday-gainers                | Top Gainers                      |
      | Top Pharma Companies      | /top-pharma-companies-in-india              | Pharma                           |

  # ---------- Stock list table pages ----------
  @list-table
  Scenario Outline: "<item>" page lists stocks with key columns
    When the user opens the "Stocks" menu
    And the user clicks "<item>" in the "Stocks" menu
    Then the stock list table should be displayed
    And the stock list should have at least <minRows> stocks
    And the stock list table should have these columns:
      | Company Name    |
      | CMP\|LTP        |
      | Market Cap (Cr) |
      | P/E             |

    Examples:
      | item                 | minRows |
      | Nifty 50             | 50      |
      | Nifty 500            | 25      |
      | BSE Sensex           | 30      |
      | Large Cap            | 25      |
      | Mid Cap              | 25      |
      | Small Cap            | 25      |

  # Top Pharma uses its own column names
  @list-table
  Scenario: "Top Pharma Companies" page lists stocks with key columns
    When the user opens the "Stocks" menu
    And the user clicks "Top Pharma Companies" in the "Stocks" menu
    Then the stock list table should be displayed
    And the stock list should have at least 25 stocks
    And the stock list table should have these columns:
      | Company Name         |
      | DeciZen              |
      | Market cap (Rs. Cr.) |
      | CMP (Change %)       |
      | Latest P/E           |
      | Latest P/BV          |

  @list-table
  Scenario Outline: Opening a stock from "<item>" shows its analysis page
    When the user opens the "Stocks" menu
    And the user clicks "<item>" in the "Stocks" menu
    And the user opens stock number 1 from the list
    Then the stock analysis page for that stock should open

    Examples:
      | item       |
      | Nifty 50   |
      | BSE Sensex |
      | Mid Cap    |

  @list-other
  Scenario: Top Gainers Today lists stocks
    When the user opens the "Stocks" menu
    And the user clicks "Top Gainers Today" in the "Stocks" menu
    Then the page should link to at least 10 stocks
