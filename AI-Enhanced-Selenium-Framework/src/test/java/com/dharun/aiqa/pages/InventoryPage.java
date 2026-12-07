package com.dharun.aiqa.pages;

import com.dharun.aiqa.utilities.PriceParser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class InventoryPage extends BasePage {

    private static final By TITLE = By.cssSelector("[data-test='title']");
    private static final By PRODUCT_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By PRODUCT_PRICES = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");
    private static final By CART_BADGE = By.cssSelector("[data-test='shopping-cart-badge']");
    private static final By CART_LINK = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isVisible(TITLE) && "Products".equals(getText(TITLE));
    }

    public List<String> getProductNames() {
        waitVisible(PRODUCT_NAMES);
        return findAll(PRODUCT_NAMES).stream().map(WebElement::getText).toList();
    }

    public List<Double> getProductPrices() {
        waitVisible(PRODUCT_PRICES);
        return findAll(PRODUCT_PRICES).stream().map(e -> PriceParser.parse(e.getText())).toList();
    }

    public double getPriceOf(String productName) {
        List<String> names = getProductNames();
        int index = names.indexOf(productName);
        if (index < 0) {
            throw new IllegalArgumentException("Product not found on inventory page: " + productName);
        }
        return getProductPrices().get(index);
    }

    public InventoryPage sortBy(SortOption option) {
        log.info("Sorting products by {}", option);
        new Select(waitVisible(SORT_DROPDOWN)).selectByValue(option.value());
        return this;
    }

    public InventoryPage addToCart(String productName) {
        log.info("Adding to cart: {}", productName);
        click(addToCartButton(productName));
        return this;
    }

    public InventoryPage removeFromCart(String productName) {
        log.info("Removing from cart: {}", productName);
        click(removeButton(productName));
        return this;
    }

    public boolean isRemoveButtonDisplayed(String productName) {
        return isVisible(removeButton(productName));
    }

    /** Returns 0 when the badge is absent (empty cart). */
    public int getCartBadgeCount() {
        List<WebElement> badge = findAll(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);
        return new LoginPage(driver);
    }
}
