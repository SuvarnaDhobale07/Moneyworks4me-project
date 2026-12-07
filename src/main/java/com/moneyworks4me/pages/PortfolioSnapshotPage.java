package com.moneyworks4me.pages;

import com.moneyworks4me.utils.ConfigReader;
import com.moneyworks4me.utils.NumberUtils;
import com.moneyworks4me.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Portfolio -> My Portfolio -> Snapshot (/portfolio-management/portfolio/snapshot).
 *
 * Asset cards (ids) and the section each one shows:
 *   allstocktab  Total Portfolio        -> #totalportfolio
 *   stocktab     Stocks Portfolio       -> #stocks   (group by #sector-tab / #marketcap-tab / #company-tab)
 *   mutualfund   Mutual Fund Portfolio  -> #equityMF
 *   liquidtab    Debt & Cash            -> #debt-company-list-div-id
 *   goldtab      Gold & Commodities     -> #gold-company-list-div-id
 */
public class PortfolioSnapshotPage extends BasePage {

    public static final Map<String, String> CARD_SECTION = Map.of(
            "allstocktab", "totalportfolio",
            "stocktab", "stocks",
            "mutualfund", "equityMF",
            "liquidtab", "debt-company-list-div-id",
            "goldtab", "gold-company-list-div-id");

    private final By portfolioDropdown = By.id("boughtlist");
    private final By pageTitleLabel    = By.id("portfolio_name");
    private final By subTabs           = By.cssSelector("ul.desk-nav a.nav-link");
    private final By activeSubTab      = By.cssSelector("ul.desk-nav a.nav-link.active");
    private final By xirr              = By.xpath("//*[starts-with(normalize-space(),'XIRR') and string-length(normalize-space())<80]");
    private final By showAll           = By.xpath("//a[normalize-space()='Show All'] | //button[normalize-space()='Show All']");
    private final By hideAll           = By.xpath("//a[normalize-space()='Hide All'] | //button[normalize-space()='Hide All']");
    private final By exportHoldings    = By.id("export-holdings");
    private final By expectedDividend  = By.xpath("//a[contains(normalize-space(),'Expected Dividend')]");
    private final By verdictLink       = By.xpath("//a[normalize-space()='Portfolio Verdict' and not(ancestor::nav)]");
    private final By autoImport        = By.id("camsaaButton");
    private final By addTransactions   = By.xpath("//button[normalize-space()='Add Transactions']");
    private final By uploadTransactions= By.xpath("//*[self::a or self::button][starts-with(normalize-space(),'Upload Transactions')]");

    public PortfolioSnapshotPage(WebDriver driver) {
        super(driver);
    }

    public PortfolioSnapshotPage open() {
        driver.get(ConfigReader.get("baseUrl") + "/portfolio-management/portfolio/snapshot");
        return waitForPage();
    }

    public PortfolioSnapshotPage waitForPage() {
        WaitUtils.urlContains(driver, "/portfolio-management/portfolio/");
        WaitUtils.visible(driver, portfolioDropdown);
        return this;
    }

    public String getPageTitle() {
        return getText(pageTitleLabel);
    }

    // ================= Portfolio <select> dropdown =================
    public List<String> getPortfolioOptions() {
        return getOptions(portfolioDropdown);
    }

    public String getSelectedPortfolio() {
        return getSelectedText(portfolioDropdown);
    }

