package com.devsu.customers.application.service;

import java.time.Instant;
import java.util.UUID;

public record CustomerLifecycleEvent(
        UUID eventId,
        String eventType,
        int schemaVersion,
        UUID aggregateId,
        long aggregateVersion,
        Instant occurredAt,
        CustomerPayload payload) {

    public record CustomerPayload(
            UUID customerId,
            String firstName,
            String lastName,
            String status) {
    }
}
