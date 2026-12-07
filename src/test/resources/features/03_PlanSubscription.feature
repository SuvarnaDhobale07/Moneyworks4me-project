@plans
Feature: Plan subscription per user
  As a subscribed MoneyWorks4Me user
  I want My Account to show the plans I bought
  So that I know which products I can use

  Background:
    Given the user is on the login page

  # One TestNG data-provider row per subscribed user.
  # Expected plans and account type come from testdata/users.json
  @plan-check
  Scenario Outline: <plan> user sees the correct active plans
    When the user logs in as "<user>"
    Then the user should be logged in successfully
    When the user opens Plan Subscription Details on My Account
    Then the account type should match the test data
    And every expected plan should be listed and active
    And every listed subscription should have valid dates

    Examples:
      | user                               | plan                                   |
      | SAPPHIRE_CONC                      | Sapphire Conc                          |
      | SAPPHIRE_CONC_DIVERS               | Sapphire Conc + Divers                 |
      | SAPPHIRE_CONC_DIVERS_SUPERSTAR_AMP | Sapphire Conc + Divers + Superstar AMP |
      | SAPPHIRE_CONC_CORE_SUPERSTAR       | Sapphire Conc + Core Superstar         |
      | OMEGA                              | Omega                                  |
      | OMEGA_SUPERSTAR_AMP                | Omega + Superstar AMP                  |
      | OMEGA_SAPPHIRE_CONC_DIVERS         | Omega + Sapphire Conc + Divers         |

  @plan-check
  Scenario: Registered (free) user has no active paid plan
    When the user logs in as "REGISTERED_USER"
    Then the user should be logged in successfully
    When the user opens Plan Subscription Details on My Account
    Then the user should have no active plan subscription

  @logout
  Scenario: Logged-in user can log out
    When the user logs in as "OMEGA"
    Then the user should be logged in successfully
    When the user logs out
    Then the user should be logged out
