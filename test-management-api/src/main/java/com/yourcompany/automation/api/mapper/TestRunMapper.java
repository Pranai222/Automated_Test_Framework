package com.yourcompany.automation.api.mapper;

import com.yourcompany.automation.api.common.RunStatus;
import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import org.springframework.stereotype.Component; // <-- THIS IS THE FIX

import java.time.LocalDateTime;

/**
 * Maps between API Models (DTOs) and Database Entities.
 * Marked as @Component so Spring can inject it into services.
 */
@Component // <-- THIS IS THE FIX
public class TestRunMapper {

    /**
     * Converts a database Entity into an API Model (DTO).
     */
    public com.yourcompany.automation.api.model.TestRun toModel(TestRun entity) {
        if (entity == null) {
            return null;
        }

        com.yourcompany.automation.api.model.TestRun model = new com.yourcompany.automation.api.model.TestRun();

        model.setId(entity.getId());
        model.setStatus(entity.getStatus());
        model.setTags(entity.getTags());
        model.setEnvironment(entity.getEnvironment());
        model.setScheduledAt(entity.getScheduledAt());
        model.setStartedAt(entity.getStartedAt());
        model.setFinishedAt(entity.getFinishedAt());
        model.setTotalTests(entity.getTotalTests());
        model.setPassedTests(entity.getPassedTests());
        model.setFailedTests(entity.getFailedTests());
        model.setReportUrl(entity.getReportUrl());

        return model;
    }

    /**
     * Converts an initial TestRunRequest (from the user) into a new database Entity.
     */
    public TestRun requestToEntity(TestRunRequest request) {
        if (request == null) {
            return null;
        }

        TestRun entity = new TestRun();

        // Set initial values from the request
        entity.setTags(String.join(",", request.getTags())); // Convert list to comma-separated string
        entity.setEnvironment(request.getEnvironment());

        // Set default values for a new run
        entity.setStatus(RunStatus.SCHEDULED);
        entity.setScheduledAt(LocalDateTime.now());
        entity.setTotalTests(0);
        entity.setPassedTests(0);
        entity.setFailedTests(0);

        return entity;
    }
}