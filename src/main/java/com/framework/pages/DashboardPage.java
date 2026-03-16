package com.framework.pages;

import com.framework.base.BasePage;
import com.framework.reports.ExtentReportManager;
import com.framework.utils.VisibilityValidator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Page Object for the Dashboard page (post-login landing page).
 */
public class DashboardPage extends BasePage {

    // ── Selectors ─────────────────────────────────────────────────────────────
    private static final String NAV_MENU          = "nav, .navbar, .sidebar, [data-testid='nav']";
    private static final String USER_AVATAR        = ".user-avatar, .profile-icon, [data-testid='user-avatar']";
    private static final String WELCOME_MESSAGE    = ".welcome, h1, [data-testid='welcome']";
    private static final String LOGOUT_LINK        = "a:has-text('Logout'), a:has-text('Sign out'), button:has-text('Logout')";
    private static final String DASHBOARD_HEADER   = ".dashboard-header, header, [data-testid='dashboard-header']";
    private static final String MAIN_CONTENT       = "main, .main-content, [data-testid='main-content']";
    private static final String LOADING_SPINNER    = ".spinner, .loading, [data-testid='loading']";
    private static final String NOTIFICATION_BELL  = ".notification, [data-testid='notification-bell']";
    private static final String SEARCH_BAR         = "input[type='search'], .search-input, [data-testid='search']";

    // ── Loaded Check ──────────────────────────────────────────────────────────

    public DashboardPage waitForLoad() {
        log.info("Waiting for dashboard to fully load");
        waitForHidden(LOADING_SPINNER);
        waitForVisible(MAIN_CONTENT);
        waitForPageLoad();
        ExtentReportManager.logStep("Dashboard loaded successfully");
        return this;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public LoginPage logout() {
        ExtentReportManager.logStep("Logging out");
        log.info("Clicking logout");
        click(LOGOUT_LINK);
        waitForPageLoad();
        return new LoginPage();
    }

    public DashboardPage search(String query) {
        ExtentReportManager.logStep("Searching for: " + query);
        type(SEARCH_BAR, query);
        pressKey(SEARCH_BAR, "Enter");
        waitForNetworkIdle();
        return this;
    }

    // ── Visibility Assertions ─────────────────────────────────────────────────

    /**
     * Comprehensive dashboard element visibility check.
     * Reports pass/fail per element in Extent Report.
     */
    public DashboardPage assertDashboardElementsVisible() {
        log.info("Running dashboard visibility assertions");
        ExtentReportManager.logStep("Verifying dashboard element visibility");

        Map<String, String> required = new LinkedHashMap<>();
        required.put("Navigation menu",    NAV_MENU);
        required.put("Dashboard header",   DASHBOARD_HEADER);
        required.put("Main content area",  MAIN_CONTENT);
        required.put("Logout link",        LOGOUT_LINK);

        VisibilityValidator.VisibilityReport report =
            VisibilityValidator.checkAll(getPage(), required);
        ExtentReportManager.info(report.toString());

        if (!report.allPassed()) {
            byte[] ss = captureScreenshot("dashboard_visibility_fail");
            ExtentReportManager.attachScreenshot(ss, "Dashboard Visibility Failures");
            throw new AssertionError("Dashboard visibility FAILED:\n" + report.failureSummary());
        }

        ExtentReportManager.logStep("✅ All dashboard elements visible");
        return this;
    }

    /**
     * Optional elements — logs warnings but does NOT throw.
     */
    public DashboardPage assertOptionalElementsVisible() {
        ExtentReportManager.logStep("Checking optional dashboard elements");

        Map<String, String> optional = new LinkedHashMap<>();
        optional.put("User avatar",         USER_AVATAR);
        optional.put("Notification bell",   NOTIFICATION_BELL);
        optional.put("Search bar",          SEARCH_BAR);

        VisibilityValidator.VisibilityReport report =
            VisibilityValidator.checkAll(getPage(), optional);

        ExtentReportManager.info("Optional elements: " + report);
        if (!report.allPassed()) {
            ExtentReportManager.warning(
                report.getFailCount() + " optional elements not found:\n" + report.failureSummary()
            );
        }
        return this;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getWelcomeMessage() {
        return isVisible(WELCOME_MESSAGE) ? getText(WELCOME_MESSAGE) : "";
    }

    public boolean isUserLoggedIn() {
        return isVisible(NAV_MENU) || isVisible(USER_AVATAR);
    }

    public boolean isSearchBarVisible() {
        return isVisible(SEARCH_BAR);
    }
}
