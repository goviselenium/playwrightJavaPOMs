package com.framework.base;

import com.framework.config.ConfigManager;
import com.framework.listeners.RetryAnalyzer;
import com.framework.reports.ExtentReportManager;
import com.framework.utils.ScreenshotUtil;
import com.framework.utils.VideoUtil;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest wires together:
 *  - Playwright lifecycle  (init / quit)
 *  - Extent Reports        (start / pass / fail / skip)
 *  - Screenshot on failure
 *  - Video path attachment
 *  - Retry via RetryAnalyzer
 */
@Listeners({
    com.framework.listeners.TestNGListener.class
})
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected ConfigManager config;

    // ── Suite lifecycle ──────────────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentReportManager.initReport();
        log.info("═══════════════════════════════════════════════");
        log.info("  SUITE STARTED — ENV: {}", ConfigManager.get().getEnv().toUpperCase());
        log.info("═══════════════════════════════════════════════");
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flushReport();
        log.info("═══════════════════════════════════════════════");
        log.info("  SUITE FINISHED — Report written.");
        log.info("═══════════════════════════════════════════════");
    }

    // ── Test lifecycle ───────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(java.lang.reflect.Method method) {
        config = ConfigManager.get();
        PlaywrightManager.init();

        String testName = method.getName();
        String className = getClass().getSimpleName();
        ExtentReportManager.startTest(testName, className);

        log.info("▶ TEST STARTED : {} :: {}", className, testName);
        log.info("  Environment  : {}", config.getEnv().toUpperCase());
        log.info("  Base URL     : {}", config.getBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        Page page = PlaywrightManager.getPage();
        String testName = result.getName();

        try {
            switch (result.getStatus()) {
                case ITestResult.SUCCESS -> {
                    log.info("✅ PASSED  : {}", testName);
                    ExtentReportManager.passTest("Test Passed");
                }
                case ITestResult.FAILURE -> {
                    log.error("❌ FAILED  : {}", testName);
                    log.error("   Cause   : {}", result.getThrowable().getMessage());

                    // Screenshot
                    byte[] screenshot = ScreenshotUtil.takeScreenshot(page, testName + "_failure");
                    ExtentReportManager.failTest(result.getThrowable(), screenshot);

                    // Video path
                    String videoPath = VideoUtil.getVideoPath(page);
                    if (videoPath != null) {
                        ExtentReportManager.attachVideo(videoPath);
                        log.info("  Video saved: {}", videoPath);
                    }
                }
                case ITestResult.SKIP -> {
                    log.warn("⏭ SKIPPED : {}", testName);
                    ExtentReportManager.skipTest(result.getThrowable() != null
                        ? result.getThrowable().getMessage()
                        : "Test skipped");
                }
                default -> log.warn("Unknown test status for: {}", testName);
            }
        } finally {
            PlaywrightManager.quit();
            log.info("◼ TEST ENDED  : {}", testName);
        }
    }

    // ── Convenience method for sub-classes ───────────────────────────────────

    protected Page getPage() {
        return PlaywrightManager.getPage();
    }

    /**
     * Explicitly set retry on a test (alternative to annotation).
     * Normally set globally via RetryAnalyzer.
     */
    protected int getRetryCount() {
        return ConfigManager.get().getRetryCount();
    }
}
