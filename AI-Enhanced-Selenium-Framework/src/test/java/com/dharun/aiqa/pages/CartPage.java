package com.dharun.aiqa.pages;

import com.dharun.aiqa.utilities.PriceParser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    private static final By CART_ITEMS = By.cssSelector("[data-test='inventory-item']");
    private static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICES = By.cssSelector("[data-test='inventory-item-price']");
    private static final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");
    private static final By CONTINUE_SHOPPING = By.cssSelector("[data-test='continue-shopping']");

    public CartPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("cart.html");
    }

    public int getItemCount() {
        return findAll(CART_ITEMS).size();
    }

    public List<String> getItemNames() {
        return findAll(ITEM_NAMES).stream().map(WebElement::getText).toList();
    }

    public List<Double> getItemPrices() {
        return findAll(ITEM_PRICES).stream().map(e -> PriceParser.parse(e.getText())).toList();
    }

    public CartPage removeItem(String productName) {
        log.info("Removing from cart page: {}", productName);
        click(removeButton(productName));
        return this;
    }

    public CheckoutInfoPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutInfoPage(driver);
    }

    public InventoryPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new InventoryPage(driver);
    }
}
