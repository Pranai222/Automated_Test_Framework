package com.yourcompany.automation.api.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory; // Import ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate;       // Import RabbitTemplate
import org.springframework.amqp.support.converter.MessageConverter; // Import MessageConverter
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines the RabbitMQ Queue, Exchange, Binding, and Template for the API (Publisher).
 * Configures the RabbitTemplate to use JSON message conversion.
 */
@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "test.execution.queue";
    public static final String EXCHANGE_NAME = "test.execution.exchange";
    public static final String ROUTING_KEY = "test.run.schedule"; // Key API uses to publish

    @Bean
    Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    Binding binding(Queue queue, TopicExchange exchange) {
        // Queue listens for messages matching 'test.run.*' pattern
        return BindingBuilder.bind(queue).to(exchange).with("test.run.#");
    }

    /**
     * --- THIS IS THE FIX ---
     * Defines the RabbitTemplate bean used for sending messages.
     * Explicitly sets the JSON message converter.
     * * @param connectionFactory Spring Boot's auto-configured connection factory.
     * @param messageConverter The Jackson2JsonMessageConverter bean defined in JsonMessageConverterConfig.
     * @return A configured RabbitTemplate.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory, final MessageConverter messageConverter) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        // Set the message converter to use JSON
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }
}