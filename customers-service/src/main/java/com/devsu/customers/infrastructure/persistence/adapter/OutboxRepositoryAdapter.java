package com.devsu.customers.infrastructure.persistence.adapter;

import com.devsu.customers.application.port.OutboxRepository;
import com.devsu.customers.application.service.CustomerLifecycleEvent;
import com.devsu.customers.infrastructure.persistence.entity.OutboxEventEntity;
import com.devsu.customers.infrastructure.persistence.repository.SpringDataOutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Repository;

@Repository
public class OutboxRepositoryAdapter implements OutboxRepository {

    private final SpringDataOutboxRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxRepositoryAdapter(SpringDataOutboxRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void add(CustomerLifecycleEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            repository.save(new OutboxEventEntity(event, payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Customer lifecycle event could not be serialized.", exception);
        }
    }
}
