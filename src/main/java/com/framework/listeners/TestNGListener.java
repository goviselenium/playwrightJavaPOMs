package com.framework.listeners;

import com.framework.reports.ExtentReportManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;

import java.util.Iterator;

/**
 * Global TestNG listener.
 *
 * Responsibilities:
 *  1. Auto-apply RetryAnalyzer to every test method
 *  2. Log suite/test/method lifecycle events
 *  3. Skip duplicate tests after all retries pass
 */
public class TestNGListener implements ITestListener, ISuiteListener, IAnnotationTransformer {

    private static final Logger log = LoggerFactory.getLogger(TestNGListener.class);

    // ── IAnnotationTransformer — inject RetryAnalyzer on ALL tests ────────────
    @Override
    @SuppressWarnings("rawtypes")
    public void transform(org.testng.annotations.ITestAnnotation annotation,
                          Class testClass,
                          java.lang.reflect.Constructor testConstructor,
                          java.lang.reflect.Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }

    // ── ISuiteListener ────────────────────────────────────────────────────────
    @Override
    public void onStart(ISuite suite) {
        log.info("══════════════════════════════════════════════");
        log.info("  SUITE: {} — STARTED", suite.getName());
        log.info("══════════════════════════════════════════════");
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("══════════════════════════════════════════════");
        log.info("  SUITE: {} — FINISHED", suite.getName());
        log.info("══════════════════════════════════════════════");
    }

    // ── ITestListener ─────────────────────────────────────────────────────────
    @Override
    public void onTestStart(ITestResult result) {
        log.info("▶ [{}] STARTED", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✅ [{}] PASSED  ({} ms)",
            result.getName(), result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("❌ [{}] FAILED  ({} ms) — {}",
            result.getName(),
            result.getEndMillis() - result.getStartMillis(),
            result.getThrowable() != null ? result.getThrowable().getMessage() : "No message");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⏭ [{}] SKIPPED", result.getName());
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠ [{}] FAILED BUT WITHIN SUCCESS PERCENTAGE", result.getName());
    }

    // ── IResultListener — remove retry duplicates from results ────────────────
    @Override
    public void onFinish(ITestContext context) {
        removeRetriedFailures(context.getFailedTests().getAllResults().iterator());
        removeRetriedSkips(context.getSkippedTests().getAllResults().iterator());
    }

    private void removeRetriedFailures(Iterator<ITestResult> iterator) {
        while (iterator.hasNext()) {
            ITestResult result = iterator.next();
            if (result.wasRetried()) {
                log.debug("Removing retried failure from failed list: {}", result.getName());
                iterator.remove();
            }
        }
    }

    private void removeRetriedSkips(Iterator<ITestResult> iterator) {
        while (iterator.hasNext()) {
            ITestResult result = iterator.next();
            if (result.wasRetried()) {
                log.debug("Removing retried skip: {}", result.getName());
                iterator.remove();
            }
        }
    }
}
