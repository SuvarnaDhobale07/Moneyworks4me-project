# MoneyWorks4Me – Automation coverage

Checked against the live site's menus, header and footer on 7 Dec 2026.

## 1. Already automated (features 01–13)

| Area | Feature file |
|---|---|
| Home page loads | 01_HomePage |
| Login page, valid/invalid login, forgot-password and register links | 02_Login |
| Active plans per subscribed user, logout | 03_PlanSubscription |
| Header stock search, stock details page | 04_StockSearch |
| Stocks menu: every item opens, stock list tables (Nifty 50/500, Sensex, Large/Mid/Small Cap, Pharma), Top Gainers | 05_StockListPages |
| Funds menu: Fund Screener, Find Best Funds, Fund Compare, Small/Flexi/Large Cap, Nifty Index funds, SIP / CAGR / Retirement calculators | 06_Funds |
| Portfolio menu: My Portfolio, Risk Analysis, Watchlist, Portfolio Verdict | 07_Portfolio |
| Portfolio snapshot: asset cards, sector / market cap / company views | 08_PortfolioSnapshot |
| Transactions page: filters, tabs, edit/delete dialogs, validation | 09_PortfolioTransactions |
| Add transaction forms: Stocks, MF Lumpsum, MF SIP, Cash | 10_AddTransaction |
| Add → edit → delete → multi-delete stocks and funds | 11_TransactionCRUD |
| My Premium: Omega actions, RAD report, Sapphire BUY/Hold/SELL | 12_MyPremium |
| Holding quantity after buy/sell | 13_HoldingQuantity |

## 2. Newly automated (features 14–16, all public: no login needed, tag `@public`)

| Area | Feature file | Scenarios |
|---|---|---|
| Calculators hub links to all 8 calculators | 14_MoreCalculators | 1 |
| **FD calculator**: defaults, all 4 compounding options, custom values, checked against the formula | 14_MoreCalculators | 6 |
| **Lumpsum calculator**: defaults + custom values vs formula | 14_MoreCalculators | 3 |
| **RD calculator**: defaults + custom values vs quarterly-compounding formula | 14_MoreCalculators | 3 |
| **PPF calculator**: defaults + custom values vs formula | 14_MoreCalculators | 3 |
| **Reverse CAGR calculator**: final value, gain, absolute return vs formula | 14_MoreCalculators | 3 |
| 27 public pages open with the right heading and a browser title: ELSS / Sensex index funds, Top ELSS screen, Fund X-Ray, Company X-Ray, blog, Videos & Tutorials, handbook, Financial / Retirement planning, Plans & Subscriptions, Omega, About, Omega Way, Sapphire advisory, Customer reviews, Contact, Partner, Sitemap, Registration, Complaint status, Refund, T&C, Disclaimer, Disclosure, PML Act, Grievance | 15_PublicPages | 27 |
| Market Pulse, Analyst Notes open; Fund Portfolio Analyzer sends visitors to the subscribe page; investor charter is a PDF; unknown address gives a real 404 page | 15_PublicPages | 5 |
| **Plan Goals, Analyst Corner, Our Plans, Learn menus**: items and navigation | 16_MenusAndLinks | 10 |
| Every menu link has a well-formed address (all 7 menus) | 16_MenusAndLinks | 7 |
| Footer: social links, legal links, calculator links | 16_MenusAndLinks | 7 |
| **Broken-link check**: every moneyworks4me link in header, menus and footer (117 links) returns a working page | 16_MenusAndLinks | 1 |

Run only these with:

```powershell
mvn clean test "-Dcucumber.filter.tags=@public" -Dheadless=true
```

## 3. Site bugs the new tests found

