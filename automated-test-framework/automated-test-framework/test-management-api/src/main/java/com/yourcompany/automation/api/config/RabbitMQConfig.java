package com.yourcompany.automation.api.config;

// NEW IMPORTS REQUIRED TO RESOLVE ALL COMPILATION ERRORS
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue jobQueue() {
        // The name must exactly match what is used in the service and listener
        return new Queue("test.run.queue", true); // 'true' makes the queue durable
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}