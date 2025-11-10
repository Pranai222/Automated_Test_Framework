package com.yourcompany.automation.api.controller;

import com.yourcompany.automation.api.model.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.service.ResultUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/runs")
@CrossOrigin(origins = "*")
@Slf4j
public class TestRunController {

    private final ResultUpdateService resultUpdateService;

    @Autowired
    public TestRunController(ResultUpdateService resultUpdateService) {
        this.resultUpdateService = resultUpdateService;
    }

    @PostMapping
    public ResponseEntity<TestRun> scheduleTestRun(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRun(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/newqueue")
    public ResponseEntity<TestRun> scheduleRunToNewQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToNewQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/apiqueue")
    public ResponseEntity<TestRun> scheduleRunToApiQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToApiQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/dbqueue")
    public ResponseEntity<TestRun> scheduleRunToDbQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToDbQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestRun> getRunDetails(@PathVariable Long id) {
        TestRun run = resultUpdateService.getRunDetails(id);
        return ResponseEntity.ok(run);
    }

    @GetMapping
    public ResponseEntity<List<TestRun>> getAllRuns() {
        return ResponseEntity.ok(resultUpdateService.getAllRuns());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TestRun> updateRunStatus(@PathVariable Long id, @RequestBody RunStatusUpdateRequest updateRequest) {
        TestRun run = resultUpdateService.updateRunStatus(id, updateRequest);
        return ResponseEntity.ok(run);
    }
}
