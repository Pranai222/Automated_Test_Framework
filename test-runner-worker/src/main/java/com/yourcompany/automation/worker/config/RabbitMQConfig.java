package com.yourcompany.automation.worker.config; // Ensure correct package

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange; // Use TopicExchange
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines the RabbitMQ Queue, Exchange, and Binding for the Worker (Consumer).
 * Ensures the worker can declare these components if the API hasn't yet.
 */
@Configuration
public class RabbitMQConfig {

    // Use the same constants as the API module
    public static final String QUEUE_NAME = "test.execution.queue";
    public static final String EXCHANGE_NAME = "test.execution.exchange";
    // Routing key pattern the worker listens for (matches API's publish key)
    public static final String ROUTING_KEY_PATTERN = "test.run.#";

    @Bean
    Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    TopicExchange exchange() {
        // Ensure this is a TopicExchange
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    Binding binding(Queue queue, TopicExchange exchange) {
        // Binds the queue to the exchange with the wildcard routing key pattern
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY_PATTERN);
    }
}