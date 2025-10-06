package com.yourcompany.automation.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_runs")
public class TestRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String projectName;

    @Column(nullable = false)
    private String executionStatus; // e.g., SCHEDULED, RUNNING, COMPLETED

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    // Reporting Fields (Used by ReportGenerator)
    private Integer totalTests = 0;
    private Integer passedCount = 0;
    private Integer failedCount = 0;
    private String htmlReportLink;

    // Constructors
    public TestRun() {
        this.startTime = LocalDateTime.now();
        this.executionStatus = "SCHEDULED";
    }

    public TestRun(String projectName) {
        this();
        this.projectName = projectName;
    }

    // --- Getters and Setters (All are CRITICAL for JPA/Service) ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getExecutionStatus() { return executionStatus; }
    public void setExecutionStatus(String executionStatus) { this.executionStatus = executionStatus; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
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