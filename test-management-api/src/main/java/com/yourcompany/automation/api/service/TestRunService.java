package com.yourcompany.automation.api.service;

import com.yourcompany.automation.api.common.RunStatus;
import com.yourcompany.automation.api.config.RabbitMQConfig;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.repository.TestRunRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic for scheduling and managing test execution status (PB1, PB5).
 */
@Service
@Slf4j
public class TestRunService {

    private final TestRunRepository runRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public TestRunService(TestRunRepository runRepository, RabbitTemplate rabbitTemplate) {
        this.runRepository = runRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Schedules a new test run: saves metadata and queues the job.
     * @param request The user's requested job configuration.
     * @return The persisted TestRun entity.
     */
    @Transactional
    public TestRun scheduleTestRun(TestRunRequest request) {
        log.info("Scheduling new test run for tags: {}", request.getTags());

        // 1. Create and Persist Initial Run Metadata
        TestRun run = new TestRun();
        run.setTags(request.getTags().stream().collect(Collectors.joining(",")));
        run.setEnvironment(request.getEnvironment());
        run.setStatus(RunStatus.SCHEDULED);

        TestRun persistedRun = runRepository.save(run);
        log.info("Test Run persisted with ID: {}", persistedRun.getId());

        // 2. Update the request object with the new unique ID
        request.setRunId(persistedRun.getId());

        // 3. Queue the Job
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY,
                    request
            );
            log.info("Test Run (ID: {}) successfully queued for execution.", persistedRun.getId());
        } catch (Exception e) {
            persistedRun.setStatus(RunStatus.ERROR);
            runRepository.save(persistedRun);
            log.error("Failed to queue test run {}.", persistedRun.getId(), e);
            throw new RuntimeException("Messaging failed, check RabbitMQ connection.", e);
        }

        return persistedRun;
    }

    /**
     * Returns all test runs for dashboard display.
     */
    public List<TestRun> getAllRuns() {
        return runRepository.findAll();
    }

    /**
     * Finds a TestRun entity by ID.
     */
    public TestRun getRunDetails(Long id) {
        return runRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Run not found: " + id));
    }

    /**
     * Worker calls this to update the final status and reporting metrics.
     */
    @Transactional
    public TestRun updateRunStatus(Long id, RunStatusUpdateRequest updateRequest) {
        Optional<TestRun> runOptional = runRepository.findById(id);

        if (!runOptional.isPresent()) {
            throw new RuntimeException("Test Run not found for update: " + id);
        }

        TestRun run = runOptional.get();

        log.info("Updating status for Run ID {} from {} to {}",
                id, run.getStatus(), updateRequest.getStatus());

        run.setStatus(updateRequest.getStatus());
        run.setFinishedAt(updateRequest.getFinishedAt());
        run.setTotalTests(updateRequest.getTotalTests());
        run.setPassedTests(updateRequest.getPassedTests());
        run.setFailedTests(updateRequest.getFailedTests());
        run.setReportUrl(updateRequest.getReportUrl());

        return runRepository.save(run);
    }
}
