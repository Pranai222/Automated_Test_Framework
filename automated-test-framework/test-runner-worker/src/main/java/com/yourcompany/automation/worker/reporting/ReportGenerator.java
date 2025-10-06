package com.yourcompany.automation.worker.reporting;

import com.yourcompany.automation.api.dto.TestRunJob;
import org.springframework.stereotype.Component;

@Component
public class ReportGenerator {

    /**
     * Simulates generating HTML and JUnit reports based on test results.
     * @param job The completed test job data.
     * @return The path/link to the generated report file.
     */
    public String generate(TestRunJob job) {

        // --- Simulate Report File Paths (PB4: Reports in HTML, JUnit formats) ---
        String reportPath = String.format("reports/%d_%s_HTML.html",
                job.getRunId(), job.getProjectName());

        System.out.println("[Reporter] ***************************************");
        System.out.println("[Reporter] Generating HTML/JUnit reports for Run ID: " + job.getRunId());

        // Simulates saving failure artifacts (screenshots, logs)
        System.out.println("[Reporter] Saved failure screenshots and logs.");

        System.out.println("[Reporter] Report SAVED to: " + reportPath);
        System.out.println("[Reporter] ***************************************");

        // Returns the link that would be stored in the database
        return reportPath;
    }
}