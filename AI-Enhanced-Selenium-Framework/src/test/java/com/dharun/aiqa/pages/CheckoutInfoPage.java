package com.dharun.aiqa.pages;

import com.dharun.aiqa.testdata.CheckoutInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutInfoPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE_BUTTON = By.cssSelector("[data-test='continue']");
    private static final By CANCEL_BUTTON = By.cssSelector("[data-test='cancel']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-step-one.html");
    }

    public CheckoutInfoPage fillForm(CheckoutInfo info) {
        type(FIRST_NAME, info.firstName());
        type(LAST_NAME, info.lastName());
        type(POSTAL_CODE, info.postalCode());
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        click(CONTINUE_BUTTON);
        return new CheckoutOverviewPage(driver);
    }

    /** Use when validation is expected to block progress; the user stays on this page. */
    public CheckoutInfoPage continueExpectingError() {
        click(CONTINUE_BUTTON);
        return this;
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public CartPage cancel() {
        click(CANCEL_BUTTON);
        return new CartPage(driver);
    }
}
