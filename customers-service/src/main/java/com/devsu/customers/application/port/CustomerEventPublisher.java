package com.devsu.customers.application.port;

import java.util.UUID;

public interface CustomerEventPublisher {

    void publish(UUID eventId, String eventType, String payload);
}
