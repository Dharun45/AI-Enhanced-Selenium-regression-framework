package com.dharun.aiqa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Single source of configuration. Lookup order for every key:
 * 1) JVM system property (-Dkey=value)  2) environment variable (KEY_WITH_UNDERSCORES)  3) config.properties
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the classpath (src/test/resources)");
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load config.properties", e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (isBlank(value)) {
            value = PROPERTIES.getProperty(key);
        }
        return isBlank(value) ? defaultValue : value.trim();
    }

    public static BrowserType browser() {
        return BrowserType.from(get("browser", "chrome"));
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }

    public static String environment() {
        return get("env", "qa");
    }

    public static String baseUrl() {
        String env = environment();
        String url = get("url." + env, null);
        if (url == null) {
            throw new IllegalStateException("No URL configured for environment '" + env + "' (key: url." + env + ")");
        }
        return url.endsWith("/") ? url : url + "/";
    }

    public static int explicitWaitSeconds() {
        return Integer.parseInt(get("explicit.wait.seconds", "10"));
    }

    public static int pageLoadTimeoutSeconds() {
        return Integer.parseInt(get("page.load.timeout.seconds", "30"));
    }

    /** Empty string means "not configured" so DriverFactory falls back to WebDriverManager. */
    public static String chromeDriverPath() {
        return get("chromedriver.path", "");
    }

    public static String appPassword() {
        return get("app.password", "");
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
