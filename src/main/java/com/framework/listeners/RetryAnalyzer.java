package com.framework.listeners;

import com.framework.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to retryCount times.
 *
 * Configure via: -DretryCount=2 (default) or in pom.xml properties.
 *
 * Applied globally by TestNGListener.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);
    private int attempt = 0;
    private final int maxRetry = ConfigManager.get().getRetryCount();

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < maxRetry) {
            attempt++;
            log.warn("🔁 RETRY [{}/{}] — Test: {}", attempt, maxRetry, result.getName());
            return true;
        }
        log.error("❌ Max retries ({}) exhausted for test: {}", maxRetry, result.getName());
        return false;
    }
}
