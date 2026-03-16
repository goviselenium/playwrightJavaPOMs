package com.framework.pages;

import com.framework.base.BasePage;
import com.framework.reports.ExtentReportManager;
import com.framework.utils.VisibilityValidator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Page Object for the Login page.
 *
 * All selectors are private constants — centralised and easy to maintain.
 */
public class LoginPage extends BasePage {

    // ── Selectors ─────────────────────────────────────────────────────────────
    private static final String USERNAME_INPUT   = "#username, input[name='username'], input[type='email']";
    private static final String PASSWORD_INPUT   = "#password, input[name='password'], input[type='password']";
    private static final String LOGIN_BUTTON     = "button[type='submit'], #login-btn, button:has-text('Login'), button:has-text('Sign in')";
    private static final String ERROR_MESSAGE    = ".error-message, .alert-danger, [data-testid='error-msg']";
    private static final String REMEMBER_ME      = "#rememberMe, input[name='rememberMe']";
    private static final String FORGOT_PASSWORD  = "a:has-text('Forgot'), a:has-text('Reset Password')";
    private static final String PAGE_HEADING     = "h1, .login-title, [data-testid='login-heading']";
    private static final String LOGO             = ".logo, img[alt*='logo'], header img";

    // ── Actions ───────────────────────────────────────────────────────────────

    public LoginPage open(String url) {
        ExtentReportManager.logStep("Opening login URL: " + url);
        navigateTo(url);
        waitForVisible(USERNAME_INPUT);
        return this;
    }

    public LoginPage enterUsername(String username) {
        ExtentReportManager.logStep("Entering username: " + username);
        type(USERNAME_INPUT, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        ExtentReportManager.logStep("Entering password");
        type(PASSWORD_INPUT, password);
        return this;
    }

    public LoginPage clickLoginButton() {
        ExtentReportManager.logStep("Clicking Login button");
        click(LOGIN_BUTTON);
        return this;
    }

    public DashboardPage loginAs(String username, String password) {
        log.info("Logging in as: {}", username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return new DashboardPage();
    }

    public LoginPage checkRememberMe() {
        ExtentReportManager.logStep("Checking 'Remember me'");
        if (!getPage().locator(REMEMBER_ME).isChecked()) {
            click(REMEMBER_ME);
        }
        return this;
    }

    // ── Visibility checks ──────────────────────────────────────────────────────

    /**
     * Asserts that all mandatory login-page elements are rendered correctly.
     */
    public LoginPage assertLoginPageElements() {
        log.info("Running login page visibility checks");
        ExtentReportManager.logStep("Verifying login page element visibility");

        Map<String, String> elements = new LinkedHashMap<>();
        elements.put("Username input",  USERNAME_INPUT);
        elements.put("Password input",  PASSWORD_INPUT);
        elements.put("Login button",    LOGIN_BUTTON);
        elements.put("Page logo",       LOGO);

        VisibilityValidator.VisibilityReport report =
            VisibilityValidator.checkAll(getPage(), elements);

        ExtentReportManager.info(report.toString());

        if (!report.allPassed()) {
            byte[] ss = captureScreenshot("login_visibility_fail");
            ExtentReportManager.attachScreenshot(ss, "Login Visibility Failures");
            throw new AssertionError("Login page visibility check failed:\n" + report.failureSummary());
        }

        ExtentReportManager.logStep("✅ All login page elements are visible");
        return this;
    }

    // ── Assertions ─────────────────────────────────────────────────────────────

    public boolean isErrorDisplayed() {
        return isVisible(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        if (isErrorDisplayed()) return getText(ERROR_MESSAGE);
        return "";
    }

    public boolean isForgotPasswordLinkVisible() {
        return isVisible(FORGOT_PASSWORD);
    }

    public String getHeadingText() {
        return isVisible(PAGE_HEADING) ? getText(PAGE_HEADING) : "";
    }

    public LoginPage assertLoginFormVisible() {
        assertVisible(USERNAME_INPUT, "Username field");
        assertVisible(PASSWORD_INPUT, "Password field");
        assertVisible(LOGIN_BUTTON,   "Login button");
        return this;
    }

    public LoginPage assertErrorVisible(String expectedMessage) {
        assertVisible(ERROR_MESSAGE, "Error message");
        String actual = getErrorMessage();
        if (!actual.contains(expectedMessage)) {
            throw new AssertionError("Expected error: '" + expectedMessage + "' but got: '" + actual + "'");
        }
        ExtentReportManager.logStep("Error message verified: " + actual);
        return this;
    }
}
