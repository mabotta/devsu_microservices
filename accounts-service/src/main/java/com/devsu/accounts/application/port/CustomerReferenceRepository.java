package com.devsu.accounts.application.port;

import com.devsu.accounts.domain.model.CustomerReference;
import java.util.Optional;
import java.util.UUID;

public interface CustomerReferenceRepository {
    Optional<CustomerReference> findById(UUID customerId);
}
