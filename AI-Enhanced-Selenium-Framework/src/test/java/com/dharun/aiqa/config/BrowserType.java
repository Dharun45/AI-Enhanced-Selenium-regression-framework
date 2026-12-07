package com.dharun.aiqa.config;

public enum BrowserType {
    CHROME;

    public static BrowserType from(String value) {
        if (value == null || value.isBlank()) {
            return CHROME;
        }
        try {
            return BrowserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported browser: '" + value + "'. Supported: CHROME", e);
        }
    }
}
