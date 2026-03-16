package com.framework.base;

import com.framework.config.ConfigManager;
import com.framework.utils.ScreenshotUtil;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Base class for all Page Objects.
 *
 * Provides:
 *  - Smart wait wrappers (waitForVisible, waitForClickable, waitForHidden)
 *  - Safe action methods with logging
 *  - Visibility assertions
 *  - Screenshot on demand
 */
public abstract class BasePage {

    protected final Logger     log  = LoggerFactory.getLogger(getClass());
    protected final Page       page = PlaywrightManager.getPage();
    protected final int        timeout;

    protected BasePage() {
        this.timeout = ConfigManager.get().getDefaultTimeout();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Navigation
    // ════════════════════════════════════════════════════════════════════════

    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        page.navigate(url);
        waitForPageLoad();
    }

    public void waitForPageLoad() {
        log.debug("Waiting for page LOAD state");
        page.waitForLoadState(LoadState.LOAD);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        log.debug("Page fully loaded: {}", page.url());
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Wait Strategies
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Waits until the element is VISIBLE on the page.
     */
    public Locator waitForVisible(String selector) {
        log.debug("WaitForVisible → {}", selector);
        Locator locator = page.locator(selector);
        locator.waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.VISIBLE)
            .setTimeout(timeout));
        return locator;
    }

    public Locator waitForVisible(String selector, int customTimeout) {
        log.debug("WaitForVisible [{}ms] → {}", customTimeout, selector);
        Locator locator = page.locator(selector);
        locator.waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.VISIBLE)
            .setTimeout(customTimeout));
        return locator;
    }

    /**
     * Waits until the element is HIDDEN or detached.
     */
    public void waitForHidden(String selector) {
        log.debug("WaitForHidden → {}", selector);
        page.locator(selector).waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.HIDDEN)
            .setTimeout(timeout));
    }

    /**
     * Waits until the element is ATTACHED to DOM.
     */
    public Locator waitForAttached(String selector) {
        log.debug("WaitForAttached → {}", selector);
        Locator locator = page.locator(selector);
        locator.waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.ATTACHED)
            .setTimeout(timeout));
        return locator;
    }

    /**
     * Waits for a network request matching a URL pattern.
     */
    public void waitForNetworkIdle() {
        log.debug("Waiting for network idle");
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Actions
    // ════════════════════════════════════════════════════════════════════════

    public void click(String selector) {
        log.info("Clicking element: {}", selector);
        waitForVisible(selector).click();
    }

    public void clickWithForce(String selector) {
        log.info("Force-clicking element: {}", selector);
        page.locator(selector).click(new Locator.ClickOptions().setForce(true));
    }

    public void type(String selector, String text) {
        log.info("Typing '{}' into: {}", text, selector);
        Locator el = waitForVisible(selector);
        el.clear();
        el.fill(text);
    }

    public void selectDropdown(String selector, String value) {
        log.info("Selecting '{}' in dropdown: {}", value, selector);
        waitForVisible(selector).selectOption(value);
    }

    public void pressKey(String selector, String key) {
        log.info("Pressing key '{}' on: {}", key, selector);
        waitForVisible(selector).press(key);
    }

    public void scrollIntoView(String selector) {
        log.debug("Scrolling into view: {}", selector);
        page.locator(selector).scrollIntoViewIfNeeded();
    }

    public void hover(String selector) {
        log.debug("Hovering over: {}", selector);
        waitForVisible(selector).hover();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Getters
    // ════════════════════════════════════════════════════════════════════════

    public String getText(String selector) {
        String text = waitForVisible(selector).textContent();
        log.debug("getText({}) → '{}'", selector, text);
        return text != null ? text.trim() : "";
    }

    public String getAttribute(String selector, String attribute) {
        String val = waitForVisible(selector).getAttribute(attribute);
        log.debug("getAttribute({}, {}) → '{}'", selector, attribute, val);
        return val;
    }

    public String getInputValue(String selector) {
        return waitForVisible(selector).inputValue();
    }

    public String getCurrentUrl() {
        return page.url();
    }

    public String getTitle() {
        return page.title();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Visibility Checks
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Returns true if element is visible right now (no wait).
     */
    public boolean isVisible(String selector) {
        boolean visible = page.locator(selector).isVisible();
        log.debug("isVisible({}) → {}", selector, visible);
        return visible;
    }

    /**
     * Asserts element is visible; throws if not.
     */
    public void assertVisible(String selector, String elementDescription) {
        log.info("Asserting visibility of '{}' ({})", elementDescription, selector);
        try {
            waitForVisible(selector);
            log.info("✅ Element VISIBLE: {}", elementDescription);
        } catch (Exception e) {
            String msg = "❌ Element NOT VISIBLE: " + elementDescription + " | Selector: " + selector;
            log.error(msg);
            ScreenshotUtil.takeScreenshot(page, "visibility_fail_" + elementDescription.replaceAll("\\s+", "_"));
            throw new AssertionError(msg, e);
        }
    }

    /**
     * Asserts element is NOT visible; throws if it is.
     */
    public void assertNotVisible(String selector, String elementDescription) {
        log.info("Asserting NOT visible: '{}' ({})", elementDescription, selector);
        if (isVisible(selector)) {
            String msg = "❌ Element SHOULD NOT be visible: " + elementDescription;
            log.error(msg);
            throw new AssertionError(msg);
        }
        log.info("✅ Element correctly not visible: {}", elementDescription);
    }

    /**
     * Returns all matching visible elements.
     */
    public List<Locator> getAllVisible(String selector) {
        return page.locator(selector).all()
            .stream()
            .filter(Locator::isVisible)
            .toList();
    }

    public int countVisible(String selector) {
        return (int) page.locator(selector).all()
            .stream()
            .filter(Locator::isVisible)
            .count();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Screenshot
    // ════════════════════════════════════════════════════════════════════════

    public byte[] captureScreenshot(String name) {
        return ScreenshotUtil.takeScreenshot(page, name);
    }
}
