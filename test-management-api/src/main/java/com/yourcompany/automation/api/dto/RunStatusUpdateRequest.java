package com.yourcompany.automation.api.dto;

import com.yourcompany.automation.api.common.RunStatus;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Data Transfer Object sent by the Worker to the API's PUT /api/runs/{id}/status endpoint
 * to update the final test execution results (PB4, PB5).
 */
@Data
public class RunStatusUpdateRequest {
    private RunStatus status;
    private LocalDateTime finishedAt = LocalDateTime.now();
    private Integer totalTests;
    private Integer passedTests;
    private Integer failedTests;
    private String reportUrl;
}
