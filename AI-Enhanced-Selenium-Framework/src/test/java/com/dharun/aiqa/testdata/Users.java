package com.dharun.aiqa.testdata;

/** Public SauceDemo demo usernames. The password comes from ConfigManager, not from source code. */
public enum Users {
    STANDARD("standard_user"),
    LOCKED_OUT("locked_out_user");

    private final String username;

    Users(String username) {
        this.username = username;
    }

    public String username() {
        return username;
    }
}
