package com.yourcompany.automation.worker.reporting;

import com.yourcompany.automation.worker.model.TestRunJob; // NEW IMPORT
import org.springframework.stereotype.Component;

/**
 * Handles the generation of the final Allure HTML report from the raw
 * results produced by the TestExecutor.
 */
@Component
public class ReportGenerator {

    /**
     * Simulates the invocation of the Allure CLI to produce the final HTML report.
     * In a real system, this would execute an external command.
     * @param jobPayload The job data.
     * @param allureResultsDir The directory containing the raw Allure JSON files.
     * @return The link to the final HTML report.
     */
    public String generate(TestRunJob jobPayload, String allureResultsDir) {

        Long runId = jobPayload.getRunId();
        String projectName = jobPayload.getProjectName();

        // --- Simulate Allure Report Generation Steps ---
        System.out.println("[Reporter] ***************************************");
        System.out.println("[Reporter] 1. Allure raw results directory: " + allureResultsDir);
        System.out.println("[Reporter] 2. INVOKING Allure CLI to generate HTML from raw data...");
        // Real command example: Runtime.getRuntime().exec("allure generate " + allureResultsDir + " -o target/allure-report --clean");
        System.out.println("[Reporter] 3. Allure HTML Report successfully generated.");

        // --- Simulate Report File Paths ---
        // Final report link points to where the static HTML report would be served
        String reportPath = String.format("http://report-server:80/reports/%d_%s_ALLURE/index.html",
                runId, projectName);

        System.out.println("[Reporter] Report SAVED to: " + reportPath);
        System.out.println("[Reporter] ***************************************");

        return reportPath;
    }
}
