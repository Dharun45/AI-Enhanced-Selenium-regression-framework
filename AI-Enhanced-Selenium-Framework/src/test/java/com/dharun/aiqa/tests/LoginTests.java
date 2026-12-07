package com.dharun.aiqa.tests;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.config.ConfigManager;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.pages.LoginPage;
import com.dharun.aiqa.testdata.ExpectedMessages;
import com.dharun.aiqa.testdata.TestDataProviders;
import com.dharun.aiqa.testdata.Users;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "login"}, description = "Valid user reaches the inventory page")
    public void validLoginNavigatesToInventory() {
        InventoryPage inventory = new LoginPage(driver)
                .loginSuccessfully(Users.STANDARD.username(), ConfigManager.appPassword());

        Assert.assertTrue(inventory.isLoaded(), "Products page should be displayed after a valid login");
        Assert.assertTrue(inventory.getCurrentUrl().contains("inventory.html"),
                "URL should contain inventory.html but was: " + inventory.getCurrentUrl());
    }

    @Test(groups = {"regression", "login", "negative"},
            dataProvider = "invalidLogins", dataProviderClass = TestDataProviders.class)
    public void invalidLoginShowsError(String scenario, String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver).loginExpectingError(username, password);

        Assert.assertEquals(loginPage.getErrorMessage(), expectedError, "Wrong error for scenario: " + scenario);
        Assert.assertFalse(loginPage.getCurrentUrl().contains("inventory.html"),
                "User must not reach the inventory page for scenario: " + scenario);
    }

    @Test(groups = {"regression", "login", "negative"}, description = "Locked-out user is rejected")
    public void lockedOutUserCannotLogin() {
        LoginPage loginPage = new LoginPage(driver)
                .loginExpectingError(Users.LOCKED_OUT.username(), ConfigManager.appPassword());

        Assert.assertEquals(loginPage.getErrorMessage(), ExpectedMessages.LOCKED_OUT);
    }
}
