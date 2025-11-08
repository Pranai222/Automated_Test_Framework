package com.yourcompany.automation.api.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object to receive the final execution results from the Test Runner Worker.
 */
public class ResultUpdateDTO {

    private String executionStatus;
    private LocalDateTime endTime;
    private Integer totalTests;
    private Integer passedCount;
    private Integer failedCount;
    private String htmlReportLink;

    // --- Getters and Setters (CRITICAL for JSON Deserialization) ---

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