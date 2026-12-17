package com.devsu.customers.presentation.dto;

import com.devsu.customers.domain.model.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeCustomerStatusRequest(
        @NotNull(message = "El estado del cliente es obligatorio.") CustomerStatus status) {
}
