package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.DashboardPage;
import com.framework.pages.LoginPage;
import com.framework.reports.ExtentReportManager;
import com.framework.utils.ScreenshotUtil;
import com.framework.utils.VisibilityValidator;
import com.framework.utils.WaitUtil;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Login test suite.
 *
 * Covers:
 *  - Successful login
 *  - Invalid credentials
 *  - Login page visibility checks
 *  - Post-login dashboard validation
 *  - Session / logout flow
 */
public class LoginTest extends BaseTest {

    // ────────────────────────────────────────────────────────────────────────
    //  TC01 — Login page element visibility
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Verify all login page elements are visible",
          groups = {"smoke", "visibility"})
    public void verifyLoginPageVisibility() {
        ExtentReportManager.logStep("TC01 — Login page visibility test");
        log.info("Starting login page visibility test on: {}", config.getBaseUrl());

        new LoginPage()
            .open(config.getBaseUrl() + "/login")
            .assertLoginPageElements();

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "login_page_visible");
        ExtentReportManager.attachScreenshot(ss, "Login page — all elements visible");

        ExtentReportManager.logStep("✅ TC01 PASSED: Login page visibility verified");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC02 — Successful login
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Valid credentials should navigate to Dashboard",
          groups = {"smoke", "regression"})
    public void verifySuccessfulLogin() {
        ExtentReportManager.logStep("TC02 — Valid login test");

        LoginPage loginPage = new LoginPage().open(config.getBaseUrl() + "/login");
        loginPage.assertLoginFormVisible();

        byte[] beforeSS = ScreenshotUtil.takeScreenshot(getPage(), "before_login");
        ExtentReportManager.attachScreenshot(beforeSS, "Before Login");

        DashboardPage dashboard = loginPage.loginAs(config.getUsername(), config.getPassword());
        dashboard.waitForLoad();

        byte[] afterSS = ScreenshotUtil.takeScreenshot(getPage(), "after_login");
        ExtentReportManager.attachScreenshot(afterSS, "After Login — Dashboard");

        // Verify we navigated away from login
        String currentUrl = getPage().url();
        log.info("Post-login URL: {}", currentUrl);
        ExtentReportManager.info("Post-login URL: " + currentUrl);

        Assert.assertFalse(currentUrl.contains("/login"),
            "Should not still be on login page after successful login");

        dashboard.assertDashboardElementsVisible();
        dashboard.assertOptionalElementsVisible();

        ExtentReportManager.logStep("✅ TC02 PASSED: Successful login and dashboard verified");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC03 — Invalid credentials
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Invalid credentials should show error message",
          groups = {"regression", "negative"})
    public void verifyInvalidLoginShowsError() {
        ExtentReportManager.logStep("TC03 — Invalid credentials test");

        LoginPage loginPage = new LoginPage()
            .open(config.getBaseUrl() + "/login")
            .enterUsername("invalid@example.com")
            .enterPassword("wrongpassword123")
            .clickLoginButton();

        // Wait for error to appear
        WaitUtil.waitUntil(loginPage::isErrorDisplayed,
            "Error message should appear after invalid login", 10_000, 500);

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "invalid_login_error");
        ExtentReportManager.attachScreenshot(ss, "Invalid Login Error");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error message should be displayed for invalid credentials");

        String errorText = loginPage.getErrorMessage();
        log.info("Error displayed: '{}'", errorText);
        ExtentReportManager.info("Error message: " + errorText);

        // Should still be on login page
        Assert.assertTrue(getPage().url().contains("/login"),
            "User should remain on login page after failed login");

        ExtentReportManager.logStep("✅ TC03 PASSED: Error message shown for invalid credentials");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC04 — Empty credentials
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Empty credentials should prevent form submission",
          groups = {"regression", "negative"})
    public void verifyEmptyCredentialsValidation() {
        ExtentReportManager.logStep("TC04 — Empty credentials validation");

        LoginPage loginPage = new LoginPage()
            .open(config.getBaseUrl() + "/login")
            .clickLoginButton();  // Submit with empty fields

        // Either validation error or still on login page
        boolean onLoginPage     = getPage().url().contains("/login");
        boolean errorVisible    = loginPage.isErrorDisplayed();
        boolean usernameInvalid = VisibilityValidator.isVisible(getPage(),
            "input:invalid, .field-error, [aria-invalid='true']");

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "empty_credentials_validation");
        ExtentReportManager.attachScreenshot(ss, "Empty Credentials Validation");

        Assert.assertTrue(onLoginPage || errorVisible || usernameInvalid,
            "Form should not submit with empty credentials");

        ExtentReportManager.logStep("✅ TC04 PASSED: Empty credential validation works");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC05 — Logout flow
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "User should be able to logout and return to login page",
          groups = {"regression", "smoke"},
          dependsOnMethods = {"verifySuccessfulLogin"},
          alwaysRun = true)
    public void verifyLogoutFlow() {
        ExtentReportManager.logStep("TC05 — Logout flow test");

        // Login first
        DashboardPage dashboard = new LoginPage()
            .open(config.getBaseUrl() + "/login")
            .loginAs(config.getUsername(), config.getPassword());

        dashboard.waitForLoad();

        byte[] dashSS = ScreenshotUtil.takeScreenshot(getPage(), "dashboard_before_logout");
        ExtentReportManager.attachScreenshot(dashSS, "Dashboard before logout");

        // Logout
        LoginPage loginPage = dashboard.logout();
        WaitUtil.waitForPageLoad(getPage());

        byte[] logoutSS = ScreenshotUtil.takeScreenshot(getPage(), "after_logout");
        ExtentReportManager.attachScreenshot(logoutSS, "After Logout");

        // Should be back at login or home
        String urlAfterLogout = getPage().url();
        log.info("URL after logout: {}", urlAfterLogout);
        ExtentReportManager.info("URL after logout: " + urlAfterLogout);

        boolean backAtLogin = urlAfterLogout.contains("/login")
                           || urlAfterLogout.contains("/home")
                           || urlAfterLogout.equals(config.getBaseUrl() + "/");

        Assert.assertTrue(backAtLogin,
            "After logout should redirect to login or home page. Actual: " + urlAfterLogout);

        ExtentReportManager.logStep("✅ TC05 PASSED: Logout flow completed successfully");
    }

    // ────────────────────────────────────────────────────────────────────────
    //  TC06 — Dashboard post-login visibility (detailed)
    // ────────────────────────────────────────────────────────────────────────
    @Test(description = "Dashboard should display all key UI components after login",
          groups = {"regression", "visibility"})
    public void verifyDashboardVisibilityAfterLogin() {
        ExtentReportManager.logStep("TC06 — Post-login dashboard visibility test");

        DashboardPage dashboard = new LoginPage()
            .open(config.getBaseUrl() + "/login")
            .loginAs(config.getUsername(), config.getPassword());

        dashboard.waitForLoad();

        // Full visibility check
        dashboard.assertDashboardElementsVisible();
        dashboard.assertOptionalElementsVisible();

        // In-viewport check for main content
        boolean mainContentInView = VisibilityValidator.isInViewport(
            getPage(), "main, .main-content, [data-testid='main-content']");

        ExtentReportManager.info("Main content in viewport: " + mainContentInView);

        byte[] ss = ScreenshotUtil.takeScreenshot(getPage(), "dashboard_visibility_full");
        ExtentReportManager.attachScreenshot(ss, "Dashboard Full Visibility");

        Assert.assertTrue(dashboard.isUserLoggedIn(),
            "User should appear as logged in on dashboard");

        ExtentReportManager.logStep("✅ TC06 PASSED: Dashboard visibility after login verified");
    }
}
