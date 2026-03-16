package com.framework.utils;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BooleanSupplier;

/**
 * Centralised wait strategies.
 *
 * Prefer Playwright's built-in locator.waitFor() for element waits.
 * Use these utilities for custom / polling conditions.
 */
public class WaitUtil {

    private static final Logger log = LoggerFactory.getLogger(WaitUtil.class);
    private static final int    DEFAULT_POLL_MS  = 500;
    private static final int    DEFAULT_TIMEOUT  = 30_000;

    // ── Custom condition polling ─────────────────────────────────────────────

    /**
     * Polls condition every 500ms until it returns true or times out.
     */
    public static void waitUntil(BooleanSupplier condition, String description) {
        waitUntil(condition, description, DEFAULT_TIMEOUT, DEFAULT_POLL_MS);
    }

    public static void waitUntil(BooleanSupplier condition, String description, int timeoutMs, int pollMs) {
        log.debug("Polling [{}ms/{}ms]: {}", pollMs, timeoutMs, description);
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            try {
                if (condition.getAsBoolean()) {
                    log.debug("Condition met: {}", description);
                    return;
                }
                Thread.sleep(pollMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Wait interrupted: " + description, e);
            }
        }
        throw new RuntimeException("Condition not met within " + timeoutMs + "ms: " + description);
    }

    // ── Page load waits ──────────────────────────────────────────────────────

    public static void waitForPageLoad(Page page) {
        log.debug("Waiting for page load state");
        page.waitForLoadState(LoadState.LOAD);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public static void waitForNetworkIdle(Page page) {
        log.debug("Waiting for network idle");
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    // ── Fixed delay (use sparingly) ──────────────────────────────────────────

    /**
     * Hard wait. Use only when there is no reliable element/condition to poll.
     */
    public static void hardWait(int millis) {
        log.warn("hardWait({}ms) — prefer condition-based waits", millis);
        try { Thread.sleep(millis); }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("hardWait interrupted", e);
        }
    }

    // ── URL / Title waits ────────────────────────────────────────────────────

    public static void waitForUrlContains(Page page, String fragment) {
        log.debug("Waiting for URL to contain: {}", fragment);
        page.waitForURL("**" + fragment + "**");
    }

    public static void waitForTitleContains(Page page, String title) {
        waitUntil(() -> page.title().contains(title), "Title contains: " + title);
    }

    // ── Request / Response waits ─────────────────────────────────────────────

    public static void waitForRequest(Page page, String urlPattern, Runnable trigger) {
        log.debug("Waiting for request matching: {}", urlPattern);
        page.waitForRequest(urlPattern, trigger);
    }

    public static void waitForResponse(Page page, String urlPattern, Runnable trigger) {
        log.debug("Waiting for response matching: {}", urlPattern);
        page.waitForResponse(urlPattern, trigger);
    }
}