| # | Bug | Where | Caught by |
|---|---|---|---|
| 1 | Footer **"Guides"** link gives **404** (`/blog/tag/guide` redirects to `/investmentshastra/tag/guide`, which does not exist) | Footer → Learn | 16 – broken links |
| 2 | **Malformed link** in the Our Plans menu: "Sapphire Portfolios" has `href="/stock-advisory/sapphire/stock-portfolio?from=menu><span class="` (missing closing quote in the HTML) | Header → Our Plans | 16 – menu addresses |
| 3 | **Company X-Ray page has an empty browser title** (bad for SEO and browser tabs) | `/indianstocks/.../infosys/company-info` | 15 – page has a title |
| 4 | JavaScript error on every page: `Cannot read properties of null (reading 'addEventListener')` | All pages (browser console) | Found manually, not yet asserted |
| 5 | Sensex Index Funds: page heading says 2026 but the browser title still says "…to Invest in **2024**" | `/mutual-funds/category/index-sensex-funds` | Found manually, not yet asserted |
| 6 | Stocks menu item renamed from "Sapphire Portfolio" to "Sapphire Portfolio**s**" (05_StockListPages still passes on 7 Dec, but its item list should be updated to the new name) | Header → Stocks | Found manually |

**Full run 7 Dec 2026:** 266 tests, 42 failed. All 76 new tests passed except the 3 that catch bugs 1–3 above. The 39 old-test failures are in 02, 03, 04, 07, 08, 09, 10 and 12; two test users (`SAPPHIRE_CONC_DIVERS_SUPERSTAR_AMP`, `OMEGA_SUPERSTAR_AMP`) can no longer log in ("Invalid Email or Password"), which causes most of the 02/03/12 failures.

## 4. Still NOT automated

### Public (no login)
| Feature | What to test | Priority |
|---|---|---|
| Stock Screener | Apply filters (market cap, P/E, sector), results change, reset | High |
| Registration form | Field validation (blank, bad email, short password, mobile) **without submitting** | High |
| Forgot password | Email validation, message for an unknown email | High |
| Plans & Subscriptions | Plan cards, prices, Subscribe buttons (stop before payment) | High |
| Talk to Advisor / Request a call back | Popup opens, field validation, no submit | Medium |
| Contact Us, Partner with Us, Complaint status forms | Field validation, no submit | Medium |
| Popular Screens, High Growth Stocks, Business Houses, Company News | Page content: lists, filters, opening an item | Medium |
| Market Pulse | News cards load and open | Medium |
| Company X-Ray / Fund X-Ray | Each section: price chart, DeciZen, financials, peers, NAV, returns | Medium |
| Header search for **funds and ETFs** (only stocks are covered) | Search "Parag Parikh", "Nifty BeES" | Medium |
| Blog (Investment Shastra) | Article opens, categories, search | Low |
| Pre-built fund screens (3-yr rolling returns, hybrid >15%, high-performance equity) | List loads | Low |
| Dashboard (guest) and "Empty your cup" handbook chapters | Chapter navigation | Low |

### Needs login
| Feature | What to test | Priority |
|---|---|---|
| Financial Planning tool (`/financial-planning/dashboard`) | Goal creation and plan output | High |
| My Account / profile / referral (`/my-referral`) | View and edit profile, referral link | Medium |
| Analyst Notes for a subscribed user | Report list and opening a report | Medium |
| Watchlist add/remove | Exists but tagged `@modifies-data`, so it is skipped by default | — |

### Non-functional
| Area | What to test |
|---|---|
| Mobile / responsive | Run key flows at phone width (menus become a hamburger) |
| Cross-browser | Run the suite with `-Dbrowser=edge` and `-Dbrowser=firefox` |
| Console errors | Fail a page check when the browser console shows a JS error (see bug 4) |
| SEO basics | One `<h1>` per page (every page also has a hidden "About MoneyWorks4Me" h1), meta description, current year in titles |
| Performance | Page load time budget for home, stock and fund pages |
| Accessibility | Images have alt text, buttons have names, colour contrast |

## 5. Framework issue to fix

The site replaces browser DOM functions when it detects Selenium. `NativeSelectorListener` restores them before each find, but the site's scripts can replace them again while the page is still loading (the driver uses EAGER page loading). The result is intermittent `InvalidSelectorException` on ordinary `By.id(...)` finds: 15 times in the 1 Dec run and once in the new calculator tests. A retry on `InvalidSelectorException`, or waiting for `document.readyState == 'complete'` after each navigation, should stop it.
