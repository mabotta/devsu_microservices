package com.devsu.customers.infrastructure.messaging;

import com.devsu.customers.application.port.CustomerEventPublisher;
import com.devsu.customers.infrastructure.persistence.entity.OutboxEventEntity;
import com.devsu.customers.infrastructure.persistence.repository.SpringDataOutboxRepository;
import java.time.Instant;
import org.springframework.amqp.AmqpException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxDeliveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OutboxDeliveryService.class);

    private final SpringDataOutboxRepository outboxRepository;
    private final CustomerEventPublisher eventPublisher;
    private final int batchSize;
    private final int maxAttempts;

    public OutboxDeliveryService(
            SpringDataOutboxRepository outboxRepository,
            CustomerEventPublisher eventPublisher,
            @Value("${outbox.batch-size:50}") int batchSize,
            @Value("${outbox.max-attempts:8}") int maxAttempts) {
        this.outboxRepository = outboxRepository;
        this.eventPublisher = eventPublisher;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Transactional
    public void deliverReadyEvents() {
        for (OutboxEventEntity event : outboxRepository.findReadyForDelivery(Instant.now(), batchSize)) {
            try {
                eventPublisher.publish(event.getEventId(), event.getEventType(), event.getPayload());
                event.markPublished();
                LOGGER.info("Published customer lifecycle event eventId={} eventType={}",
                        event.getEventId(), event.getEventType());
            } catch (AmqpException exception) {
                event.markFailed(exception.getMessage() == null ? exception.getClass().getSimpleName()
                        : exception.getMessage(), maxAttempts);
                LOGGER.warn("Customer lifecycle event delivery failed eventId={} eventType={} attempt={}",
                        event.getEventId(), event.getEventType(), event.getAttemptCount(), exception);
            }
        }
    }
}
