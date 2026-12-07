@search
Feature: Stock search and stock details
  As a MoneyWorks4Me visitor
  I want to search for a stock and open its analysis page
  So that I can check its Quality, Valuation and Price Trend

  Background:
    Given the user opens the MoneyWorks4Me home page

  @search-ui @smoke
  Scenario: Search popup opens from the header
    When the user opens the search box
    Then the search popup should be displayed

  @search-results
  Scenario Outline: Searching "<search>" shows "<stock>" in the results
    When the user searches for "<search>"
    Then the search results should contain "<stock>"
    And the results should be under the "STOCKS" heading
    And the "<stock>" result should show a price

    Examples:
      | search           | stock                    |
      | Tata Consultancy | Tata Consultancy         |
      | Infosys          | Infosys                  |
      | HDFC Bank        | HDFC Bank                |
      | Reliance         | Reliance Industries      |

  @search-results
  Scenario: A partial name returns several stocks
    When the user searches for "Tata"
    Then the search should return at least 2 stocks

  @search-negative
  Scenario: A meaningless search returns no stock
    When the user searches for "zzqxjw"
    Then no stock results should be shown

  @stock-details
  Scenario Outline: Open "<stock>" from search and check its details page
    When the user searches for "<search>"
    And the user selects "<stock>" from the results
    Then the stock details page should open for "<stock>"
    And the NSE code should be "<nse>"
    And the current price should be greater than 0
    And the "Quality", "Valuation" and "Price Trend" ratings should be shown
    # Add to Portfolio is only shown to logged-in users; this feature runs logged out
    And the Add to Watchlist button should be present
    And the stock page should contain these sections:
      | 10 Year X-Ray        |
      | Price Chart          |
      | Price to Earnings    |
      | Shareholding Pattern |
      | Financials           |

    Examples:
      | search           | stock               | nse      |
      | Tata Consultancy | Tata Consultancy    | TCS      |
      | Infosys          | Infosys             | INFY     |
      | HDFC Bank        | HDFC Bank           | HDFCBANK |
      | Reliance         | Reliance Industries | RELIANCE |
