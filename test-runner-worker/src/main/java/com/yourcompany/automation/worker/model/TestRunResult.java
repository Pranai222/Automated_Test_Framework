package com.yourcompany.automation.worker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO to send the final test execution results back to the Test Management API.
 */
public class TestRunResult implements Serializable {
    private static final long serialVersionUID = 1L;

    // Fields match the updateable fields of the TestRun entity on the API side
    private String executionStatus;
    private LocalDateTime endTime;
    private Integer totalTests;
    private Integer passedCount;
    private Integer failedCount;
    private String htmlReportLink;

    public TestRunResult() {
        this.endTime = LocalDateTime.now(); // Set the completion time immediately
    }

    // --- Getters and Setters (CRITICAL for JSON Serialization) ---
    public String getExecutionStatus() { return executionStatus; }
    public void setExecutionStatus(String executionStatus) { this.executionStatus = executionStatus; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getTotalTests() { return totalTests; }
    public void setTotalTests(Integer totalTests) { this.totalTests = totalTests; }
    public Integer getPassedCount() { return passedCount; }
    public void setPassedCount(Integer passedCount) { this.passedCount = passedCount; }
    public Integer getFailedCount() { return failedCount; }
    public void setFailedCount(Integer failedCount) { this.failedCount = failedCount; }
    public String getHtmlReportLink() { return htmlReportLink; }
    public void setHtmlReportLink(String htmlReportLink) { this.htmlReportLink = htmlReportLink; }
}