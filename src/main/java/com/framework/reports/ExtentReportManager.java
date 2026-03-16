package com.framework.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.framework.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

/**
 * Thread-safe Extent Reports v5 manager.
 *
 * Reports are written to: test-output/extent-reports/<timestamp>/report.html
 */
public class ExtentReportManager {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportManager.class);

    private static ExtentReports                  extent;
    private static final ThreadLocal<ExtentTest>  testTL = new ThreadLocal<>();
    private static String                         reportDir;

    // ── Init / Flush ─────────────────────────────────────────────────────────

    public static synchronized void initReport() {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        reportDir = "test-output/extent-reports/" + timestamp;

        try { Files.createDirectories(Paths.get(reportDir)); }
        catch (IOException e) { log.warn("Could not create report dir: {}", e.getMessage()); }

        String reportPath = reportDir + "/AutomationReport.html";
        log.info("Extent Report path: {}", reportPath);

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Playwright Automation Report");
        spark.config().setReportName("Test Execution — " + ConfigManager.get().getEnv().toUpperCase());
        spark.config().setTimelineEnabled(true);

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Environment",  ConfigManager.get().getEnv().toUpperCase());
        extent.setSystemInfo("Base URL",     ConfigManager.get().getBaseUrl());
        extent.setSystemInfo("Browser",      ConfigManager.get().getBrowser());
        extent.setSystemInfo("OS",           System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("Executor",     System.getProperty("user.name"));
    }

    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
            log.info("Extent Report flushed.");
        }
    }

    // ── Per-test methods ─────────────────────────────────────────────────────

    public static void startTest(String testName, String className) {
        ExtentTest test = extent.createTest(
            "<b>" + testName + "</b>",
            "Class: " + className
        );
        testTL.set(test);
        log.debug("Extent test started: {}", testName);
    }

    public static void passTest(String message) {
        getTest().log(Status.PASS, message);
    }

    public static void failTest(Throwable t, byte[] screenshotBytes) {
        ExtentTest test = getTest();
        test.log(Status.FAIL, t);

        if (screenshotBytes != null && screenshotBytes.length > 0) {
            try {
                String b64 = Base64.getEncoder().encodeToString(screenshotBytes);
                test.fail("Screenshot on failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(b64, "Failure Screenshot").build());
            } catch (Exception e) {
                log.warn("Could not attach screenshot to report: {}", e.getMessage());
            }
        }
    }

    public static void skipTest(String message) {
        getTest().log(Status.SKIP, message);
    }

    public static void info(String message) {
        getTest().info(message);
    }

    public static void warning(String message) {
        getTest().warning(message);
    }

    public static void attachScreenshot(byte[] screenshotBytes, String title) {
        if (screenshotBytes == null || screenshotBytes.length == 0) return;
        try {
            String b64 = Base64.getEncoder().encodeToString(screenshotBytes);
            getTest().info(title,
                MediaEntityBuilder.createScreenCaptureFromBase64String(b64, title).build());
        } catch (Exception e) {
            log.warn("Could not attach screenshot '{}': {}", title, e.getMessage());
        }
    }

    public static void attachVideo(String videoPath) {
        getTest().info("📹 Video recording: <a href='" + videoPath + "' target='_blank'>Watch Video</a>");
    }

    public static void logStep(String stepDescription) {
        log.info("  STEP: {}", stepDescription);
        getTest().info("🔷 " + stepDescription);
    }

    public static void logStepWithScreenshot(String stepDescription, byte[] screenshot) {
        logStep(stepDescription);
        if (screenshot != null) {
            attachScreenshot(screenshot, stepDescription);
        }
    }

    // ── Accessor ─────────────────────────────────────────────────────────────

    public static ExtentTest getTest() {
        ExtentTest test = testTL.get();
        if (test == null) throw new IllegalStateException("ExtentTest not initialised for this thread. Call startTest() first.");
        return test;
    }

    public static String getReportDir() {
        return reportDir;
    }
}
