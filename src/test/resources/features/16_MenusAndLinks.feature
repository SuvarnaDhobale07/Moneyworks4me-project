@menus-links @public
Feature: Plan Goals, Analyst Corner, Our Plans and Learn menus, footer and broken links
  As a visitor
  I want every menu and footer link to work
  So that I never land on a broken page

  Background:
    Given the user opens the MoneyWorks4Me home page

  # ===================== Menus not covered by the Stocks / Funds / Portfolio tests =====================
  @menu
  Scenario Outline: "<menu>" menu shows its items
    When the user opens the "<menu>" menu
    Then the "<menu>" menu should contain these items:
      | <item1> |
      | <item2> |

    Examples:
      | menu           | item1                      | item2                  |
      | Plan Goals     | Financial Planning         | Retirement Planning    |
      | Analyst Corner | Analyst Notes              | Analyst Notes          |
      | Our Plans      | Omega - Portfolio Advisory | Plans & Subscriptions  |
      | Learn          | Investment Shastra         | Videos & Tutorials     |

  @menu-navigation
  Scenario Outline: "<menu>" menu "<item>" opens the correct page
    When the user opens the "<menu>" menu
    And the user clicks "<item>" in the "<menu>" menu
    Then the page URL should contain "<url>"
    And the page should open without a not-found error

    Examples:
      | menu           | item                       | url                                     |
      | Plan Goals     | Retirement Planning        | /financial-planning/retirement-planning |
      | Analyst Corner | Analyst Notes              | /company/report/view-all                |
      | Our Plans      | Omega - Portfolio Advisory | /omega/portfolio-advisory               |
      | Our Plans      | Plans & Subscriptions      | /payment/index/subscriptions            |
      | Learn          | Investment Shastra         | /investmentshastra                      |
      | Learn          | Videos & Tutorials         | /learn-stock-market-investment          |

  @menu-html
  Scenario Outline: Every link in the "<menu>" menu has a valid address
    Then every link in the "<menu>" menu should have a valid address

    Examples:
      | menu           |
      | Stocks         |
      | Funds          |
      | Portfolio      |
      | Plan Goals     |
      | Analyst Corner |
      | Our Plans      |
      | Learn          |

  # ===================== Footer =====================
  @footer
  Scenario Outline: Footer social link "<name>" points to <host>
    Then the footer link "<name>" should point to "<host>"

    Examples:
      | name      | host                    |
      | Linkedin  | linkedin.com/company    |
      | Facebook  | facebook.com            |
      | Youtube   | youtube.com             |
      | Instagram | instagram.com           |
      | Twitter   | twitter.com             |

  @footer
  Scenario: Footer links to the legal and compliance pages
    Then the page should link to these pages:
      | /index/cancellation-and-refund         |
      | /stock-market/about/terms-of-use       |
      | /stock-market/about/disclaimer         |
      | /stock-market/about/disclosure         |
      | /complaint/pml-act                     |
      | /complaint/grievance-redressal-process |
      | /complaint/status                      |
      | /pdf/investor-charter                  |
      | smartodr.in                            |

  @footer
  Scenario: Footer links to every calculator
    Then the page should link to these pages:
      | /calculators/sip-calculator          |
      | /calculators/fd-calculator           |
      | /calculators/lumpsum-calculator      |
      | /calculators/rd-calculator           |
      | /calculators/ppf-calculator          |
      | /calculators/cagr-calculator         |
      | /calculators/reverse-cagr-calculator |
      | /calculators/retirement-calculator   |

  # ===================== Broken links (slow: about one request every half second) =====================
  @broken-links
  Scenario: All header, menu and footer links open a working page
    Then all header, menu and footer links should open a working page
