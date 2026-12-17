package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRequest(
        @NotNull(message = "El tipo de cuenta es obligatorio.") AccountType accountType) {
}
