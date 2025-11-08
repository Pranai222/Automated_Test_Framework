package com.yourcompany.automation.worker.test; // FIX: Changed 'tests' to 'test'

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * A sample TestNG class that simulates real automation tests
 * using Allure annotations, necessary to generate Allure raw results.
 */
@Epic("Test Management Automation")
@Feature("User Authentication and Search")
public class SampleTests {

    @Test(description = "Verify successful user login process")
    public void successfulLoginTest() {
        // Step 1: Navigate to login page
        performStep("Navigate to the login page");
        // Step 2: Enter credentials
        performStep("Enter valid username and password");
        // Step 3: Click login button
        performStep("Click the login button");

        // Final assertion
        Assert.assertTrue(true, "Login should be successful.");
    }

    @Test(description = "Verify product search functionality")
    public void productSearchTest() {
        performStep("Input search query 'laptop'");
        performStep("Click search button");
        // Simulate a failure for diversity in the report
        Assert.assertFalse(true, "Search results validation failed: Not enough results displayed.");
    }

    @Test(description = "Verify API Checkout with Allure Steps")
    public void apiCheckoutTest() {
        performStep("Add item to cart via API");
        performStep("Verify cart contents");
        Assert.assertTrue(true, "API checkout completed successfully.");
    }

    @Step("Automation Step: {stepName}")
    private void performStep(String stepName) {
        // Placeholder for real automation code (e.g., REST-Assured or database checks)
        System.out.println("  -> Executing Step: " + stepName);
    }
}
