@calculators @public
Feature: FD, Lumpsum, RD, PPF and Reverse CAGR calculators
  As a visitor planning an investment
  I want the footer calculators to give correct answers
  So that I can trust the numbers

  # ===================== Calculators hub =====================
  @calculator-hub
  Scenario: Calculators page links to every calculator
    When the user opens the page "/calculators"
    Then the page should open without a not-found error
    And the page should link to these pages:
      | /calculators/sip-calculator          |
      | /calculators/lumpsum-calculator      |
      | /calculators/fd-calculator           |
      | /calculators/rd-calculator           |
      | /calculators/ppf-calculator          |
      | /calculators/cagr-calculator         |
      | /calculators/reverse-cagr-calculator |
      | /calculators/retirement-calculator   |

  # ===================== FD =====================
  @fd-calculator
  Scenario: FD calculator shows default values
    When the user opens the "fd" calculator
    Then the page heading should contain "FD Calculator"
    And the calculator input "fd-investment-in" should be "100000"
    And the calculator input "fd-rate-in" should be "6"
    And the calculator input "fd-tenure-in" should be "5"
    And the selected compounding should be "Yearly"
    And the FD result should match the FD formula

  @fd-calculator
  Scenario Outline: FD calculator with <frequency> compounding
    When the user opens the "fd" calculator
    And the user chooses "<frequency>" compounding
    Then the selected compounding should be "<frequency>"
    And the FD result should match the FD formula

    Examples:
      | frequency   |
      | Half-Yearly |
      | Quarterly   |
      | Monthly     |

  @fd-calculator
  Scenario Outline: FD calculator - <amount> at <rate>% for <years> years, <frequency>
    When the user opens the "fd" calculator
    And the user sets calculator input "fd-investment-in" to "<amount>"
    And the user sets calculator input "fd-rate-in" to "<rate>"
    And the user sets calculator input "fd-tenure-in" to "<years>"
    And the user chooses "<frequency>" compounding
    Then the FD result should match the FD formula

    Examples:
      | amount  | rate | years | frequency |
      | 250000  | 7.5  | 3     | Quarterly |
      | 1000000 | 8    | 10    | Yearly    |

  # ===================== Lumpsum =====================
  @lumpsum-calculator
  Scenario: Lumpsum calculator shows default values
    When the user opens the "lumpsum" calculator
    Then the page heading should contain "Lumpsum Calculator"
    And the calculator input "investment-amount-in" should be "100000"
    And the calculator input "expected-returns-in" should be "14"
    And the calculator input "time-period-in" should be "10"
    And the Lumpsum result should match the Lumpsum formula

  @lumpsum-calculator
  Scenario Outline: Lumpsum calculator - <amount> at <rate>% for <years> years
    When the user opens the "lumpsum" calculator
    And the user sets calculator input "investment-amount-in" to "<amount>"
    And the user sets calculator input "expected-returns-in" to "<rate>"
    And the user sets calculator input "time-period-in" to "<years>"
    Then the Lumpsum result should match the Lumpsum formula

    Examples:
      | amount | rate | years |
      | 50000  | 12   | 5     |
      | 500000 | 10   | 20    |

  # ===================== RD =====================
  @rd-calculator
  Scenario: RD calculator shows default values
    When the user opens the "rd" calculator
    Then the page heading should contain "RD Calculator"
    And the calculator input "rd-monthly-in" should be "10000"
    And the calculator input "rd-rate-in" should be "6"
    And the calculator input "rd-tenure-in" should be "36"
    And the RD result should match the RD formula

  @rd-calculator
  Scenario Outline: RD calculator - <monthly> per month at <rate>% for <months> months
    When the user opens the "rd" calculator
    And the user sets calculator input "rd-monthly-in" to "<monthly>"
    And the user sets calculator input "rd-rate-in" to "<rate>"
    And the user sets calculator input "rd-tenure-in" to "<months>"
    Then the RD result should match the RD formula

    Examples:
      | monthly | rate | months |
      | 5000    | 7    | 24     |
      | 20000   | 6.5  | 60     |

  # ===================== PPF =====================
  @ppf-calculator
  Scenario: PPF calculator shows default values
    When the user opens the "ppf" calculator
    Then the page heading should contain "PPF Calculator"
    And the calculator input "ppf-yearly-in" should be "100000"
    And the calculator input "ppf-rate-in" should be "7.1"
    And the calculator input "ppf-tenure-in" should be "15"
    And the PPF result should match the PPF formula

  @ppf-calculator
  Scenario Outline: PPF calculator - <yearly> per year at <rate>% for <years> years
    When the user opens the "ppf" calculator
    And the user sets calculator input "ppf-yearly-in" to "<yearly>"
    And the user sets calculator input "ppf-rate-in" to "<rate>"
    And the user sets calculator input "ppf-tenure-in" to "<years>"
    Then the PPF result should match the PPF formula

    Examples:
      | yearly | rate | years |
      | 150000 | 7.1  | 15    |
      | 50000  | 7.1  | 20    |

  # ===================== Reverse CAGR =====================
  @reverse-cagr-calculator
  Scenario: Reverse CAGR calculator shows default values
    When the user opens the "reverse-cagr" calculator
    Then the page heading should contain "Reverse CAGR Calculator"
    And the calculator input "rcagr-initial" should be "10000"
    And the calculator input "rcagr-rate" should be "14.87"
    And the calculator input "rcagr-duration" should be "5"
    And the Reverse CAGR result should match the formula

  @reverse-cagr-calculator
  Scenario Outline: Reverse CAGR - <initial> at <rate>% for <years> years
    When the user opens the "reverse-cagr" calculator
    And the user sets calculator input "rcagr-initial" to "<initial>"
    And the user sets calculator input "rcagr-rate" to "<rate>"
    And the user sets calculator input "rcagr-duration" to "<years>"
    Then the Reverse CAGR result should match the formula

    Examples:
      | initial | rate | years |
      | 25000   | 12   | 10    |
      | 100000  | 8    | 3     |
