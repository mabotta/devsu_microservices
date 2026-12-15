package com.devsu.accounts.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CustomerLifecycleListener {
    private final ObjectMapper objectMapper;
    private final CustomerReferenceSyncService syncService;

    public CustomerLifecycleListener(ObjectMapper objectMapper, CustomerReferenceSyncService syncService) {
        this.objectMapper = objectMapper;
        this.syncService = syncService;
    }

    @RabbitListener(queues = "${messaging.customer-queue:accounts.customer.lifecycle}")
    public void consume(Message message) {
        try {
            CustomerLifecycleEvent event = objectMapper.readValue(message.getBody(), CustomerLifecycleEvent.class);
            syncService.process(event);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Customer lifecycle event could not be deserialized.", exception);
        }
    }
}
