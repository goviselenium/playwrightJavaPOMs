package com.framework.utils;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility to capture full-page screenshots.
 * Saves to screenshots/<timestamp>_<name>.png
 * Also returns bytes for embedding in Extent Report.
 */
public class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "screenshots";

    public static byte[] takeScreenshot(Page page, String name) {
        if (page == null) {
            log.warn("Cannot take screenshot — page is null");
            return new byte[0];
        }
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            String timestamp  = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String safeName   = name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
            String fileName   = timestamp + "_" + safeName + ".png";
            Path   filePath   = Paths.get(SCREENSHOT_DIR, fileName);

            byte[] bytes = page.screenshot(new Page.ScreenshotOptions()
                .setFullPage(true)
                .setPath(filePath));

            log.info("📸 Screenshot saved: {}", filePath);
            return bytes;
        } catch (Exception e) {
            log.warn("Failed to capture screenshot '{}': {}", name, e.getMessage());
            return new byte[0];
        }
    }

    public static byte[] takeElementScreenshot(Page page, String selector, String name) {
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String safeName  = name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
            Path   filePath  = Paths.get(SCREENSHOT_DIR, timestamp + "_element_" + safeName + ".png");

            byte[] bytes = page.locator(selector).screenshot(
                new com.microsoft.playwright.Locator.ScreenshotOptions().setPath(filePath));

            log.info("📸 Element screenshot saved: {}", filePath);
            return bytes;
        } catch (Exception e) {
            log.warn("Failed to capture element screenshot: {}", e.getMessage());
            return new byte[0];
        }
    }
}
