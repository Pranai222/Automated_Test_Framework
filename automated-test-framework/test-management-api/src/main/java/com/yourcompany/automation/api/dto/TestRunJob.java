package com.yourcompany.automation.api.dto;

import java.io.Serializable;

public class TestRunJob implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long runId;
    private String projectName;
    private String testTag;

    public TestRunJob() {}
    public TestRunJob(Long runId, String projectName, String testTag) {
        this.runId = runId;
        this.projectName = projectName;
        this.testTag = testTag;
    }

    // --- Getters and Setters (MUST be present for all three fields) ---
    public Long getRunId() { return runId; }
    public void setRunId(Long runId) { this.runId = runId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getTestTag() { return testTag; }
    public void setTestTag(String testTag) { this.testTag = testTag; }
}