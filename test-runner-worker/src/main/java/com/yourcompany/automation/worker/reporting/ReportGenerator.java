package com.yourcompany.automation.worker.reporting;

// REMOVED: import com.yourcompany.automation.api.dto.TestRunJob;
import org.springframework.stereotype.Component;
import java.util.Map; // NEW IMPORT FOR GENERIC PAYLOAD

@Component
public class ReportGenerator {

    /**
     * Simulates generating reports using the generic Map payload.
     * @param jobPayload The generic Map containing the job data (runId, projectName).
     * @return The path/link to the generated report file.
     */
    // FIX: Method signature changed to receive generic Map payload
    public String generate(Map<String, Object> jobPayload) {

        // Extract required values from the Map
        Long runId = ((Number) jobPayload.get("runId")).longValue();
        String projectName = (String) jobPayload.get("projectName");

        // --- Simulate Report File Paths (PB4) ---
        String reportPath = String.format("reports/%d_%s_HTML.html",
                runId, projectName);

        System.out.println("[Reporter] ***************************************");
        System.out.println("[Reporter] Generating HTML/JUnit reports for Run ID: " + runId);

        System.out.println("[Reporter] Saved failure screenshots and logs.");
        System.out.println("[Reporter] Report SAVED to: " + reportPath);
        System.out.println("[Reporter] ***************************************");

        return reportPath;
    }
}