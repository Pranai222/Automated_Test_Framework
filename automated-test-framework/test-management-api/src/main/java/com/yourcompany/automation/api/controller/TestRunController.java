package com.yourcompany.automation.api.controller;

import com.yourcompany.automation.api.model.TestRun;
import com.yourcompany.automation.api.service.TestRunService; // This import now works!
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/runs")
public class TestRunController {

    private final TestRunService testRunService;

    @Autowired
    public TestRunController(TestRunService testRunService) {
        this.testRunService = testRunService;
    }

    @PostMapping
    public ResponseEntity<TestRun> scheduleTestRun(@RequestParam String projectName) {
        TestRun scheduledRun = testRunService.scheduleNewRun(projectName);
        return new ResponseEntity<>(scheduledRun, HttpStatus.CREATED);
    }
}