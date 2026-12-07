package com.dharun.aiqa.utilities;

/** Converts display text such as "$29.99" or "Item total: $39.98" into a number. No assertions here. */
public final class PriceParser {

    private PriceParser() {
    }

    public static double parse(String text) {
        int dollar = text.lastIndexOf('$');
        if (dollar < 0) {
            throw new IllegalArgumentException("No '$' found in price text: '" + text + "'");
        }
        return Double.parseDouble(text.substring(dollar + 1).trim());
    }
}
