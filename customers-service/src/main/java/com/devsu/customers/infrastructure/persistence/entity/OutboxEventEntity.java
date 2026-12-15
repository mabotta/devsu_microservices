package com.devsu.customers.infrastructure.persistence.entity;

import com.devsu.customers.application.service.CustomerLifecycleEvent;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox_event", schema = "customer_data")
public class OutboxEventEntity {

    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "aggregate_id", nullable = false, updatable = false)
    private UUID aggregateId;

    @Column(name = "aggregate_version", nullable = false, updatable = false)
    private long aggregateVersion;

    @Column(name = "event_type", nullable = false, updatable = false, length = 100)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, updatable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OutboxStatus status;

    protected OutboxEventEntity() {
    }

    public OutboxEventEntity(CustomerLifecycleEvent event, String payload) {
        eventId = event.eventId();
        aggregateId = event.aggregateId();
        aggregateVersion = event.aggregateVersion();
        eventType = event.eventType();
        this.payload = payload;
        occurredAt = event.occurredAt();
        createdAt = Instant.now();
        nextAttemptAt = createdAt;
        status = OutboxStatus.PENDING;
    }

    public void markPublished() {
        status = OutboxStatus.PUBLISHED;
        publishedAt = Instant.now();
        lastError = null;
    }

    public void markFailed(String error, int maxAttempts) {
        attemptCount++;
        lastError = error.length() > 1000 ? error.substring(0, 1000) : error;
        if (attemptCount >= maxAttempts) {
            status = OutboxStatus.FAILED;
            return;
        }
        long delaySeconds = Math.min(1L << Math.min(attemptCount, 8), 300);
        nextAttemptAt = Instant.now().plusSeconds(delaySeconds);
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public enum OutboxStatus {
        PENDING,
        PUBLISHED,
        FAILED
    }
}
