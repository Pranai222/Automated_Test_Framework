package com.yourcompany.automation.worker.common;

/**
 * Represents the possible execution statuses of a test run.
 * (Mirrors the enum in the API module)
 */
public enum RunStatus {
    SCHEDULED,
    RUNNING,
    COMPLETED,
    FAILED,
    ERROR,
    SKIPPED // Added for cases where tests are skipped
}
