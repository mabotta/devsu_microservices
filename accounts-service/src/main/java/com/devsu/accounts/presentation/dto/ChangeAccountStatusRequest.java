package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeAccountStatusRequest(
        @NotNull(message = "El estado de la cuenta es obligatorio.") AccountStatus status) {
}
