package com.dharun.aiqa.testdata;

public record CheckoutInfo(String firstName, String lastName, String postalCode) {

    public static CheckoutInfo valid() {
        return new CheckoutInfo("Dharun", "Tester", "641001");
    }
}
