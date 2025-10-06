package com.yourcompany.automation.api.controller;

import com.yourcompany.automation.api.model.TestRun;
import com.yourcompany.automation.api.repository.TestRunRepository; // Required for GET endpoints
import com.yourcompany.automation.api.service.TestRunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/runs")
public class TestRunController {

    private final TestRunService testRunService;
    private final TestRunRepository testRunRepository; // Added for GET endpoints

    @Autowired
    public TestRunController(TestRunService testRunService, TestRunRepository testRunRepository) {
        this.testRunService = testRunService;
        this.testRunRepository = testRunRepository;
    }

    // POST /api/runs (Schedules a new run)
    @PostMapping
    public ResponseEntity<TestRun> scheduleTestRun(@RequestParam String projectName) {
        TestRun scheduledRun = testRunService.scheduleNewRun(projectName);
        return new ResponseEntity<>(scheduledRun, HttpStatus.CREATED);
    }

    // GET /api/runs (Fetches all run history - Sprint 8 Integration)
    @GetMapping
    public ResponseEntity<List<TestRun>> getAllRuns() {
        List<TestRun> runs = testRunRepository.findAll();
        return ResponseEntity.ok(runs);
    }

    // GET /api/runs/{id} (Fetches detailed single run result - Sprint 8 Integration)
    @GetMapping("/{id}")
    public ResponseEntity<TestRun> getRunById(@PathVariable Long id) {
        TestRun run = testRunRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Run not found"));
        return ResponseEntity.ok(run);
    }
}