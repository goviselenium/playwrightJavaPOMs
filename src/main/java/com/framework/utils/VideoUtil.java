package com.framework.utils;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility to retrieve the recorded video path for a Page.
 * The video file is only written after the BrowserContext is closed,
 * so this is called just before PlaywrightManager.quit().
 */
public class VideoUtil {

    private static final Logger log = LoggerFactory.getLogger(VideoUtil.class);

    public static String getVideoPath(Page page) {
        if (page == null) return null;
        try {
            if (page.video() != null) {
                String path = page.video().path().toString();
                log.debug("Video path: {}", path);
                return path;
            }
        } catch (Exception e) {
            log.warn("Could not retrieve video path: {}", e.getMessage());
        }
        return null;
    }
}
