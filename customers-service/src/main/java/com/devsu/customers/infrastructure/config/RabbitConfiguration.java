package com.devsu.customers.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Declarables;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    @Bean
    Declarables customerLifecycleMessaging(
            @Value("${messaging.customer-exchange:customer.lifecycle}") String exchangeName,
            @Value("${messaging.customer-queue:accounts.customer.lifecycle}") String queueName,
            @Value("${messaging.customer-dead-letter-exchange:customer.lifecycle.dlx}") String deadLetterExchangeName,
            @Value("${messaging.customer-dead-letter-queue:accounts.customer.lifecycle.dlq}") String deadLetterQueueName) {
        TopicExchange exchange = new TopicExchange(exchangeName, true, false);
        DirectExchange deadLetterExchange = new DirectExchange(deadLetterExchangeName, true, false);
        Queue queue = QueueBuilder.durable(queueName)
                .deadLetterExchange(deadLetterExchangeName)
                .deadLetterRoutingKey("customer.lifecycle.dead")
                .build();
        Queue deadLetterQueue = QueueBuilder.durable(deadLetterQueueName).build();
        Binding created = BindingBuilder.bind(queue).to(exchange).with("customer.created");
        Binding updated = BindingBuilder.bind(queue).to(exchange).with("customer.updated");
        Binding deactivated = BindingBuilder.bind(queue).to(exchange).with("customer.deactivated");
        Binding deadLetterBinding = BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with("customer.lifecycle.dead");
        return new Declarables(exchange, deadLetterExchange, queue, deadLetterQueue,
                created, updated, deactivated, deadLetterBinding);
    }
}
