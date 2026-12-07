@my-premium
Feature: My Premium - plan pages of a subscribed user
  As a subscribed MoneyWorks4Me user
  I want My Premium to list my plans and open each plan's page
  So that I can act on the advice of the plans I bought

  # ===================== Menu per user (data provider) =====================
  # Each user's plans come from testdata/users.json -> expectedPlans
  @premium-menu
  Scenario Outline: My Premium lists the plans of the <plan> user
    Given the user is on the login page
    When the user logs in as "<user>"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    Then the My Premium menu should list every plan of the user

    Examples:
      | user                               | plan                                   |
      | SAPPHIRE_CONC                      | Sapphire Conc                          |
      | SAPPHIRE_CONC_DIVERS               | Sapphire Conc + Divers                 |
      | SAPPHIRE_CONC_DIVERS_SUPERSTAR_AMP | Sapphire Conc + Divers + Superstar AMP |
      | SAPPHIRE_CONC_CORE_SUPERSTAR       | Sapphire Conc + Core Superstar         |
      | OMEGA                              | Omega                                  |
      | OMEGA_SUPERSTAR_AMP                | Omega + Superstar AMP                  |
      | OMEGA_SAPPHIRE_CONC_DIVERS         | Omega + Sapphire Conc + Divers         |

  @premium-menu
  Scenario: My Premium menu items of the Omega + Sapphire user
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    Then the "My Premium" menu should contain these items:
      | Omega                           |
      | Sapphire Diversified Portfolio  |
      | Sapphire Concentrated Portfolio |

  # ===================== Omega =====================
  @premium-omega
  Scenario: Omega shows the investment actions
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    And the user clicks "Omega" in the "My Premium" menu
    Then the page URL should contain "/roboadvisor/dashboard/investment-action"
    And the Omega page heading should contain "Your Investment Action"
    And the Omega risk profile and portfolio networth should be shown
    And the Omega net cash required should be shown
    And the Omega summary table should have the columns:
      | Action             |
      | Stocks (No.)       |
      | Mutual Funds (No.) |
      | Gold               |
      | Total              |
    And the Omega "Buy" total should equal stocks + mutual funds + gold
    And the Omega "Sell" total should equal stocks + mutual funds + gold
    And the Omega page should show the sections:
      | Stocks Net Deployment |
      | Fund Net Deployment   |
      | Gold Deployment       |

  @premium-omega
  Scenario: Omega RAD Report opens
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    And the user clicks "Omega" in the "My Premium" menu
    Then the Omega RAD Report link should be shown
    When the user opens the Omega RAD Report
    Then the page URL should contain "/roboadvisor/dashboard/rad-report"

  # ===================== Sapphire =====================
  @premium-sapphire
  Scenario Outline: <portfolio> shows BUY, Hold and SELL advice
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    And the user clicks "<portfolio>" in the "My Premium" menu
    Then the page URL should contain "<url>"
    And the Sapphire page title should be "<portfolio>"
    And the Sapphire page should have BUY, Hold and SELL sections
    And the Sapphire "BUY" table should have the columns:
      | Company Name   |
      | Allocation(%)  |
      | Buy Date       |
      | Trigger Price  |
      | Current Price  |
      | Return (%)     |
    And the Sapphire "SELL" table should have the columns:
      | Company Name |
      | Buy Price    |
      | Sell Date    |
      | Sell Price   |
      | Return(%)    |
    And the Sapphire "BUY" list should have at least 1 stock
    And every Sapphire "BUY" return should equal (current price - trigger price) / trigger price
    And the Sapphire "BUY" allocation should not exceed 100%
    And the Build Order Now button should be present

    Examples:
      | portfolio                       | url                                                     |
      | Sapphire Diversified Portfolio  | /stock-advisory/sapphire/sapphire-diversified-portfolio  |
      | Sapphire Concentrated Portfolio | /stock-advisory/sapphire/sapphire-concentrated-portfolio |

  @premium-sapphire
  Scenario: A BUY stock can be selected and opened
    Given the user is on the login page
    When the user logs in as "OMEGA_SAPPHIRE_CONC_DIVERS"
    Then the user should be logged in successfully
    When the user opens the "My Premium" menu
    And the user clicks "Sapphire Concentrated Portfolio" in the "My Premium" menu
    And the user ticks BUY stock 1 on the Sapphire page
    Then BUY stock 1 should be ticked on the Sapphire page
    When the user opens BUY stock 1 on the Sapphire page
    Then the stock analysis page for the Sapphire stock should open
