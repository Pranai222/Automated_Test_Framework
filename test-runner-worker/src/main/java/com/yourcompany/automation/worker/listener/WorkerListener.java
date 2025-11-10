package com.yourcompany.automation.worker.listener;

import com.yourcompany.automation.worker.executor.TestExecutionManager;
import com.yourcompany.automation.worker.model.TestRunRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class WorkerListener {

    private final TestExecutionManager testExecutionManager;

    @Autowired
    public WorkerListener(TestExecutionManager testExecutionManager) {
        this.testExecutionManager = testExecutionManager;
    }

    @RabbitListener(queues = "test.execution.queue")
    public void receiveMessage(@Payload TestRunRequest request) {
        process("MAIN QUEUE", request);
    }

    @RabbitListener(queues = "test.new.execution.queue")
    public void receiveMessageFromNewQueue(@Payload TestRunRequest request) {
        process("NEW QUEUE", request);
    }

    @RabbitListener(queues = "test.api.execution.queue")
    public void receiveMessageFromApiQueue(@Payload TestRunRequest request) {
        process("API QUEUE", request);
    }

    @RabbitListener(queues = "test.db.execution.queue")
    public void receiveMessageFromDbQueue(@Payload TestRunRequest request) {
        process("DB QUEUE", request);
    }

    private void process(String queueType, TestRunRequest request) {
        if (request == null || request.getRunId() == null) {
            log.error("[{}] Invalid message received.", queueType);
            return;
        }

        log.info("[{}] Received Run ID: {} - Tags: {}", queueType, request.getRunId(), request.getTags());

        try {
            testExecutionManager.runTests(request);
            log.info("[{}] Successfully completed Run ID: {}", queueType, request.getRunId());
        } catch (Exception e) {
            log.error("[{}] Error while processing Run ID {}: {}", queueType, request.getRunId(), e.getMessage(), e);
        }
    }
}
