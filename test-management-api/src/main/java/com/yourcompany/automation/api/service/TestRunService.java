package com.yourcompany.automation.api.service;

import com.yourcompany.automation.api.model.TestRun;
import com.yourcompany.automation.api.repository.TestRunRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class TestRunService {

    private final TestRunRepository testRunRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public TestRunService(TestRunRepository testRunRepository, RabbitTemplate rabbitTemplate) {
        this.testRunRepository = testRunRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public TestRun scheduleNewRun(String projectName) {
        TestRun newRun = new TestRun(projectName);
        newRun = testRunRepository.save(newRun);

        String queueName = "test.run.queue";

        // FIX: Send a generic Map payload
        Map<String, Object> jobPayload = new HashMap<>();
        jobPayload.put("runId", newRun.getId());
        jobPayload.put("projectName", projectName);
        jobPayload.put("testTag", "ALL");

        rabbitTemplate.convertAndSend(queueName, jobPayload);

        return newRun;
    }
}