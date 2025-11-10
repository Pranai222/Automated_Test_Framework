package com.yourcompany.automation.api.service;

import com.yourcompany.automation.api.common.RunStatus;
import com.yourcompany.automation.api.config.RabbitMQConfig;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.mapper.TestRunMapper;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.repository.TestRunRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ResultUpdateService {

    private final TestRunRepository runRepository;
    private final RabbitTemplate rabbitTemplate;
    private final TestRunMapper testRunMapper;

    @Autowired
    public ResultUpdateService(TestRunRepository runRepository,
                               RabbitTemplate rabbitTemplate,
                               TestRunMapper testRunMapper) {
        this.runRepository = runRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.testRunMapper = testRunMapper;
    }

    // Default Queue
    @Transactional
    public com.yourcompany.automation.api.model.TestRun scheduleTestRun(TestRunRequest request) {
        return publishToQueue(request, RabbitMQConfig.ROUTING_KEY_MAIN, RabbitMQConfig.QUEUE_NAME);
    }

    // New Queue
    @Transactional
    public com.yourcompany.automation.api.model.TestRun scheduleTestRunToNewQueue(TestRunRequest request) {
        return publishToQueue(request, RabbitMQConfig.ROUTING_KEY_NEW, RabbitMQConfig.NEW_QUEUE_NAME);
    }

    // API Queue
    @Transactional
    public com.yourcompany.automation.api.model.TestRun scheduleTestRunToApiQueue(TestRunRequest request) {
        return publishToQueue(request, RabbitMQConfig.ROUTING_KEY_API, RabbitMQConfig.API_QUEUE_NAME);
    }

    // DB Queue
    @Transactional
    public com.yourcompany.automation.api.model.TestRun scheduleTestRunToDbQueue(TestRunRequest request) {
        return publishToQueue(request, RabbitMQConfig.ROUTING_KEY_DB, RabbitMQConfig.DB_QUEUE_NAME);
    }

    // Common logic
    private com.yourcompany.automation.api.model.TestRun publishToQueue(TestRunRequest request, String routingKey, String queueName) {
        log.info("Scheduling test run to queue '{}'", queueName);
        TestRun run = testRunMapper.requestToEntity(request);
        run.setStatus(RunStatus.SCHEDULED);
        TestRun persistedRun = runRepository.save(run);
        request.setRunId(persistedRun.getId());

        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, request);
            log.info("Run ID {} successfully sent to queue '{}'.", persistedRun.getId(), queueName);
        } catch (Exception e) {
            persistedRun.setStatus(RunStatus.ERROR);
            runRepository.save(persistedRun);
            log.error("Failed to send Run ID {} to queue '{}'", persistedRun.getId(), queueName, e);
            throw new RuntimeException("Failed to send to queue: " + queueName, e);
        }

        return testRunMapper.toModel(persistedRun);
    }

    public com.yourcompany.automation.api.model.TestRun getRunDetails(Long id) {
        TestRun entity = runRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Run not found: " + id));
        return testRunMapper.toModel(entity);
    }

    public List<com.yourcompany.automation.api.model.TestRun> getAllRuns() {
        return runRepository.findAll()
                .stream()
                .map(testRunMapper::toModel)
                .collect(Collectors.toList());
    }

    @Transactional
    public com.yourcompany.automation.api.model.TestRun updateRunStatus(Long id, RunStatusUpdateRequest updateRequest) {
        TestRun run = runRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Run not found for update: " + id));
        run.setStatus(updateRequest.getStatus());
        run.setFinishedAt(updateRequest.getFinishedAt());
        run.setTotalTests(updateRequest.getTotalTests());
        run.setPassedTests(updateRequest.getPassedTests());
        run.setFailedTests(updateRequest.getFailedTests());
        run.setReportUrl(updateRequest.getReportUrl());
        TestRun updatedRun = runRepository.save(run);
        return testRunMapper.toModel(updatedRun);
    }
}
