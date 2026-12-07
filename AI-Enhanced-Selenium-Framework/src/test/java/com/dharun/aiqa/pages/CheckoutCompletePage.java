package com.dharun.aiqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private static final By HEADER = By.cssSelector("[data-test='complete-header']");
    private static final By BACK_HOME = By.cssSelector("[data-test='back-to-products']");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-complete.html");
    }

    public String getHeaderText() {
        return getText(HEADER);
    }

    public InventoryPage backToProducts() {
        click(BACK_HOME);
        return new InventoryPage(driver);
    }
}
