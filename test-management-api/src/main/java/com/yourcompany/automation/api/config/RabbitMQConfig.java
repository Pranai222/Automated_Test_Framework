package com.yourcompany.automation.api.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines all RabbitMQ Queues, Exchanges, and Bindings.
 */
@Configuration
public class RabbitMQConfig {

    // Queues
    public static final String QUEUE_NAME = "test.execution.queue";
    public static final String NEW_QUEUE_NAME = "test.new.execution.queue";
    public static final String API_QUEUE_NAME = "test.api.execution.queue";
    public static final String DB_QUEUE_NAME = "test.db.execution.queue";

    // Exchange
    public static final String EXCHANGE_NAME = "test.execution.exchange";

    // Routing Keys
    public static final String ROUTING_KEY_MAIN = "test.run.schedule";
    public static final String ROUTING_KEY_NEW = "test.run.new";
    public static final String ROUTING_KEY_API = "test.run.api";
    public static final String ROUTING_KEY_DB = "test.run.db";
    public static final String ROUTING_KEY = ROUTING_KEY_MAIN; // legacy alias for compatibility

    // Declare Queues
    @Bean
    Queue mainQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    Queue newQueue() {
        return new Queue(NEW_QUEUE_NAME, true);
    }

    @Bean
    Queue apiQueue() {
        return new Queue(API_QUEUE_NAME, true);
    }

    @Bean
    Queue dbQueue() {
        return new Queue(DB_QUEUE_NAME, true);
    }

    // Exchange
    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    // Bindings
    @Bean
    Binding mainQueueBinding(Queue mainQueue, TopicExchange exchange) {
        return BindingBuilder.bind(mainQueue).to(exchange).with("test.run.#");
    }

    @Bean
    Binding newQueueBinding(Queue newQueue, TopicExchange exchange) {
        return BindingBuilder.bind(newQueue).to(exchange).with(ROUTING_KEY_NEW);
    }

    @Bean
    Binding apiQueueBinding(Queue apiQueue, TopicExchange exchange) {
        return BindingBuilder.bind(apiQueue).to(exchange).with(ROUTING_KEY_API);
    }

    @Bean
    Binding dbQueueBinding(Queue dbQueue, TopicExchange exchange) {
        return BindingBuilder.bind(dbQueue).to(exchange).with(ROUTING_KEY_DB);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
