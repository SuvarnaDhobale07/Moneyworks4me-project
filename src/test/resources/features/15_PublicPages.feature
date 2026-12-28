@public-pages @public
Feature: Public pages that are not in the menus tests
  As a visitor
  I want every public page to open with the right content
  So that no link leads to an empty or broken page

  @page-health
  Scenario Outline: "<page>" opens with the heading "<heading>"
    When the user opens the page "<path>"
    Then the page should open without a not-found error
    And the page should have a title
    And the page heading should contain "<heading>"

    Examples: Funds and X-Ray pages
      | page                         | path                                                                        | heading                        |
      | Best Tax Saver (ELSS) Funds  | /mutual-funds/best-mutual-funds/tax-savings-elss-mutual-funds/              | ELSS                           |
      | Sensex Index Funds           | /mutual-funds/category/index-sensex-funds                                   | Sensex Index Fund              |
      | Top Performing ELSS screen   | /mutual-fund/screener/top-performing-elss-funds                             | Top Performing ELSS Funds      |
      | Fund X-Ray                   | /mutual-funds/parag-parikh-flexi-cap-fund-growth-direct-plan/fund-analysis  | Parag Parikh Flexi Cap         |
      | Company X-Ray                | /indianstocks/large-cap/it-ites/it-software/infosys/company-info            | Infosys                        |

    Examples: Learn and planning pages
      | page                         | path                                                                        | heading                        |
      | Investment Shastra blog      | /blog                                                                       | invest                         |
      | Videos & Tutorials           | /stock-market/safe-investment/learn-stock-market-investment                 | Learn stock market investing   |
      | Handbook (Empty your cup)    | /dashboard/sensible-investing/empty-your-cup/why-should-i-read-this-book    | What you will learn            |
      | Retirement Planning          | /financial-planning/retirement-planning                                     | retire                         |
      | Financial Planning Tool      | /financial-planning                                                         | Financial Planning             |

    Examples: Company and advisory pages
      | page                         | path                                                                        | heading                        |
      | Plans & Subscriptions        | /payment/index/subscriptions                                                | Choose How You Want to Invest  |
      | Omega Portfolio Advisory     | /omega/portfolio-advisory                                                   | Wealth                         |
      | About Us                     | /omega/portfolio-advisory/about-us                                          | Who are we                     |
      | The Omega Way                | /omega/portfolio-advisory/the-omega-way                                     | Client First                   |
      | Sapphire Stock Advisory      | /stock-advisory                                                             | Portfolio                      |
      | Customer Reviews             | /customer-testimonials/                                                     | Why Investors Trust            |
      | Contact Us                   | /contact-us                                                                 | We love listening to you       |
      | Partner with Us              | /index/partner-invitation/                                                  | partnership                    |
      | Sitemap                      | /site-map/                                                                  | Sitemap                        |
      | Create free account          | /registration/                                                              | Create your Free Account       |

    Examples: Legal and compliance pages
      | page                         | path                                                                        | heading                        |
      | Complaint Status             | /complaint/status/                                                          | Complaint Status               |
      | Refund Policy                | /index/cancellation-and-refund/                                             | Cancellation and Refund Policy |
      | Terms & Conditions           | /stock-market/about/terms-of-use/                                           | Terms and Conditions           |
      | Disclaimer                   | /stock-market/about/disclaimer/                                             | Disclaimer                     |
      | Disclosure                   | /stock-market/about/disclosure/                                             | Disclosure                     |
      | PML Act                      | /complaint/pml-act/                                                         | Money Laundering               |
      | Grievance Redressal Process  | /complaint/grievance-redressal-process/                                     | Grievance Redressal            |

  @page-health
  Scenario: Market Pulse opens
    When the user opens the page "/pulse/"
    Then the page should open without a not-found error
    And the page should have a title

  @page-health
  Scenario: Analyst Notes opens
    When the user opens the page "/company/report/view-all/"
    Then the page should open without a not-found error
    And the page should have a title

  @paid-tool
  Scenario: Fund Portfolio Analyzer asks a visitor to subscribe
    When the user opens the page "/mutual-funds-investment/fund-analysis-tool/"
    Then the page URL should contain "/index/access-to-paid-tools"
    And the page should open without a not-found error

  @page-health
  Scenario: Investor charter downloads as a PDF
    Then the file "/pdf/investor-charter-v2.pdf" should download as a PDF

  @not-found
  Scenario: An unknown address shows the not-found page
    When the user opens the page "/this-page-does-not-exist-qa-check"
    Then the page should show the not-found message
