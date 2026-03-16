package com.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;

/**
 * Singleton configuration manager.
 *
 * Resolution order for the environment name:
 *   1. System property  -Denv=qa|staging
 *   2. Maven profile sets the same -Denv via surefire
 *   3. Falls back to "qa"
 *
 * Usage:
 *   ConfigManager.get().getBaseUrl()
 */
public class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static volatile ConfigManager instance;
    private final EnvironmentConfig config;

    // ── Framework-level (non-env) settings ──────────────────────────────────
    private final String browser;
    private final boolean headless;
    private final int retryCount;
    private final String env;

    private ConfigManager() {
        env          = System.getProperty("env",        "qa").toLowerCase();
        browser      = System.getProperty("browser",    "chromium").toLowerCase();
        headless     = Boolean.parseBoolean(System.getProperty("headless", "false"));
        retryCount   = Integer.parseInt(System.getProperty("retryCount", "2"));

        log.info("╔══════════════════════════════════════╗");
        log.info("║  Initialising Framework Config        ║");
        log.info("╠══════════════════════════════════════╣");
        log.info("║  ENV        : {}",  padRight(env.toUpperCase(), 22) + "║");
        log.info("║  BROWSER    : {}",  padRight(browser,           22) + "║");
        log.info("║  HEADLESS   : {}",  padRight(headless + "",     22) + "║");
        log.info("║  RETRY CNT  : {}",  padRight(retryCount + "",   22) + "║");
        log.info("╚══════════════════════════════════════╝");

        config = loadConfig(env);
    }

    // ── Singleton accessor ───────────────────────────────────────────────────
    public static ConfigManager get() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) instance = new ConfigManager();
            }
        }
        return instance;
    }

    // ── Public getters ───────────────────────────────────────────────────────
    public EnvironmentConfig getEnvConfig() { return config; }
    public String  getBaseUrl()             { return config.getBaseUrl(); }
    public String  getUsername()            { return config.getUsername(); }
    public String  getPassword()            { return config.getPassword(); }
    public int     getDefaultTimeout()      { return config.getDefaultTimeout(); }
    public int     getNavigationTimeout()   { return config.getNavigationTimeout(); }
    public String  getBrowser()             { return browser; }
    public boolean isHeadless()             { return headless; }
    public int     getRetryCount()          { return retryCount; }
    public String  getEnv()                 { return env; }

    // ── Internal helpers ─────────────────────────────────────────────────────
    private EnvironmentConfig loadConfig(String environment) {
        String resourcePath = "config/" + environment + ".json";
        log.info("Loading environment config from: {}", resourcePath);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new RuntimeException("Config file not found in classpath: " + resourcePath
                    + ". Valid environments: qa, staging");
            }
            EnvironmentConfig cfg = new ObjectMapper().readValue(is, EnvironmentConfig.class);
            log.info("Config loaded → baseUrl: {}", cfg.getBaseUrl());
            return cfg;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config for environment: " + environment, e);
        }
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }
}
