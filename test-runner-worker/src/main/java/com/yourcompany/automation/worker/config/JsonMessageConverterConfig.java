package com.yourcompany.automation.worker.config; // Note the 'worker' package

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Spring AMQP to use JSON for message serialization/deserialization.
 */
@Configuration
public class JsonMessageConverterConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        // Use Jackson (standard Spring Boot JSON library) for converting messages
        return new Jackson2JsonMessageConverter();
    }
}