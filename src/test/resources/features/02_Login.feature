@login
Feature: MoneyWorks4Me Login
  As a MoneyWorks4Me user
  I want to log in with my email and password
  So that I can use the features of my subscription plan

  Background:
    Given the user is on the login page

  # ---------- UI checks ----------
  @ui @smoke
  Scenario: Login page shows all elements
    Then the login form should be displayed
    And the login heading should be "Welcome Back"
    And the "Continue with Google" option should be displayed
    And the "Continue with Apple" option should be displayed

  @ui
  Scenario: Password is masked and can be shown
    When the user enters password "Sample@123"
    Then the password field should be masked
    When the user clicks the show password icon
    Then the password field should show plain text

  # ---------- Valid login: one TestNG data-provider row per user ----------
  # Credentials come from src/test/resources/testdata/users.json (key = user column)
  @valid
  Scenario Outline: Successful login for <plan> user
    When the user logs in as "<user>"
    Then the user should be logged in successfully

    Examples:
      | user                               | plan                                   |
      | SAPPHIRE_CONC                      | Sapphire Conc                          |
      | SAPPHIRE_CONC_DIVERS               | Sapphire Conc + Divers                 |
      | SAPPHIRE_CONC_DIVERS_SUPERSTAR_AMP | Sapphire Conc + Divers + Superstar AMP |
      | SAPPHIRE_CONC_CORE_SUPERSTAR       | Sapphire Conc + Core Superstar         |
      | OMEGA                              | Omega                                  |
      | REGISTERED_USER                    | Registered User                        |
      | OMEGA_SUPERSTAR_AMP                | Omega + Superstar AMP                  |
      | OMEGA_SAPPHIRE_CONC_DIVERS         | Omega + Sapphire Conc + Divers         |

  # ---------- Negative login ----------
  @negative
  Scenario: Login fails with a wrong password
    When the user logs in with the email of "REGISTERED_USER" and password "Wrong@12345"
    Then the login should fail and an error message should be shown

  @negative
  Scenario: Login fails with an unregistered email
    When the user logs in with email "not.registered.mw4m.auto@example.com" and password "Test@12345"
    Then the login should fail and an error message should be shown

  @negative
  Scenario Outline: Login is blocked when a field is blank
    When the user logs in with email "<email>" and password "<password>"
    Then the user should stay on the login page
    And the "<field>" field should show a required-field message

    Examples:
      | email                  | password   | field    |
      |                        | Test@12345 | email    |
      | qa.blankpass@example.com |          | password |
      |                        |            | email    |

  @negative
  Scenario Outline: Login fails with an invalid email format
    When the user logs in with email "<email>" and password "Test@12345"
    Then the user should stay on the login page

    Examples:
      | email        |
      | abc          |
      | abc@         |
      | @gmail.com   |
      | abc gmail.com|

  # ---------- Links ----------
  @links
  Scenario: Forgot password link opens the reset page
    When the user clicks the forgot password link
    Then the page URL should contain "forgot-password"

  @links
  Scenario: Create free account link opens registration
    When the user clicks the create free account link
    Then the page URL should contain "registration"
