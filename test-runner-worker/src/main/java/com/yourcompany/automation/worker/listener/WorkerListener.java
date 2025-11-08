package com.yourcompany.automation.worker.listener;

import com.yourcompany.automation.worker.executor.TestExecutionManager;
import com.yourcompany.automation.worker.model.TestRunRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Listens to the RabbitMQ queue for incoming test execution jobs.
 */
@Component
@Slf4j
public class WorkerListener {

    private final TestExecutionManager testExecutionManager;

    @Autowired
    public WorkerListener(TestExecutionManager testExecutionManager) {
        this.testExecutionManager = testExecutionManager;
    }

    /**
     * Receives messages from the test execution queue.
     * Spring AMQP automatically converts the JSON payload to TestRunRequest
     * because we configured the Jackson2JsonMessageConverter.
     *
     * @param request The deserialized job payload.
     */
    @RabbitListener(queues = "${rabbitmq.queue.name:test.execution.queue}") // Use property or default
    public void receiveMessage(@Payload TestRunRequest request) {
        if (request == null || request.getRunId() == null) {
            log.error("Received invalid or incomplete message. Discarding.");
            // Consider sending to a dead-letter queue
            return;
        }

        // --- FIX 2: Removed getProjectName() ---
        log.info("Worker received job for Run ID: {} - Tags: {}",
                request.getRunId(), request.getTags());

        try {
            // Hand off execution to the TestExecutionManager
            testExecutionManager.runTests(request);
            log.info("Successfully completed execution for Run ID: {}", request.getRunId());

        } catch (Exception e) {
            log.error("Fatal error during test execution for Run ID {}: {}", request.getRunId(), e.getMessage(), e);
            // Consider updating the Run status to ERROR via ResultReporter here
            // resultReporter.reportErrorStatus(request.getRunId(), e);
        }
    }
}