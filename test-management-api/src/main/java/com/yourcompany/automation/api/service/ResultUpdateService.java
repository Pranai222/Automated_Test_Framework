package com.yourcompany.automation.api.service;

// All imports are now aligned to the new package structure
import com.yourcompany.automation.api.common.RunStatus;
import com.yourcompany.automation.api.config.RabbitMQConfig;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.mapper.TestRunMapper; // The Mapper
import com.yourcompany.automation.api.repository.TestRunRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class ResultUpdateService {

    private final TestRunRepository runRepository;
    private final RabbitTemplate rabbitTemplate;
    private final TestRunMapper testRunMapper;

    @Autowired
    public ResultUpdateService(TestRunRepository runRepository, RabbitTemplate rabbitTemplate, TestRunMapper testRunMapper) {
        this.runRepository = runRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.testRunMapper = testRunMapper;
    }

    @Transactional
    // Method returns the MODEL/DTO (com.yourcompany.automation.api.model.TestRun)
    public com.yourcompany.automation.api.model.TestRun scheduleTestRun(TestRunRequest request) {
        log.info("Scheduling new test run for tags: {}", request.getTags());

        TestRun run = testRunMapper.requestToEntity(request); // Use mapper

        TestRun persistedRun = runRepository.save(run);
        log.info("Test Run persisted with ID: {}", persistedRun.getId());

        request.setRunId(persistedRun.getId());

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

        // Use mapper to convert Entity to Model
        return testRunMapper.toModel(persistedRun);
    }

    // THIS IS THE METHOD (LINE 30) WITH THE ERROR
    // It now correctly returns the MODEL/DTO (com.yourcompany.automation.api.model.TestRun)
    public com.yourcompany.automation.api.model.TestRun getRunDetails(Long id) {
        TestRun entity = runRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Run not found: " + id));

        // Use mapper to fix "incompatible types" error
        return testRunMapper.toModel(entity);
    }

    @Transactional
    // Method returns the MODEL/DTO (com.yourcompany.automation.api.model.TestRun)
    public com.yourcompany.automation.api.model.TestRun updateRunStatus(Long id, RunStatusUpdateRequest updateRequest) {
        Optional<TestRun> runOptional = runRepository.findById(id);

        if (!runOptional.isPresent()) { // Java 8 compatible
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

        TestRun updatedRun = runRepository.save(run);

        // Use mapper to convert Entity to Model
        return testRunMapper.toModel(updatedRun);
    }
}

