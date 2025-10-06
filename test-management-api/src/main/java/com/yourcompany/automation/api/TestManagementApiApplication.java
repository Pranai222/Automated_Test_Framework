package com.yourcompany.automation.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
// FINAL FIX: This line MUST be present to stop scanning the Worker's packages.
@ComponentScan(basePackages = {"com.yourcompany.automation.api"})
public class TestManagementApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestManagementApiApplication.class, args);
    }
}