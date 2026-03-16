package com.framework.base;

import com.microsoft.playwright.*;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * Creates configured Browser instances.
 * Supports: chromium | firefox | webkit
 */
public class BrowserFactory {

    private static final Logger log = LoggerFactory.getLogger(BrowserFactory.class);

    public static Browser createBrowser(Playwright playwright, String browserName, boolean headless) {
        log.info("Creating browser: {} | headless: {}", browserName, headless);

        LaunchOptions options = new LaunchOptions()
            .setHeadless(headless)
            .setSlowMo(headless ? 0 : 50)   // slight slow-mo for visual runs
            .setArgs(Arrays.asList(
                "--disable-dev-shm-usage",
                "--no-sandbox",
                "--disable-gpu"
            ));

        return switch (browserName.toLowerCase()) {
            case "firefox"  -> playwright.firefox().launch(options);
            case "webkit"   -> playwright.webkit().launch(options);
            default         -> {
                if (!browserName.equalsIgnoreCase("chromium")) {
                    log.warn("Unknown browser '{}', defaulting to chromium", browserName);
                }
                yield playwright.chromium().launch(options);
            }
        };
    }

    /**
     * Creates a BrowserContext with video recording enabled.
     */
    public static BrowserContext createContext(Browser browser, Path videoDir) {
        Browser.NewContextOptions opts = new Browser.NewContextOptions()
            .setViewportSize(1920, 1080)
            .setRecordVideoDir(videoDir)
            .setRecordVideoSize(1280, 720)
            .setIgnoreHTTPSErrors(true)
            .setLocale("en-US")
            .setTimezoneId("Asia/Kolkata");

        log.debug("Browser context created with video dir: {}", videoDir);
        return browser.newContext(opts);
    }
}
