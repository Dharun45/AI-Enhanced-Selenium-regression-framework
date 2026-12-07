package com.dharun.aiqa.tests;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.pages.CartPage;
import com.dharun.aiqa.pages.CheckoutCompletePage;
import com.dharun.aiqa.pages.CheckoutInfoPage;
import com.dharun.aiqa.pages.CheckoutOverviewPage;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.testdata.CheckoutInfo;
import com.dharun.aiqa.testdata.ExpectedMessages;
import com.dharun.aiqa.testdata.ProductData;
import com.dharun.aiqa.testdata.TestDataProviders;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class CheckoutTests extends BaseTest {

    private CheckoutInfoPage goToCheckoutWith(String... products) {
        InventoryPage inventory = loginAsStandardUser();
        for (String product : products) {
            inventory.addToCart(product);
        }
        return inventory.openCart().proceedToCheckout();
    }

    @Test(groups = {"smoke", "regression", "checkout"})
    public void successfulCheckout() {
        CheckoutOverviewPage overview = goToCheckoutWith(ProductData.BACKPACK)
                .fillForm(CheckoutInfo.valid())
                .continueToOverview();

        Assert.assertEquals(overview.getItemNames(), List.of(ProductData.BACKPACK));

        CheckoutCompletePage complete = overview.finish();
        Assert.assertEquals(complete.getHeaderText(), ExpectedMessages.ORDER_COMPLETE);

        InventoryPage inventory = complete.backToProducts();
        Assert.assertEquals(inventory.getCartBadgeCount(), 0, "Cart should be empty after a completed order");
    }

    @Test(groups = {"regression", "checkout", "negative"},
            dataProvider = "invalidCheckoutForms", dataProviderClass = TestDataProviders.class)
    public void checkoutFormValidation(String scenario, String first, String last, String postal, String expectedError) {
        CheckoutInfoPage info = goToCheckoutWith(ProductData.BACKPACK)
                .fillForm(new CheckoutInfo(first, last, postal))
                .continueExpectingError();

        Assert.assertEquals(info.getErrorMessage(), expectedError, "Wrong error for scenario: " + scenario);
        Assert.assertTrue(info.getCurrentUrl().contains("checkout-step-one.html"),
                "User should stay on the information step for scenario: " + scenario);
    }

    @Test(groups = {"regression", "checkout"})
    public void orderTotalsAreConsistent() {
        CheckoutOverviewPage overview = goToCheckoutWith(ProductData.BACKPACK, ProductData.BIKE_LIGHT)
                .fillForm(CheckoutInfo.valid())
                .continueToOverview();

        double sumOfItems = overview.getItemPrices().stream().mapToDouble(Double::doubleValue).sum();

        Assert.assertEquals(overview.getItemTotal(), sumOfItems, 0.01, "Item total should equal the sum of item prices");
        Assert.assertEquals(overview.getTotal(), overview.getItemTotal() + overview.getTax(), 0.01,
                "Total should equal item total plus tax");
    }

    @Test(groups = {"regression", "checkout"})
    public void cancelCheckoutReturnsToCartWithItems() {
        CartPage cart = goToCheckoutWith(ProductData.BACKPACK).cancel();

        Assert.assertEquals(cart.getItemNames(), List.of(ProductData.BACKPACK));
    }
}
