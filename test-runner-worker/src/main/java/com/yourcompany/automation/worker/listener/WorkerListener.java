package com.yourcompany.automation.worker.listener;

import com.yourcompany.automation.worker.executor.TestExecutor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class WorkerListener {

    private final TestExecutor testExecutor;

    @Autowired
    public WorkerListener(TestExecutor testExecutor) {
        this.testExecutor = testExecutor;
    }

    // Listens for the generic Map payload sent by the API
    @RabbitListener(queues = "test.run.queue")
    public void handleTestRun(Map<String, Object> jobPayload) {

        Long runId = ((Number) jobPayload.get("runId")).longValue();

        System.out.println("\n[Listener] Job received: " + runId + " - Delegating to Executor...");

        // Delegate the core execution to the TestExecutor
        testExecutor.executeTests(jobPayload);
    }
}