package com.yourcompany.automation.api.model;

import com.yourcompany.automation.api.common.RunStatus;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) for a TestRun.
 * This is the "Model" object returned by the API to the client.
 * It is distinct from the database Entity.
 * This file contains the 'setScheduledAt' method (via @Data) that your mapper needs.
 */
@Data
public class TestRun {
    private Long id;
    private LocalDateTime scheduledAt; // <-- This field provides the missing method
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private RunStatus status;
    private String tags;
    private String environment;
    private Integer totalTests;
    private Integer passedTests;
    private Integer failedTests;
    private String reportUrl;
}

