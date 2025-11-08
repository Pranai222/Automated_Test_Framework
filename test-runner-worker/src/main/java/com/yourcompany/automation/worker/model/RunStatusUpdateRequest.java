package com.yourcompany.automation.worker.model; // Ensure correct package

import com.yourcompany.automation.worker.common.RunStatus; // Import RunStatus from worker's common package
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) used by the Worker to send final status updates
 * back to the Test Management API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunStatusUpdateRequest {

    private RunStatus status;
    private int totalTests;
    private int passedTests;
    private int failedTests;
    // Skipped tests might be inferred API side or added here if needed
    private LocalDateTime finishedAt;
    private String reportUrl; // URL where the generated report can be accessed (e.g., S3 link)

}