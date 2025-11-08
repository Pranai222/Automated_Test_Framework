package com.yourcompany.automation.worker.model;

import java.io.Serializable;

/**
 * Data Transfer Object (DTO) for a test execution job.
 * This class MUST be an exact structural match to the TestRunJob DTO
 * in the 'test-management-api' module for successful RabbitMQ JSON
 * deserialization.
 */
public class TestRunJob implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long runId;
    private String projectName;
    private String testTag; // Used to filter tests (e.g., 'Regression', 'Smoke')

    public TestRunJob() {
        // Default constructor for deserialization
    }

    public TestRunJob(Long runId, String projectName, String testTag) {
        this.runId = runId;
        this.projectName = projectName;
        this.testTag = testTag;
    }

    // --- Getters and Setters (CRITICAL for Jackson Deserialization) ---
    public Long getRunId() { return runId; }
    public void setRunId(Long runId) { this.runId = runId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getTestTag() { return testTag; }
    public void setTestTag(String testTag) { this.testTag = testTag; }

    @Override
    public String toString() {
        return "TestRunJob{" +
                "runId=" + runId +
                ", projectName='" + projectName + '\'' +
                ", testTag='" + testTag + '\'' +
                '}';
    }
}