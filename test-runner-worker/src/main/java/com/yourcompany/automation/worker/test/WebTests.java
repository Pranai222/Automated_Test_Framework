package com.yourcompany.automation.worker.test;

import com.yourcompany.automation.worker.executor.DriverFactory;
import com.yourcompany.automation.worker.listener.RetryAnalyzer; // Ensure this import is present
import io.qameta.allure.*; // Import necessary Allure annotations
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Parameters; // Import TestNG Parameters
import org.testng.annotations.Test;

/**
 * Sample Web UI tests using Selenium and TestNG.
 */
@Slf4j
@Epic("Web Application Tests") // Allure Epic
@Feature("Home Page Feature") // Allure Feature
public class WebTests {

    // Example Test 1: Verify Page Title (Belongs to "smoke" group)
    @Test(groups = {"smoke", "ui"}, description = "Verify Home Page Title", retryAnalyzer = RetryAnalyzer.class)
    @Description("Test Description: Loads the home page and verifies its title.")
    @Story("Home Page Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Parameters({"browserType"}) // <-- FIX: Tell TestNG to inject this parameter
    public void verifyHomePageTitle(String browserType) {
        log.info("Executing smoke test: verifyHomePageTitle on {}", browserType.toUpperCase());
        WebDriver driver = DriverFactory.getDriver(browserType); // Get driver for this thread

        try {
            driver.get("https://www.google.com"); // Use a reliable site for testing
            String actualTitle = driver.getTitle();
            String expectedTitle = "Google";
            log.info("Page title: {}", actualTitle);
            Assert.assertEquals(actualTitle, expectedTitle, "Page title mismatch!");
            log.info("Test verifyHomePageTitle PASSED");

        } catch (Exception e) {
            log.error("Exception during verifyHomePageTitle", e);
            // Take screenshot on failure (example, improve with listener later)
            // AllureTestNg listener might handle this automatically if configured
            Assert.fail("Test failed due to exception: " + e.getMessage());
        }
        // Driver quit is handled by the TestResultListener
    }

    // Example Test 2: Verify Link Presence (Belongs to "regression" group)
    @Test(groups = {"regression", "ui"}, description = "Verify Docs Link Presence", retryAnalyzer = RetryAnalyzer.class)
    @Description("Test Description: Checks if a specific link exists on the page.")
    @Story("Link Validation")
    @Severity(SeverityLevel.NORMAL)
    @Parameters({"browserType"}) // <-- FIX: Tell TestNG to inject this parameter
    public void verifyDocsLinkPresent(String browserType) {
        log.info("Executing regression test: verifyDocsLinkPresent on {}", browserType.toUpperCase());
        WebDriver driver = DriverFactory.getDriver(browserType); // Get driver for this thread

        try {
            driver.get("https://www.google.com"); // Use a reliable site
            // Example: Check if the "Gmail" link exists
            WebElement gmailLink = driver.findElement(By.linkText("Gmail"));
            Assert.assertTrue(gmailLink.isDisplayed(), "Gmail link not found or not displayed!");
            log.info("Test verifyDocsLinkPresent PASSED");

        } catch (Exception e) {
            log.error("Exception during verifyDocsLinkPresent", e);
            Assert.fail("Test failed due to exception: " + e.getMessage());
        }
        // Driver quit is handled by the TestResultListener
    }
}