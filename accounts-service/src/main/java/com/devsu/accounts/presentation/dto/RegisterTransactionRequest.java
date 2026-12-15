package com.devsu.accounts.presentation.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record RegisterTransactionRequest(
        @NotNull UUID accountId,
        @NotNull @Digits(integer = 17, fraction = 2) BigDecimal amount,
        @NotNull UUID idempotencyKey) {
}