    /** Changing the dropdown reloads the snapshot for that portfolio. */
    public void selectPortfolio(String visibleText) {
        selectByVisibleText(portfolioDropdown, visibleText);
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> getSelectedPortfolio().equals(visibleText) && isPresent(By.id("allstocktab")));
    }

    // ================= Asset cards =================
    public boolean isAssetCardDisplayed(String cardId) {
        return isDisplayed(By.id(cardId));
    }

    /** Whole card text, e.g. "TOTAL PORTFOLIO ₹ 4.49 Cr -1.1 Lac (-0.24%)" */
    public String getAssetCardText(String cardId) {
        return WaitUtils.visible(driver, By.id(cardId)).getText().replaceAll("\\s+", " ").trim();
    }

    /** Card value in rupees: "₹ 4.49 Cr" -> 44900000. Returns -1 when the card shows no value. */
    public double getAssetCardValue(String cardId) {
        String text = getAssetCardText(cardId);
        int rupee = text.indexOf('₹');
        if (rupee < 0) return -1;
        String afterRupee = text.substring(rupee + 1).trim();
        // value is the first token group, e.g. "4.49 Cr" / "5.59 Lac" / "90.63 K"
        String[] parts = afterRupee.split("\\s+");
        String value = parts.length > 1 && parts[1].matches("(?i)cr|crore|crores|lac|lacs|lakh|lakhs|l|k") ? parts[0] + " " + parts[1] : parts[0];
        return NumberUtils.parseAmount(value.replaceAll("(?i)lacs?", "Lakh"));
    }

    public void clickAssetCard(String cardId) {
        click(By.id(cardId));
        String section = CARD_SECTION.get(cardId);
        if (section != null) {
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> isSectionVisible(section));
        }
    }

    public boolean isAssetCardActive(String cardId) {
        return driver.findElement(By.id(cardId)).getAttribute("class").contains("active");
    }

    public boolean isSectionVisible(String sectionId) {
        List<WebElement> l = driver.findElements(By.id(sectionId));
        return !l.isEmpty() && l.get(0).isDisplayed();
    }

    // ================= Holdings tables inside the active section =================
    /** Header cells of the first visible table in the section that has a header row. */
    public List<String> getSectionColumns(String sectionId) {
        WebElement section = driver.findElement(By.id(sectionId));
        return section.findElements(By.xpath(".//table[thead/tr/th]")).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .map(t -> t.findElements(By.xpath("./thead/tr/th")).stream()
                        .map(th -> th.getText().replaceAll("\\s+", " ").trim())
                        .filter(s -> !s.isEmpty()).toList())
                .orElse(List.of());
    }

    /**
     * Summary rows of a section (Total: Stocks/Debt/Gold & Commodity/Others; Stocks: one per sector/market cap/company).
     * They are the clickable "accordion-toggle" tables.
     */
    public List<WebElement> getGroupRows(String sectionId) {
        return driver.findElement(By.id(sectionId))
                .findElements(By.xpath(".//table[contains(@class,'accordion-toggle')]//tr"))
                .stream().filter(WebElement::isDisplayed).toList();
    }

    /** Text of the name cell in each group row (first non-empty cell). */
    public List<String> getGroupNames(String sectionId) {
        return getGroupRows(sectionId).stream()
                .map(r -> r.findElements(By.tagName("td")).stream()
                        .map(td -> td.getText().trim()).filter(s -> !s.isEmpty()).findFirst().orElse(""))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Sum of the first "%" cell in each group row = allocation share. Should be about 100. */
    public double sumGroupAllocation(String sectionId) {
        double sum = 0;
        for (WebElement row : getGroupRows(sectionId)) {
            for (WebElement td : row.findElements(By.tagName("td"))) {
                String t = td.getText().trim();
                if (t.endsWith("%")) {
                    sum += NumberUtils.parseAmount(t);
                    break;
                }
            }
        }
        return sum;
    }

    /** Plain data rows (MF / Debt / Gold lists): visible rows with at least 5 cells. */
    public List<WebElement> getHoldingRows(String sectionId) {
        return driver.findElement(By.id(sectionId)).findElements(By.xpath(".//table//tbody/tr[count(td)>=5]"))
                .stream().filter(WebElement::isDisplayed).toList();
    }

    /** Sum of the "Allocation(%)" column for plain data rows (MF / Debt / Gold). */
    public double sumHoldingAllocation(String sectionId) {
        List<String> cols = getSectionColumns(sectionId);
        int idx = -1;
        for (int i = 0; i < cols.size(); i++) {
            if (cols.get(i).startsWith("Allocation")) { idx = i; break; }
        }
        if (idx < 0) return -1;
        double sum = 0;
        for (WebElement row : getHoldingRows(sectionId)) {
            List<WebElement> tds = row.findElements(By.tagName("td"));
            if (tds.size() == cols.size()) sum += NumberUtils.parseAmount(tds.get(idx).getText());
        }
        return sum;
    }

    /** Clicks the first group row and returns true if its detail (".accordion-content") opened. */
    public boolean expandFirstGroup(String sectionId) {
        List<WebElement> rows = getGroupRows(sectionId);
        if (rows.isEmpty()) return false;
        WebElement table = rows.get(0).findElement(By.xpath("./ancestor::table[1]"));
        WebElement content = table.findElement(By.xpath("./following-sibling::*[1]"));
        scrollTo(rows.get(0));
        jsClick(rows.get(0));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> content.isDisplayed());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ================= Row readers for calculations =================
    /**
     * Summary rows of a Stocks view (paneId = sector / marketcap) as column -> text maps.
     * Columns come from the Stocks header: # | Sector | DeciZen | Allocation(%) | Quantity | Avg. Buy Price | CMP |
     * Invested Value | Market Value | Total Return.  Key "Name" = the group name.
     */
    public List<Map<String, String>> getStockGroupRows(String paneId) {
        List<String> cols = getSectionColumns("stocks");
        List<Map<String, String>> out = new java.util.ArrayList<>();
        for (WebElement row : driver.findElement(By.id(paneId))
                .findElements(By.xpath(".//table[contains(@class,'accordion-toggle')]//tr"))) {
            if (!row.isDisplayed()) continue;
            out.add(rowToMap(cols, row.findElements(By.tagName("td"))));
        }
        return out;
    }

    /** Company rows of the Stocks "Company" view (rows with a full set of cells). */
    public List<Map<String, String>> getStockCompanyRows() {
        List<String> cols = getSectionColumns("stocks");
        List<Map<String, String>> out = new java.util.ArrayList<>();
        for (WebElement row : driver.findElement(By.id("company")).findElements(By.tagName("tr"))) {
            List<WebElement> tds = row.findElements(By.tagName("td"));
            if (tds.size() >= cols.size() - 1 && row.isDisplayed()) out.add(rowToMap(cols, tds));
        }
        return out;
    }

    /** Fund rows of the Mutual Fund Portfolio table: # | Fund Name | DeciZen | Allocation(%) | Units | Avg. Buy NAV | Current NAV | Invested Value | Market Value | Overall Gain */
    public List<Map<String, String>> getMutualFundRows() {
        List<String> cols = getSectionColumns("equityMF");
        WebElement table = driver.findElement(By.id("equityMF")).findElements(By.xpath(".//table[thead/tr/th]")).stream()
                .filter(WebElement::isDisplayed).findFirst().orElseThrow();
        List<Map<String, String>> out = new java.util.ArrayList<>();
        for (WebElement row : table.findElements(By.xpath("./tbody/tr"))) {
            List<WebElement> tds = row.findElements(By.tagName("td"));
            if (tds.size() >= cols.size() - 1 && row.isDisplayed()) out.add(rowToMap(cols, tds));
        }
        return out;
    }

    /** DeciZen badges (e.g. "P", "Q") shown in a fund row. */
    public int countDeciZenBadges(int fundRowIndex) {
        WebElement table = driver.findElement(By.id("equityMF")).findElements(By.xpath(".//table[thead/tr/th]")).stream()
                .filter(WebElement::isDisplayed).findFirst().orElseThrow();
        WebElement row = table.findElements(By.xpath("./tbody/tr")).get(fundRowIndex);
        return row.findElements(By.xpath("./td[3]//*[self::span or self::a][string-length(normalize-space())=1]")).size();
    }

    private Map<String, String> rowToMap(List<String> cols, List<WebElement> tds) {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        for (int i = 0; i < cols.size() && i < tds.size(); i++) {
            m.put(cols.get(i), tds.get(i).getAttribute("textContent").replaceAll("\\s+", " ").trim());
        }
        if (tds.size() > 1) m.put("Name", tds.get(1).getAttribute("textContent").replaceAll("\\s+", " ").trim());
        return m;
    }

    /**
     * "Stock Liquid Amount : 3,29,06,178 (74.14%)" / "MF Liquid Amount : 6,154 (1.10%)" -> {amount, percent};
     * null if not shown. label = "Stock" or "MF".
     */
    public double[] getLiquidAmount(String label) {
        List<WebElement> l = driver.findElements(By.xpath("//*[starts-with(normalize-space(),'" + label + " Liquid Amount')]"));
        for (WebElement e : l) {
            if (!e.isDisplayed()) continue;
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("Liquid Amount\\s*:\\s*([\\d,]+(?:\\.\\d+)?)\\s*\\(\\s*([\\d.]+)%")
                    .matcher(e.getText().replaceAll("\\s+", " "));
            if (m.find()) {
                return new double[]{Double.parseDouble(m.group(1).replace(",", "")), Double.parseDouble(m.group(2))};
            }
        }
        return null;
    }

    // ================= Holding of one company (Stocks Portfolio -> Company view) =================
    /**
     * Returns the Company-view row values of a company keyed by column name, e.g. {"Quantity" -> "80",
     * "Avg. Buy Price" -> "17.8", "Invested Value" -> "1,422"}. Empty map if the company is not held.
     * Column headers come from the Stocks table header (# | Sector | DeciZen | Allocation(%) | Quantity | ...);
     * in Company view the "Sector" column holds the company name.
     */
    public Map<String, String> getCompanyHolding(String companyStartsWith) {
        clickAssetCard("stocktab");
        groupStocksBy("company-tab");
        List<String> cols = getSectionColumns("stocks");
        WebElement pane = driver.findElement(By.id("company"));
        for (WebElement row : pane.findElements(By.tagName("tr"))) {
            List<WebElement> tds = row.findElements(By.tagName("td"));
            if (tds.size() < cols.size() - 1) continue;
            String name = tds.size() > 1 ? tds.get(1).getAttribute("textContent").replaceAll("\\s+", " ").trim() : "";
            if (!name.toLowerCase().startsWith(companyStartsWith.toLowerCase())) continue;
            Map<String, String> values = new java.util.LinkedHashMap<>();
            for (int i = 0; i < cols.size() && i < tds.size(); i++) {
                values.put(cols.get(i), tds.get(i).getAttribute("textContent").replaceAll("\\s+", " ").trim());
            }
            values.put("Company", name);
            return values;
        }
        return Map.of();
    }

    // ================= Stocks: group by Sector / Market Cap / Company =================
    public void groupStocksBy(String tabId) {        // sector-tab / marketcap-tab / company-tab
        click(By.id(tabId));
        String pane = tabId.replace("-tab", "");
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> isSectionVisible(pane));
    }

    public boolean isStockGroupActive(String tabId) {
        return driver.findElement(By.id(tabId)).getAttribute("class").contains("active");
    }

    // ================= Show All / Hide All =================
    public int countOpenDetails(String sectionId) {
        return (int) driver.findElement(By.id(sectionId))
                .findElements(By.cssSelector(".accordion-content, .collapse"))
                .stream().filter(WebElement::isDisplayed).count();
    }

    public void clickShowAll() {
        driver.findElements(showAll).stream().filter(WebElement::isDisplayed).findFirst().ifPresent(this::jsClick);
        pause(1500);
    }

    public void clickHideAll() {
        driver.findElements(hideAll).stream().filter(WebElement::isDisplayed).findFirst().ifPresent(this::jsClick);
        pause(1500);
    }

    // ================= Header area =================
    public String getXirrText() {
        return driver.findElements(xirr).stream().filter(WebElement::isDisplayed)
                .map(e -> e.getText().replaceAll("\\s+", " ").trim()).findFirst().orElse("");
    }

    public boolean isToolbarItemPresent(String name) {
        By by = switch (name) {
            case "Export Holdings" -> exportHoldings;
            case "Expected Dividend" -> expectedDividend;
            case "Portfolio Verdict" -> verdictLink;
            case "Auto Import" -> autoImport;
            case "Add Transactions" -> addTransactions;
            case "Upload Transactions" -> uploadTransactions;
            default -> throw new IllegalArgumentException("Unknown toolbar item " + name);
        };
        return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed);
    }

    public void clickPortfolioVerdictLink() {
        WebElement link = driver.findElements(verdictLink).stream().filter(WebElement::isDisplayed).findFirst()
                .orElseThrow(() -> new IllegalStateException("Portfolio Verdict link not visible"));
        jsClick(link);
    }

    // ================= Sub tabs =================
    public List<String> getSubTabNames() {
        return driver.findElements(subTabs).stream().map(a -> a.getText().trim()).toList();
    }

    public void openSubTab(String name) {
        WebElement tab = driver.findElements(subTabs).stream()
                .filter(a -> a.getText().trim().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Sub-tab '" + name + "' not found: " + getSubTabNames()));
        tab.click();
    }

    public String getActiveSubTab() {
        List<WebElement> l = driver.findElements(activeSubTab);
        return l.isEmpty() ? "" : l.get(0).getText().trim();
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
