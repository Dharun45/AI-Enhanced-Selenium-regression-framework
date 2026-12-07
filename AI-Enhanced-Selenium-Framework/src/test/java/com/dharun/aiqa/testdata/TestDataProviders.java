package com.dharun.aiqa.testdata;

import com.dharun.aiqa.config.ConfigManager;
import com.dharun.aiqa.pages.SortOption;
import org.testng.annotations.DataProvider;

public final class TestDataProviders {

    private TestDataProviders() {
    }

    /** {scenario label, username, password, expected error message} */
    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        String validPassword = ConfigManager.appPassword();
        return new Object[][]{
                {"unknown username", "invalid_user", validPassword, ExpectedMessages.INVALID_CREDENTIALS},
                {"wrong password", Users.STANDARD.username(), "wrong_password", ExpectedMessages.INVALID_CREDENTIALS},
                {"empty username", "", validPassword, ExpectedMessages.USERNAME_REQUIRED},
                {"empty password", Users.STANDARD.username(), "", ExpectedMessages.PASSWORD_REQUIRED}
        };
    }

    @DataProvider(name = "sortOptions")
    public static Object[][] sortOptions() {
        return new Object[][]{
                {SortOption.NAME_A_TO_Z},
                {SortOption.NAME_Z_TO_A},
                {SortOption.PRICE_LOW_TO_HIGH},
                {SortOption.PRICE_HIGH_TO_LOW}
        };
    }

    /** {scenario label, first name, last name, postal code, expected error message} */
    @DataProvider(name = "invalidCheckoutForms")
    public static Object[][] invalidCheckoutForms() {
        return new Object[][]{
                {"missing first name", "", "Tester", "641001", ExpectedMessages.FIRST_NAME_REQUIRED},
                {"missing last name", "Dharun", "", "641001", ExpectedMessages.LAST_NAME_REQUIRED},
                {"missing postal code", "Dharun", "Tester", "", ExpectedMessages.POSTAL_CODE_REQUIRED}
        };
    }
}
