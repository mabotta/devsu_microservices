package com.devsu.accounts.presentation.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record RegisterTransactionRequest(
        @NotNull(message = "El identificador de la cuenta es obligatorio.") UUID accountId,
        @NotNull(message = "El monto es obligatorio.")
        @Digits(integer = 17, fraction = 2, message = "El monto admite hasta 17 dígitos enteros y 2 decimales.")
        BigDecimal amount,
        @NotNull(message = "La clave de idempotencia es obligatoria.") UUID idempotencyKey) {
}
