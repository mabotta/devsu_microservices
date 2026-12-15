package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.application.port.CustomerEventPublisher;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.UUID;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitCustomerEventPublisher implements CustomerEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final long confirmTimeoutMillis;

    public RabbitCustomerEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${messaging.customer-exchange:customer.lifecycle}") String exchange,
            @Value("${messaging.publisher-confirm-timeout-ms:5000}") long confirmTimeoutMillis) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.confirmTimeoutMillis = confirmTimeoutMillis;
    }

    @Override
    public void publish(UUID eventId, String eventType, String payload) {
        String routingKey = switch (eventType) {
            case "CustomerCreatedEvent" -> "customer.created";
            case "CustomerUpdatedEvent" -> "customer.updated";
            case "CustomerDeactivatedEvent" -> "customer.deactivated";
            default -> throw new IllegalArgumentException("Unsupported customer event type: " + eventType);
        };
        CorrelationData correlationData = new CorrelationData(eventId.toString());
        rabbitTemplate.convertAndSend(exchange, routingKey, payload, message -> {
            MessageProperties properties = message.getMessageProperties();
            properties.setMessageId(eventId.toString());
            properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            properties.setDeliveryMode(org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
            return message;
        }, correlationData);
        try {
            CorrelationData.Confirm confirm = correlationData.getFuture()
                    .get(confirmTimeoutMillis, TimeUnit.MILLISECONDS);
            if (!confirm.isAck()) {
                throw new AmqpException("RabbitMQ rejected customer lifecycle event publication.");
            }
            if (correlationData.getReturned() != null) {
                throw new AmqpException("RabbitMQ could not route customer lifecycle event.");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AmqpException("Interrupted while awaiting RabbitMQ publisher confirmation.", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new AmqpException("RabbitMQ publisher confirmation failed.", exception);
        }
    }
}
