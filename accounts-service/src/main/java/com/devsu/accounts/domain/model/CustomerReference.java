package com.devsu.accounts.domain.model;

import java.time.Instant;
import java.util.UUID;

public record CustomerReference(
        UUID customerId,
        String firstName,
        String lastName,
        boolean active,
        long aggregateVersion,
        Instant updatedAt) {
}
