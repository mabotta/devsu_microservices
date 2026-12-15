package com.devsu.accounts.infrastructure.messaging;

import com.devsu.accounts.domain.model.CustomerReference;
import com.devsu.accounts.infrastructure.persistence.entity.CustomerReferenceEntity;
import com.devsu.accounts.infrastructure.persistence.entity.ProcessedEventEntity;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataCustomerReferenceRepository;
import com.devsu.accounts.infrastructure.persistence.repository.SpringDataProcessedEventRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerReferenceSyncService {
    private final SpringDataCustomerReferenceRepository customerRepository;
    private final SpringDataProcessedEventRepository processedEventRepository;

    public CustomerReferenceSyncService(
            SpringDataCustomerReferenceRepository customerRepository,
            SpringDataProcessedEventRepository processedEventRepository) {
        this.customerRepository = customerRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void process(CustomerLifecycleEvent event) {
        if (event.eventId() == null || event.aggregateId() == null || event.payload() == null
                || !event.aggregateId().equals(event.payload().customerId())
                || event.aggregateVersion() < 1 || event.schemaVersion() != 1) {
            throw new IllegalArgumentException("Customer lifecycle event envelope is invalid.");
        }
        if (processedEventRepository.existsById(event.eventId())) {
            return;
        }
        var existing = customerRepository.findById(event.aggregateId());
        if (existing.isPresent() && event.aggregateVersion() <= existing.get().toDomain().aggregateVersion()) {
            processedEventRepository.save(new ProcessedEventEntity(
                    event.eventId(), event.aggregateId(), event.aggregateVersion()));
            return;
        }
        long expectedVersion = existing.map(reference -> reference.toDomain().aggregateVersion() + 1).orElse(1L);
        if (event.aggregateVersion() != expectedVersion) {
            throw new IllegalStateException("Customer lifecycle event version is out of sequence.");
        }
        boolean active = switch (event.payload().status()) {
            case "ACTIVE" -> true;
            case "INACTIVE" -> false;
            default -> throw new IllegalArgumentException("Customer lifecycle event status is invalid.");
        };
        CustomerReference reference = new CustomerReference(
                event.aggregateId(),
                event.payload().firstName(),
                event.payload().lastName(),
                active,
                event.aggregateVersion(),
                Instant.now());
        if (existing.isPresent()) {
            existing.get().updateFrom(reference);
            customerRepository.save(existing.get());
        } else {
            customerRepository.save(new CustomerReferenceEntity(reference));
        }
        processedEventRepository.save(new ProcessedEventEntity(
                event.eventId(), event.aggregateId(), event.aggregateVersion()));
    }
}
