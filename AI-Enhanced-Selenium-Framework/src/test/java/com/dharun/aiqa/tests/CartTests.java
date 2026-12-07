package com.dharun.aiqa.tests;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.pages.CartPage;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.testdata.ProductData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class CartTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "cart"})
    public void addSingleProductToCart() {
        InventoryPage inventory = loginAsStandardUser().addToCart(ProductData.BACKPACK);

        Assert.assertEquals(inventory.getCartBadgeCount(), 1, "Cart badge should show 1");
        Assert.assertTrue(inventory.isRemoveButtonDisplayed(ProductData.BACKPACK),
                "Button should change to Remove after adding");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.getItemNames(), List.of(ProductData.BACKPACK));
    }

    @Test(groups = {"regression", "cart"})
    public void addMultipleProductsToCart() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(ProductData.BACKPACK)
                .addToCart(ProductData.BIKE_LIGHT)
                .addToCart(ProductData.BOLT_TSHIRT);

        Assert.assertEquals(inventory.getCartBadgeCount(), 3, "Cart badge should show 3");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.getItemCount(), 3);
        Assert.assertEqualsNoOrder(cart.getItemNames().toArray(),
                new Object[]{ProductData.BACKPACK, ProductData.BIKE_LIGHT, ProductData.BOLT_TSHIRT});
    }

    @Test(groups = {"regression", "cart"})
    public void removeProductFromInventoryPage() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(ProductData.BACKPACK)
                .removeFromCart(ProductData.BACKPACK);

        Assert.assertEquals(inventory.getCartBadgeCount(), 0, "Badge should disappear when the cart is empty");
    }

    @Test(groups = {"regression", "cart"})
    public void removeProductFromCartPage() {
        CartPage cart = loginAsStandardUser()
                .addToCart(ProductData.BACKPACK)
                .addToCart(ProductData.BIKE_LIGHT)
                .openCart()
                .removeItem(ProductData.BACKPACK);

        Assert.assertEquals(cart.getItemNames(), List.of(ProductData.BIKE_LIGHT));
    }

    @Test(groups = {"regression", "cart"})
    public void cartContentsSurviveContinueShopping() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(ProductData.BACKPACK)
                .openCart()
                .continueShopping();

        Assert.assertEquals(inventory.getCartBadgeCount(), 1, "Item should remain in the cart");
    }
}
