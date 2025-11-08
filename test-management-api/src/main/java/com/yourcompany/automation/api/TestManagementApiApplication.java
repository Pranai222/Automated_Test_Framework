package com.yourcompany.automation.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration; // Import needed to clarify RabbitMQ is used

@SpringBootApplication
// Exclude RabbitAutoConfiguration here IF you were setting up a non-AMQP application,
// but since this API sends messages, we explicitly ensure it is included.
public class TestManagementApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestManagementApiApplication.class, args);
        System.out.println("\n--- Test Management API Service Started (Port 8080) ---\n");
    }
}
