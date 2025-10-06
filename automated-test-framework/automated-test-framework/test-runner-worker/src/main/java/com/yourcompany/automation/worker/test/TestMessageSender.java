package com.yourcompany.automation.worker.test;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

// NEW IMPORTS FOR GENERIC PAYLOAD
import java.util.HashMap;
import java.util.Map;

// NOTE: This application must be run using a Run Configuration.
@SpringBootApplication
@ComponentScan(basePackages = {"com.yourcompany.automation.worker.config"})
public class TestMessageSender implements CommandLineRunner {

    private static final String QUEUE_NAME = "test.run.queue";

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public static void main(String[] args) {
        // Launches the temporary Spring context
        SpringApplication.run(TestMessageSender.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        // --- 1. Create the structured job payload as a Map ---
        Map<String, Object> jobPayload = new HashMap<>();
        jobPayload.put("runId", 99L);
        jobPayload.put("projectName", "MANUAL_TEST_SENDER_JOB");
        jobPayload.put("testTag", "API_ONLY");

        // 2. Publish the Map message using the configured RabbitTemplate
        rabbitTemplate.convertAndSend(QUEUE_NAME, jobPayload);
        System.out.println(" [x] Sent structured job to RabbitMQ: " + jobPayload.get("projectName"));

        // The application shuts down automatically after this method.
    }
}