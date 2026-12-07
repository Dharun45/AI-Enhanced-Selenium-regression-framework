package com.dharun.aiqa.pages;

import com.dharun.aiqa.utilities.PriceParser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICES = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SUBTOTAL = By.cssSelector("[data-test='subtotal-label']");
    private static final By TAX = By.cssSelector("[data-test='tax-label']");
    private static final By TOTAL = By.cssSelector("[data-test='total-label']");
    private static final By FINISH_BUTTON = By.cssSelector("[data-test='finish']");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        waitForUrlContains("checkout-step-two.html");
    }

    public List<String> getItemNames() {
        return findAll(ITEM_NAMES).stream().map(WebElement::getText).toList();
    }

    public List<Double> getItemPrices() {
        return findAll(ITEM_PRICES).stream().map(e -> PriceParser.parse(e.getText())).toList();
    }

    public double getItemTotal() {
        return PriceParser.parse(getText(SUBTOTAL));
    }

    public double getTax() {
        return PriceParser.parse(getText(TAX));
    }

    public double getTotal() {
        return PriceParser.parse(getText(TOTAL));
    }

    public CheckoutCompletePage finish() {
        click(FINISH_BUTTON);
        return new CheckoutCompletePage(driver);
    }
}
