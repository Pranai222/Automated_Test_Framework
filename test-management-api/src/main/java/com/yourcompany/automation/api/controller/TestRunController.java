package com.yourcompany.automation.api.controller;

import com.yourcompany.automation.api.entity.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.service.TestRunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

/**
 * RESTful API for managing test runs (PB1).
 * Exposes endpoints to start/stop/query test runs and receive status updates.
 */
@RestController
@RequestMapping("/api/runs")
@Slf4j
public class TestRunController {

    private final TestRunService testRunService;

    @Autowired
    public TestRunController(TestRunService testRunService) {
        this.testRunService = testRunService;
    }

    /**
     * Schedules a new test run. (PB1)
     * POST /api/runs
     */
    @PostMapping
    public ResponseEntity<TestRun> scheduleTestRun(@RequestBody TestRunRequest request) {
        log.info("Received request to schedule test run: {}", request);
        try {
            TestRun run = testRunService.scheduleTestRun(request);
            return new ResponseEntity<>(run, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error during test run scheduling.", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Queries details for a specific test run. (PB5)
     * GET /api/runs/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TestRun> getRunDetails(@PathVariable Long id) {
        try {
            TestRun run = testRunService.getRunDetails(id);
            return ResponseEntity.ok(run);
        } catch (RuntimeException e) {
            log.warn("Test Run not found for ID: {}", id);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Endpoint for the Worker to update the execution status and results (PB5, PB4).
     * PUT /api/runs/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<TestRun> updateRunStatus(@PathVariable Long id,
                                                   @RequestBody RunStatusUpdateRequest updateRequest) {
        log.info("Received status update for Run ID {} to status: {}", id, updateRequest.getStatus());
        try {
            TestRun run = testRunService.updateRunStatus(id, updateRequest);
            return ResponseEntity.ok(run);
        } catch (RuntimeException e) {
            log.error("Failed to update status for Run ID {}.", id, e);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
