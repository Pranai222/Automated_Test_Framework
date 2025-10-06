package com.yourcompany.automation.worker.executor;

import com.yourcompany.automation.worker.reporting.ReportGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.Map;

@Component
public class TestExecutor {

    private final ReportGenerator reportGenerator;

    @Autowired
    public TestExecutor(ReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
    }

    // FIX: Method signature receives generic Map payload (Sprint 2 fix)
    public void executeTests(Map<String, Object> jobPayload) {

        // Extract required values from the Map
        Long runId = ((Number) jobPayload.get("runId")).longValue();
        String projectName = (String) jobPayload.get("projectName");

        // CRITICAL FIX: ExecutorService is created here to ensure reusability for every job.
        ExecutorService executorService = Executors.newFixedThreadPool(4);

        System.out.println("\n--- Starting PARALLEL EXECUTION for Run ID: " + runId + " ---");

        // 1. Submit Tasks to the Thread Pool (PB3: Parallel Execution)
        executorService.submit(new TestTask(runId, "API_CHECKOUT_TEST", 3000));
        executorService.submit(new TestTask(runId, "WEB_LOGIN_TEST", 5000));
        executorService.submit(new TestTask(runId, "API_SEARCH_TEST", 2000));

        // 2. Gracefully Shut Down and Wait for Completion
        executorService.shutdown();
        try {
            if (executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("--- Execution CONCURRENCY COMPLETE for Run ID: " + runId + " ---");
            } else {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // 3. Trigger Report Generation (PB4)
        String reportLink = reportGenerator.generate(jobPayload);
        System.out.println("[Executor] Report generated successfully: " + reportLink);
    }

    // Private inner Runnable class (TestTask)
    private static class TestTask implements Runnable {
        private final Long runId;
        private final String testName; // <--- This is the correct field name
        private final long duration;

        public TestTask(Long runId, String testName, long duration) {
            // FIX: Correct assignment of parameters
            this.runId = runId;
            this.testName = testName; // <--- The assignment is now correct
            this.duration = duration;
        }

        @Override
        public void run() {
            String threadName = Thread.currentThread().getName();

            // Fix: Synchronous output
            synchronized (System.out) {
                System.out.printf("[%s] Starting task '%s' (Run: %d) for %dms...\n", threadName, testName, runId, duration);
                System.out.flush();
            }

            try {
                Thread.sleep(duration);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            synchronized (System.out) {
                System.out.printf("[%s] Finished task '%s'.\n", threadName, testName);
                System.out.flush();
            }
        }
    }
}