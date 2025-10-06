package com.yourcompany.automation.worker.listener;

// REMOVED: import com.yourcompany.automation.api.dto.TestRunJob;
import com.yourcompany.automation.worker.executor.TestExecutor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
// NEW IMPORTS FOR GENERIC PAYLOAD
import java.util.Map;

@Component
public class WorkerListener {

    private final TestExecutor testExecutor;

    @Autowired
    public WorkerListener(TestExecutor testExecutor) {
        this.testExecutor = testExecutor;
    }

    // FIX: Method signature changed to receive generic Map payload
    @RabbitListener(queues = "test.run.queue")
    public void handleTestRun(Map<String, Object> jobPayload) {

        // Extract required data from the Map for logging and execution
        Long runId = ((Number) jobPayload.get("runId")).longValue();

        System.out.println("\n[Listener] Job received: " + runId + " - Delegating to Executor...");

        // Delegate the core execution to the TestExecutor
        // NOTE: The TestExecutor must also be updated to accept Map<String, Object>
        testExecutor.executeTests(jobPayload);
    }
}