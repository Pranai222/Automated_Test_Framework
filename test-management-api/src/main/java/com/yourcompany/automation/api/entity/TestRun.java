package com.yourcompany.automation.api.entity;

import com.yourcompany.automation.api.common.RunStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_runs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime scheduledAt = LocalDateTime.now();

    @Column
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime finishedAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunStatus status = RunStatus.SCHEDULED;

    @Column(length = 1024)
    private String tags;

    @Column(length = 50)
    private String environment;

    @Builder.Default
    @Column
    private Integer totalTests = 0;

    @Builder.Default
    @Column
    private Integer passedTests = 0;

    @Builder.Default
    @Column
    private Integer failedTests = 0;

    @Builder.Default
    @Column
    private Integer skippedTests = 0;

    @Column(length = 255)
    private String reportUrl;
}
