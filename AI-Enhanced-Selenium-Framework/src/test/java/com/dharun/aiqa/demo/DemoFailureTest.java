package com.dharun.aiqa.demo;

import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.listeners.TestListener;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.time.Duration;

/** Deliberate failures to prove the AI pipeline. Not part of the regression suite. */
@Listeners(TestListener.class)
public class DemoFailureTest extends BaseTest {

    @Test(description = "Intentional assertion failure")
    public void demoAssertionFailure() {
        Assert.assertEquals(loginAsStandardUser().getCartBadgeCount(), 5,
                "DEMO: intentional failure (the cart is actually empty)");
    }

    @Test(description = "Intentional locator failure")
    public void demoLocatorFailure() {
        new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("user-nme")));   // typo on purpose
    }
}