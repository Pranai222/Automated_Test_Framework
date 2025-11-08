package com.yourcompany.automation.api.entity;

import com.yourcompany.automation.api.common.RunStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * JPA Entity representing a test run record persisted in the MySQL Database (PB5).
 */
@Entity
@Table(name = "test_runs")
@Data
public class TestRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime scheduledAt = LocalDateTime.now();

    @Column
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime finishedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunStatus status = RunStatus.SCHEDULED;

    // Store the original request details for historical tracking
    @Column(length = 1024)
    private String tags;

    @Column(length = 50)
    private String environment;

    // Reporting details (updated by the Worker service)
    @Column
    private Integer totalTests;

    @Column
    private Integer passedTests;

    @Column
    private Integer failedTests;

    @Column(length = 255)
    private String reportUrl; // Link to the final HTML report (PB4)
}
