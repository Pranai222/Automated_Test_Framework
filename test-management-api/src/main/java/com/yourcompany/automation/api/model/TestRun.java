package com.yourcompany.automation.api.model;

import com.yourcompany.automation.api.common.RunStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) for exposing Test Run details via API.
 * This is distinct from the Entity class — used to control JSON response fields.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRun {

    private Long id;

    private String tags;
    private String environment;

    private RunStatus status;

    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    private Integer totalTests;
    private Integer passedTests;
    private Integer failedTests;

    // Optional for skipped tests (if needed)
    private Integer skippedTests;

    private String reportUrl;

    // Computed field (not stored in DB) — used only in JSON
    public Integer getSuccessRate() {
        if (totalTests != null && totalTests > 0 && passedTests != null) {
            return (int) ((passedTests * 100.0) / totalTests);
        }
        return null;
    }
}
