package com.yourcompany.automation.api.common;

/**
 * Defines the possible states of a test execution run (PB5).
 */
public enum RunStatus {
    SCHEDULED,          // Job created by API, waiting in queue
    RUNNING,            // Worker has consumed the job and started execution
    COMPLETED,          // Execution finished successfully (regardless of test results)
    FAILED,             // Execution finished, but tests failed
    ERROR               // System/infrastructure error (e.g., Worker crash)
}
