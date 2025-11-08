package com.yourcompany.automation.worker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * General application configuration beans for the Worker.
 */
@Configuration
public class AppConfig {

    /**
     * --- THIS IS THE FIX ---
     * Defines the RestTemplate bean required by ResultReporter.
     * Spring Boot will now know how to create and inject this object.
     * @return A new RestTemplate instance.
     */
    @Bean
    public RestTemplate restTemplate() {
        // Creates a standard RestTemplate instance
        return new RestTemplate();
    }
}