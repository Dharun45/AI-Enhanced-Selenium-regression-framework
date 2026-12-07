package com.dharun.aiqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isVisible(LOGIN_BUTTON);
    }

    public LoginPage enterUsername(String username) {
        type(USERNAME, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    /** Use when a successful login is expected. */
    public InventoryPage loginSuccessfully(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver);
    }

    /** Use when the login is expected to be rejected; the user stays on this page. */
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    private void submit(String username, String password) {
        log.info("Logging in as '{}'", username);   // password is intentionally never logged
        enterUsername(username);
        enterPassword(password);
        click(LOGIN_BUTTON);
    }
}
