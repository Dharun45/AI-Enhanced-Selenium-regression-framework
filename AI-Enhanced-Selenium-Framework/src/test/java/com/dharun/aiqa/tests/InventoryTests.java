package com.dharun.aiqa.tests;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.pages.InventoryPage;
import com.dharun.aiqa.pages.SortOption;
import com.dharun.aiqa.testdata.ProductData;
import com.dharun.aiqa.testdata.TestDataProviders;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryTests extends BaseTest {

    @Test(groups = {"smoke", "regression", "inventory"})
    public void inventoryShowsAllProductsWithPrices() {
        InventoryPage inventory = loginAsStandardUser();

        List<String> names = inventory.getProductNames();
        List<Double> prices = inventory.getProductPrices();

        Assert.assertEquals(names.size(), ProductData.TOTAL_PRODUCTS, "Unexpected product count");
        Assert.assertEquals(prices.size(), names.size(), "Every product should have a price");
        Assert.assertTrue(names.stream().noneMatch(String::isBlank), "Product names must not be blank");
        Assert.assertTrue(prices.stream().allMatch(p -> p > 0), "Prices must be positive: " + prices);
    }

    @Test(groups = {"regression", "inventory"},
            dataProvider = "sortOptions", dataProviderClass = TestDataProviders.class)
    public void productsAreSortedCorrectly(SortOption option) {
        InventoryPage inventory = loginAsStandardUser().sortBy(option);

        switch (option) {
            case NAME_A_TO_Z -> {
                List<String> actual = inventory.getProductNames();
                List<String> expected = new ArrayList<>(actual);
                Collections.sort(expected);
                Assert.assertEquals(actual, expected, "Names should be A to Z");
            }
            case NAME_Z_TO_A -> {
                List<String> actual = inventory.getProductNames();
                List<String> expected = new ArrayList<>(actual);
                expected.sort(Collections.reverseOrder());
                Assert.assertEquals(actual, expected, "Names should be Z to A");
            }
            case PRICE_LOW_TO_HIGH -> {
                List<Double> actual = inventory.getProductPrices();
                List<Double> expected = new ArrayList<>(actual);
                Collections.sort(expected);
                Assert.assertEquals(actual, expected, "Prices should be low to high");
            }
            case PRICE_HIGH_TO_LOW -> {
                List<Double> actual = inventory.getProductPrices();
                List<Double> expected = new ArrayList<>(actual);
                expected.sort(Collections.reverseOrder());
                Assert.assertEquals(actual, expected, "Prices should be high to low");
            }
        }
    }
}
