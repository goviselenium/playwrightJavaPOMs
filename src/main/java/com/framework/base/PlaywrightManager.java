package com.framework.base;

import com.framework.config.ConfigManager;
import com.microsoft.playwright.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;

/**
 * Thread-safe holder for Playwright resources.
 * One Playwright + Browser + Context + Page per test thread.
 */
public class PlaywrightManager {

    private static final Logger log = LoggerFactory.getLogger(PlaywrightManager.class);

    private static final ThreadLocal<Playwright>      playwrightTL = new ThreadLocal<>();
    private static final ThreadLocal<Browser>         browserTL    = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext>  contextTL    = new ThreadLocal<>();
    private static final ThreadLocal<Page>            pageTL       = new ThreadLocal<>();

    // ── Initialise for a test ────────────────────────────────────────────────
    public static void init() {
        ConfigManager cfg = ConfigManager.get();

        Playwright playwright = Playwright.create();
        Browser     browser   = BrowserFactory.createBrowser(playwright, cfg.getBrowser(), cfg.isHeadless());

        String videoDir = "videos/" + Thread.currentThread().getName();
        BrowserContext context = BrowserFactory.createContext(browser, Paths.get(videoDir));

        // Global page timeouts
        Page page = context.newPage();
        page.setDefaultTimeout(cfg.getDefaultTimeout());
        page.setDefaultNavigationTimeout(cfg.getNavigationTimeout());

        playwrightTL.set(playwright);
        browserTL.set(browser);
        contextTL.set(context);
        pageTL.set(page);

        log.info("PlaywrightManager initialised for thread: {}", Thread.currentThread().getName());
    }

    // ── Accessors ────────────────────────────────────────────────────────────
    public static Page        getPage()     { return pageTL.get(); }
    public static Browser     getBrowser()  { return browserTL.get(); }
    public static BrowserContext getContext() { return contextTL.get(); }

    // ── Teardown ─────────────────────────────────────────────────────────────
    public static void quit() {
        try {
            if (contextTL.get()    != null) contextTL.get().close();
            if (browserTL.get()    != null) browserTL.get().close();
            if (playwrightTL.get() != null) playwrightTL.get().close();
        } catch (Exception e) {
            log.warn("Error during PlaywrightManager teardown: {}", e.getMessage());
        } finally {
            pageTL.remove();
            contextTL.remove();
            browserTL.remove();
            playwrightTL.remove();
            log.info("PlaywrightManager resources released for thread: {}", Thread.currentThread().getName());
        }
    }
}
