package com.dharun.aiqa.base;

import com.dharun.aiqa.config.ConfigManager;
import com.dharun.aiqa.driver.DriverFactory;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.pages.LoginPage;
import com.dharun.aiqa.testdata.Users;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;
import java.time.Duration;

/**
 * Owns the browser lifecycle only: one fresh browser per test method (sequential execution).
 * Parallel execution is intentionally not enabled; it would need a per-thread driver.
 */
public abstract class BaseTest {

    private static final Logger LOG = LogManager.getLogger(BaseTest.class);

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        LOG.info("=== START: {} | browser={} | env={} ===", method.getName(),
                ConfigManager.browser(), ConfigManager.environment());
        driver = DriverFactory.createDriver(ConfigManager.browser());
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.pageLoadTimeoutSeconds()));
        driver.get(ConfigManager.baseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        LOG.info("=== END: {} | success={} ===", result.getName(), result.isSuccess());
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /** Needed by the TestNG listener (Stage B) to take screenshots. */
    public WebDriver getDriver() {
        return driver;
    }

    protected InventoryPage loginAsStandardUser() {
        return new LoginPage(driver).loginSuccessfully(Users.STANDARD.username(), ConfigManager.appPassword());
    }
}
