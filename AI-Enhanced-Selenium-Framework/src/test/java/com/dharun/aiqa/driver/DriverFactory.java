package com.dharun.aiqa.driver;

import com.dharun.aiqa.config.BrowserType;
import com.dharun.aiqa.config.ConfigManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Builds WebDriver instances. The only class that knows how a browser is created. */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver(BrowserType browser) {
        return switch (browser) {
            case CHROME -> createChrome();
        };
    }

    private static WebDriver createChrome() {
        resolveChromeDriverBinary();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080", "--disable-notifications");
        if (ConfigManager.isHeadless()) {
            options.addArguments("--headless=new");
        }

        // Stops Chrome's "change your password" popup, which can block clicks on SauceDemo.
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        return new ChromeDriver(options);
    }

    /**
     * 1) Administrator-approved local driver (chromedriver.path) if configured.
     * 2) Otherwise WebDriverManager downloads and sets the driver path.
     * In both cases webdriver.chrome.driver is set, so Selenium Manager's executable is not launched.
     */
    private static void resolveChromeDriverBinary() {
        String configuredPath = ConfigManager.chromeDriverPath();
        if (!configuredPath.isBlank()) {
            Path driverPath = Path.of(configuredPath);
            if (!Files.isRegularFile(driverPath)) {
                throw new IllegalStateException("chromedriver.path does not point to a file: " + configuredPath);
            }
            System.setProperty("webdriver.chrome.driver", driverPath.toAbsolutePath().toString());
            LOG.info("Using local ChromeDriver: {}", driverPath.toAbsolutePath());
        } else {
            LOG.info("No chromedriver.path configured; using WebDriverManager");
            WebDriverManager.chromedriver().setup();
        }
    }
}
