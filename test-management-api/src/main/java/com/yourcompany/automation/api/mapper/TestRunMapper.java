package com.yourcompany.automation.api.mapper;

import com.yourcompany.automation.api.common.RunStatus;
import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Responsible for mapping between Entity <-> DTO (Model) <-> Request.
 * Ensures consistent data transfer between database, backend API, and UI.
 */
@Component
public class TestRunMapper {

    /**
     * Converts a database Entity into an API Model (DTO) for frontend consumption.
     */
    public com.yourcompany.automation.api.model.TestRun toModel(TestRun entity) {
        if (entity == null) {
            return null;
        }

        com.yourcompany.automation.api.model.TestRun model = new com.yourcompany.automation.api.model.TestRun();

        model.setId(entity.getId());
        model.setTags(entity.getTags());
        model.setEnvironment(entity.getEnvironment());
        model.setStatus(entity.getStatus());
        model.setScheduledAt(entity.getScheduledAt());
        model.setStartedAt(entity.getStartedAt());
        model.setFinishedAt(entity.getFinishedAt());
        model.setTotalTests(entity.getTotalTests());
        model.setPassedTests(entity.getPassedTests());
        model.setFailedTests(entity.getFailedTests());
        model.setSkippedTests(entity.getSkippedTests());
        model.setReportUrl(entity.getReportUrl());

        return model;
    }

    /**
     * Converts an API request (user input) into a new database entity.
     * Used when a new test run is created (e.g. /api/runs POST endpoint).
     */
    public TestRun requestToEntity(TestRunRequest request) {
        if (request == null) {
            return null;
        }

        TestRun entity = new TestRun();

        // Map user-provided values
        entity.setTags(String.join(",", request.getTags()));
        entity.setEnvironment(request.getEnvironment());

        // Default system values for new runs
        entity.setStatus(RunStatus.SCHEDULED);
        entity.setScheduledAt(LocalDateTime.now());
        entity.setStartedAt(null);
        entity.setFinishedAt(null);
        entity.setTotalTests(0);
        entity.setPassedTests(0);
        entity.setFailedTests(0);
        entity.setSkippedTests(0);
        entity.setReportUrl(null);

        return entity;
    }

    /**
     * Updates an existing entity with test results (after worker completes a run).
     */
    public void updateEntityWithResults(TestRun entity,
                                        int total,
                                        int passed,
                                        int failed,
                                        int skipped,
                                        String reportUrl,
                                        RunStatus status) {
        entity.setTotalTests(total);
        entity.setPassedTests(passed);
        entity.setFailedTests(failed);
        entity.setSkippedTests(skipped);
        entity.setReportUrl(reportUrl);
        entity.setStatus(status);
        entity.setFinishedAt(LocalDateTime.now());
    }
}
