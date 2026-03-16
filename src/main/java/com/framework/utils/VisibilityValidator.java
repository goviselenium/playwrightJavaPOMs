package com.framework.utils;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dedicated visibility testing utility.
 *
 * Supports:
 *  - Single element assertions
 *  - Bulk element checks with pass/fail summary
 *  - Viewport-relative checks (element is in view)
 *  - Computed-style checks (display, visibility, opacity)
 */
public class VisibilityValidator {

    private static final Logger log = LoggerFactory.getLogger(VisibilityValidator.class);

    // ── Single element checks ────────────────────────────────────────────────

    public static boolean isVisible(Page page, String selector) {
        try {
            Locator loc = page.locator(selector);
            boolean visible = loc.isVisible();
            log.debug("isVisible({}) = {}", selector, visible);
            return visible;
        } catch (Exception e) {
            log.debug("isVisible({}) threw: {}", selector, e.getMessage());
            return false;
        }
    }

    public static boolean isEnabled(Page page, String selector) {
        try { return page.locator(selector).isEnabled(); }
        catch (Exception e) { return false; }
    }

    public static boolean isChecked(Page page, String selector) {
        try { return page.locator(selector).isChecked(); }
        catch (Exception e) { return false; }
    }

    /**
     * Checks if the element is scrolled into the viewport.
     */
    public static boolean isInViewport(Page page, String selector) {
        try {
            return (Boolean) page.evaluate(
                "el => { const r = el.getBoundingClientRect();"
                + "return r.top >= 0 && r.left >= 0"
                + "  && r.bottom <= (window.innerHeight || document.documentElement.clientHeight)"
                + "  && r.right  <= (window.innerWidth  || document.documentElement.clientWidth); }",
                page.locator(selector).elementHandle()
            );
        } catch (Exception e) {
            log.warn("isInViewport({}) failed: {}", selector, e.getMessage());
            return false;
        }
    }

    /**
     * Checks CSS display/visibility/opacity via computed style.
     */
    public static boolean isCssVisible(Page page, String selector) {
        try {
            String result = (String) page.evaluate(
                "el => {"
                + "  const s = window.getComputedStyle(el);"
                + "  return s.display + '|' + s.visibility + '|' + s.opacity;"
                + "}",
                page.locator(selector).elementHandle()
            );
            log.debug("CSS visibility for '{}': {}", selector, result);
            if (result == null) return false;
            String[] parts = result.split("\\|");
            return !parts[0].equals("none")
                && !parts[1].equals("hidden")
                && !parts[2].equals("0");
        } catch (Exception e) {
            log.warn("isCssVisible({}) error: {}", selector, e.getMessage());
            return false;
        }
    }

    // ── Bulk checks ──────────────────────────────────────────────────────────

    /**
     * Checks a map of { description -> selector } and returns a report.
     * Does NOT throw — returns VisibilityReport for test assertions.
     */
    public static VisibilityReport checkAll(Page page, Map<String, String> elements) {
        VisibilityReport report = new VisibilityReport();
        elements.forEach((desc, selector) -> {
            boolean visible = isVisible(page, selector);
            report.add(desc, selector, visible);
            if (visible) log.info("  ✅ VISIBLE   : {}", desc);
            else         log.warn("  ❌ NOT FOUND : {} [{}]", desc, selector);
        });
        return report;
    }

    /**
     * Asserts ALL elements in the map are visible. Throws AssertionError if any are not.
     */
    public static void assertAllVisible(Page page, Map<String, String> elements) {
        VisibilityReport report = checkAll(page, elements);
        if (!report.allPassed()) {
            throw new AssertionError("Visibility check FAILED for:\n" + report.failureSummary());
        }
        log.info("✅ All {} visibility checks passed", elements.size());
    }

    // ── Wait-then-assert ─────────────────────────────────────────────────────

    public static void waitAndAssertVisible(Page page, String selector, String desc, int timeoutMs) {
        log.info("WaitAndAssert visible: {} ({})", desc, selector);
        try {
            page.locator(selector).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeoutMs));
            log.info("✅ Visible after wait: {}", desc);
        } catch (Exception e) {
            String msg = "❌ NOT visible after " + timeoutMs + "ms: " + desc + " [" + selector + "]";
            log.error(msg);
            throw new AssertionError(msg, e);
        }
    }

    // ── Inner result class ───────────────────────────────────────────────────

    public static class VisibilityReport {
        private final List<String[]> results = new ArrayList<>();
        private int failCount = 0;

        void add(String desc, String selector, boolean passed) {
            results.add(new String[]{desc, selector, passed ? "PASS" : "FAIL"});
            if (!passed) failCount++;
        }

        public boolean allPassed()   { return failCount == 0; }
        public int     getFailCount() { return failCount; }
        public int     getTotalCount(){ return results.size(); }

        public String failureSummary() {
            StringBuilder sb = new StringBuilder();
            for (String[] r : results) {
                if ("FAIL".equals(r[2])) {
                    sb.append("  ❌ ").append(r[0]).append(" → ").append(r[1]).append("\n");
                }
            }
            return sb.toString();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("Visibility Report:\n");
            for (String[] r : results) {
                sb.append("  [").append(r[2]).append("] ").append(r[0]).append(" → ").append(r[1]).append("\n");
            }
            sb.append("Result: ").append(getTotalCount() - failCount).append("/").append(getTotalCount()).append(" passed");
            return sb.toString();
        }
    }
}
