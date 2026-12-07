package com.dharun.aiqa.tests;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.config.ConfigManager;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.pages.LoginPage;
import com.dharun.aiqa.testdata.ExpectedMessages;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SessionTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "session"})
    public void logoutReturnsToLoginPage() {
        LoginPage loginPage = loginAsStandardUser().logout();

        Assert.assertTrue(loginPage.isLoaded(), "Login page should be displayed after logout");
    }

    @Test(groups = {"regression", "session", "negative"})
    public void directInventoryAccessWithoutLoginIsBlocked() {
        driver.get(ConfigManager.baseUrl() + "inventory.html");

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertEquals(loginPage.getErrorMessage(), ExpectedMessages.NOT_LOGGED_IN);
    }

    // Assumption to verify on first run: after logout, "Back" must not show the products page.
    @Test(groups = {"regression", "session", "negative"})
    public void backButtonAfterLogoutDoesNotRestoreSession() {
        loginAsStandardUser().logout();
        driver.navigate().back();

        InventoryPage inventory = new InventoryPage(driver);
        Assert.assertFalse(inventory.isLoaded(), "Products page must not be accessible after logout");
    }
}
