package com.yourcompany.automation.worker.listener; // Ensure correct package

import lombok.extern.slf4j.Slf4j;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Implements TestNG's IRetryAnalyzer to automatically retry failed tests.
 * This helps mitigate intermittent failures (flakiness). (PB7)
 */
@Slf4j
public class RetryAnalyzer implements IRetryAnalyzer {

    // Define the maximum number of times to retry a failed test
    private static final int MAX_RETRY_COUNT = 2; // Retry failed tests up to 2 times (total 3 attempts)
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        // Check if the test failed and if we haven't exceeded the max retry count
        if (!result.isSuccess() && retryCount < MAX_RETRY_COUNT) {
            log.warn("Retrying test '{}' for the {} time due to failure.",
                    result.getMethod().getMethodName(), retryCount + 1);
            retryCount++; // Increment the counter for the next potential retry
            result.setStatus(ITestResult.SKIP); // Mark the current failed attempt as skipped in reports
            return true; // Tell TestNG to retry the test
        } else {
            // If the test passed, or we've used all retries, don't retry again
            if (!result.isSuccess()) {
                log.error("Test '{}' failed after {} retries.", result.getMethod().getMethodName(), MAX_RETRY_COUNT);
            }
            retryCount = 0; // Reset counter for the next @Test method
            return false; // Tell TestNG not to retry
        }
    }
}