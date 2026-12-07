package com.moneyworks4me.base;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.Method;

/**
 * When the browser is driven by Selenium, some MoneyWorks4Me pages (stock pages, /best-index/ lists, calculators)
 * replace document.querySelector / querySelectorAll / getElementById / getElementsByClassName /
 * getElementsByTagName with wrapper functions. ChromeDriver's own scripts rely on those, so finds fail with
 * "InvalidSelectorException" and isDisplayed()/getText() fail with "Cannot read properties of undefined (reading 'call')".
 *
 * The browser's real functions are still on Document.prototype, so before every find and every element call
 * this listener removes any such replacement from the document object.
 */
public class NativeSelectorListener implements WebDriverListener {

    private static final String RESTORE_NATIVE_DOM =
            // 1) String.prototype.toLowerCase / toUpperCase and HTMLElement.prototype.focus are replaced on the
            //    prototype itself, so take clean copies from a hidden about:blank iframe (cached per page).
            "try {"
          + "  var N = window.__mw4mNative;"
          + "  if (!N) {"
          + "    var f = document.createElement('iframe');"
          + "    f.style.display = 'none'; f.setAttribute('aria-hidden', 'true');"
          + "    document.documentElement.appendChild(f);"
          + "    var w = f.contentWindow;"
          + "    N = window.__mw4mNative = {"
          + "      toLowerCase: w.String.prototype.toLowerCase,"
          + "      toUpperCase: w.String.prototype.toUpperCase,"
          + "      focus: w.HTMLElement.prototype.focus"
          + "    };"
          + "  }"
          + "  if (String.prototype.toLowerCase !== N.toLowerCase) String.prototype.toLowerCase = N.toLowerCase;"
          + "  if (String.prototype.toUpperCase !== N.toUpperCase) String.prototype.toUpperCase = N.toUpperCase;"
          + "  if (HTMLElement.prototype.focus !== N.focus) HTMLElement.prototype.focus = N.focus;"
          + "} catch (e) {}"
            // 2) document.querySelector(All) / getElementById / getElementsBy* are replaced on the document object;
            //    the real ones are still on Document.prototype, so just remove the replacements.
          + "try {"
          + "  Object.getOwnPropertyNames(document).forEach(function (name) {"
          + "    var nativeFn = Document.prototype[name];"
          + "    if (typeof nativeFn === 'function' && document[name] !== nativeFn) {"
          + "      try { delete document[name]; } catch (e) {}"
          + "      if (document[name] !== nativeFn) {"
          + "        try { Object.defineProperty(document, name, { value: nativeFn, configurable: true, writable: true }); } catch (e) {}"
          + "      }"
          + "    }"
          + "  });"
          + "} catch (e) {}";

    @Override
    public void beforeFindElement(WebDriver driver, By locator) {
        restore(driver);
    }

    @Override
    public void beforeFindElements(WebDriver driver, By locator) {
        restore(driver);
    }

    /** Runs before isDisplayed(), getText(), click(), sendKeys(), findElement() on an element, etc. */
    @Override
    public void beforeAnyWebElementCall(WebElement element, Method method, Object[] args) {
        if (element instanceof WrapsDriver wraps) {
            restore(wraps.getWrappedDriver());
        }
    }

    private void restore(WebDriver driver) {
        try {
            ((JavascriptExecutor) driver).executeScript(RESTORE_NATIVE_DOM);
        } catch (Exception ignored) {
            // page may be mid-navigation; the real call will report any genuine problem
        }
    }
}
