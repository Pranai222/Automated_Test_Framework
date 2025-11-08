package com.yourcompany.automation.worker.listener;

// --- THIS IS THE FIX ---
import com.yourcompany.automation.worker.common.RunStatus; // Import the RunStatus enum
import com.yourcompany.automation.worker.executor.DriverFactory;
import com.yourcompany.automation.worker.service.ResultReporter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.testng.*;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Custom TestNG listener to capture test results, aggregate counts,
 * clean up WebDriver instances, and trigger the final report update.
 */
@Component
@Slf4j
public class TestResultListener implements ISuiteListener, ITestListener {

    private final AtomicInteger totalTests = new AtomicInteger(0);
    private final AtomicInteger passedTests = new AtomicInteger(0);
    private final AtomicInteger failedTests = new AtomicInteger(0);
    private final AtomicInteger skippedTests = new AtomicInteger(0);

    private static final ThreadLocal<Long> currentRunId = new ThreadLocal<>();

    private final ResultReporter resultReporter;

    @Autowired
    public TestResultListener(ResultReporter resultReporter) {
        this.resultReporter = resultReporter;
    }

    public static void setCurrentRunId(Long runId) {
        currentRunId.set(runId);
    }

    @Override
    public void onStart(ISuite suite) {
        log.info("Starting Test Suite: {}", suite.getName());
        totalTests.set(0);
        passedTests.set(0);
        failedTests.set(0);
        skippedTests.set(0);
        Long runId = currentRunId.get();
        if (runId == null) {
            log.error("Run ID was not set before suite start!");
        } else {
            log.info("Listener associated with Run ID: {}", runId);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        Long runId = currentRunId.get();
        log.info("Finished Test Suite: {}. Aggregated Results - Total: {}, Passed: {}, Failed: {}, Skipped: {}",
                suite.getName(), totalTests.get(), passedTests.get(), failedTests.get(), skippedTests.get());

        if (runId != null) {
            resultReporter.reportFinalStatus(
                    runId,
                    determineFinalStatus(),
                    totalTests.get(),
                    passedTests.get(),
                    failedTests.get(),
                    LocalDateTime.now(),
                    null // Placeholder for report URL
            );
        } else {
            log.error("Cannot report final status because Run ID is missing!");
        }
        currentRunId.remove();
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.debug("Starting test method: {}", result.getMethod().getMethodName());
        totalTests.incrementAndGet();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("Test PASSED: {}", result.getMethod().getMethodName());
        passedTests.incrementAndGet();
        cleanupDriver();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("Test FAILED: {}", result.getMethod().getMethodName(), result.getThrowable());
        failedTests.incrementAndGet();
        cleanupDriver();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("Test SKIPPED: {}", result.getMethod().getMethodName());
        skippedTests.incrementAndGet();
        cleanupDriver();
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        onTestFailure(result);
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        onTestFailure(result);
    }

    private void cleanupDriver() {
        DriverFactory.quitDriver();
    }

    private RunStatus determineFinalStatus() {
        if (failedTests.get() > 0) {
            return RunStatus.FAILED;
        } else if (passedTests.get() > 0 && skippedTests.get() == 0) {
            return RunStatus.COMPLETED;
        } else if (passedTests.get() == 0 && failedTests.get() == 0 && skippedTests.get() > 0) {
            // If only skipped tests ran, mark as SKIPPED or ERROR depending on logic
            return RunStatus.SKIPPED;
        } else if (totalTests.get() == 0) {
            // No tests were run (e.g., filter excluded everything)
            return RunStatus.COMPLETED; // Or perhaps ERROR/SKIPPED
        }
        else {
            // Mix of passed and skipped
            return RunStatus.COMPLETED;
        }
    }

    public void forceFinalizeAndReport(Long runId, Throwable cause) {
        if (runId != null) {
            log.error("Forcing final status update for Run ID {} due to catastrophic failure.", runId, cause);
            resultReporter.reportFinalStatus(
                    runId,
                    RunStatus.ERROR,
                    totalTests.get(),
                    passedTests.get(),
                    failedTests.get(),
                    LocalDateTime.now(),
                    "TestNG execution failed: " + cause.getMessage()
            );
        }
        currentRunId.remove();
    }
}