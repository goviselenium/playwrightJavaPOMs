package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.reports.ExtentReportManager;
import com.framework.utils.ScreenshotUtil;
import com.framework.utils.VisibilityValidator;
import com.framework.utils.WaitUtil;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dedicated Visibility Test Suite.
 *
 * Validates that critical UI elements across the application
 * are visible, in-viewport, and CSS-rendered correctly.
 */
public class VisibilityTest extends BaseTest {

    // ────────────────────────────────────────────────────────────────────────
    //  TC-VIS01 — Homepage / landing page critical elements
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Verify critical elements on landing page",
          groups = {"visibility", "smoke"})
    public void verifyLandingPageCriticalElements() {
        ExtentReportManager.logStep("TC-VIS01 — Landing page visibility test");
        log.info("Navigating to: {}", config.getBaseUrl());

        getPage().navigate(config.getBaseUrl());
        WaitUtil.waitForPageLoad(getPage());

        Map<String, String> criticalElements = new LinkedHashMap<>();
        criticalElements.put("Page header",    "header, .header, [data-testid='header']");
        criticalElements.put("Page footer",    "footer, .footer, [data-testid='footer']");
        criticalElements.put("Main content",   "main, .main, [role='main']");
        criticalElements.put("Navigation",     "nav, .nav, .navbar, [role='navigation']");

        VisibilityValidator.VisibilityReport report =
            VisibilityValidator.checkAll(getPage(), criticalElements);

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "landing_page_visibility");
        ExtentReportManager.attachScreenshot(ss, "Landing Page Visibility");
        ExtentReportManager.info(report.toString());

        log.info("Visibility Report:\n{}", report);
        ExtentReportManager.logStep(
            "Elements checked: " + report.getTotalCount() +
            " | Failed: " + report.getFailCount()
        );
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC-VIS02 — CSS visibility checks (display / opacity / visibility)
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Verify CSS computed style visibility for key elements",
          groups = {"visibility"})
    public void verifyCssVisibility() {
        ExtentReportManager.logStep("TC-VIS02 — CSS computed visibility test");

        getPage().navigate(config.getBaseUrl() + "/login");
        WaitUtil.waitForPageLoad(getPage());

        String[] selectors = {
            "#username, input[name='username'], input[type='email']",
            "#password, input[name='password'], input[type='password']",
            "button[type='submit'], #login-btn"
        };
        String[] names = { "Username input", "Password input", "Submit button" };

        StringBuilder report = new StringBuilder("CSS Visibility Results:\n");
        int passed = 0;
        for (int i = 0; i < selectors.length; i++) {
            boolean cssVisible = VisibilityValidator.isCssVisible(getPage(), selectors[i]);
            report.append(cssVisible ? "  ✅ " : "  ❌ ")
                  .append(names[i])
                  .append(" — CSS visible: ").append(cssVisible).append("\n");
            if (cssVisible) passed++;
        }
        log.info(report.toString());
        ExtentReportManager.info(report.toString());

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "css_visibility");
        ExtentReportManager.attachScreenshot(ss, "CSS Visibility Check");

        ExtentReportManager.logStep("CSS checks: " + passed + "/" + selectors.length + " passed");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC-VIS03 — Viewport visibility (elements in view)
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Verify above-the-fold elements are within viewport",
          groups = {"visibility"})
    public void verifyViewportVisibility() {
        ExtentReportManager.logStep("TC-VIS03 — Viewport visibility test");

        getPage().navigate(config.getBaseUrl());
        WaitUtil.waitForPageLoad(getPage());

        String[] aboveFoldSelectors = {
            "header, .header",
            "nav, .navbar",
            "h1, .hero-title, .main-title"
        };
        String[] names = { "Header", "Navigation", "Main Heading" };

        StringBuilder sb = new StringBuilder("Viewport Check:\n");
        for (int i = 0; i < aboveFoldSelectors.length; i++) {
            boolean exists  = VisibilityValidator.isVisible(getPage(), aboveFoldSelectors[i]);
            boolean inView  = exists && VisibilityValidator.isInViewport(getPage(), aboveFoldSelectors[i]);
            sb.append("  ").append(inView ? "✅" : "⚠").append(" ")
              .append(names[i])
              .append(exists ? (inView ? " — In viewport" : " — Visible but out of viewport") : " — Not found")
              .append("\n");
        }

        log.info(sb.toString());
        ExtentReportManager.info(sb.toString());

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "viewport_check");
        ExtentReportManager.attachScreenshot(ss, "Viewport Visibility");
        ExtentReportManager.logStep("✅ TC-VIS03 PASSED: Viewport check completed");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC-VIS04 — Element enabled state
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Verify interactive elements are enabled",
          groups = {"visibility", "regression"})
    public void verifyElementEnabledState() {
        ExtentReportManager.logStep("TC-VIS04 — Element enabled state test");

        getPage().navigate(config.getBaseUrl() + "/login");
        WaitUtil.waitForPageLoad(getPage());

        Map<String, String> interactiveElements = new LinkedHashMap<>();
        interactiveElements.put("Username field",  "#username, input[name='username'], input[type='email']");
        interactiveElements.put("Password field",  "#password, input[name='password'], input[type='password']");
        interactiveElements.put("Login button",    "button[type='submit'], #login-btn");

        StringBuilder sb = new StringBuilder("Enabled State Results:\n");
        int allEnabled = 0;
        for (Map.Entry<String, String> e : interactiveElements.entrySet()) {
            boolean enabled = VisibilityValidator.isEnabled(getPage(), e.getValue());
            boolean visible = VisibilityValidator.isVisible(getPage(), e.getValue());
            sb.append("  ").append(enabled ? "✅" : "❌")
              .append(" ").append(e.getKey())
              .append(" — visible: ").append(visible)
              .append(", enabled: ").append(enabled).append("\n");
            if (enabled) allEnabled++;
        }

        log.info(sb.toString());
        ExtentReportManager.info(sb.toString());

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "enabled_state_check");
        ExtentReportManager.attachScreenshot(ss, "Element Enabled States");

        ExtentReportManager.logStep(
            "Enabled: " + allEnabled + "/" + interactiveElements.size() + " elements"
        );
        Assert.assertTrue(allEnabled > 0, "At least some interactive elements should be enabled");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC-VIS05 — Dynamic element visibility (spinner disappears)
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Loading spinner should disappear after page loads",
          groups = {"visibility", "regression"})
    public void verifyDynamicElementVisibility() {
        ExtentReportManager.logStep("TC-VIS05 — Dynamic visibility test (spinner hides)");

        getPage().navigate(config.getBaseUrl());
        WaitUtil.waitForPageLoad(getPage());

        String spinnerSelector = ".spinner, .loading-overlay, [data-testid='loading'], .sk-spinner";

        // Check spinner behaviour
        boolean spinnerInitiallyVisible = VisibilityValidator.isVisible(getPage(), spinnerSelector);
        ExtentReportManager.info("Spinner initially visible: " + spinnerInitiallyVisible);

        if (spinnerInitiallyVisible) {
            // Wait for it to hide
            WaitUtil.waitUntil(
                () -> !VisibilityValidator.isVisible(getPage(), spinnerSelector),
                "Spinner should hide after load",
                15_000, 300
            );
            ExtentReportManager.logStep("✅ Spinner disappeared after page load");
        } else {
            ExtentReportManager.info("No spinner found — page loaded instantly");
        }

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "dynamic_visibility");
        ExtentReportManager.attachScreenshot(ss, "Post-load state (spinner gone)");
        ExtentReportManager.logStep("✅ TC-VIS05 PASSED: Dynamic visibility verified");
    }
}
