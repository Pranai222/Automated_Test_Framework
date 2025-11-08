package com.yourcompany.automation.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * Data model for the user's request to schedule a test run.
 * This object is serialized and sent over RabbitMQ.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestRunRequest implements Serializable {
    private Long runId;
    private List<String> tags;
    private String environment;
    private String targetBrowser;
    private int threadCount;
}

