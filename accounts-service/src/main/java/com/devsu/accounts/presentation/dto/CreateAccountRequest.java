package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountRequest(
        @NotBlank(message = "El número de cuenta es obligatorio.")
        @Size(max = 34, message = "El número de cuenta no puede superar los 34 caracteres.")
        @Pattern(regexp = "[A-Za-z0-9-]+", message = "El número de cuenta solo puede contener letras, dígitos y guiones.")
        String accountNumber,
        @NotNull(message = "El tipo de cuenta es obligatorio.") AccountType accountType,
        @NotNull(message = "El saldo inicial es obligatorio.")
        @DecimalMin(value = "0.00", message = "El saldo inicial no puede ser negativo.")
        @Digits(integer = 17, fraction = 2, message = "El saldo inicial admite hasta 17 dígitos enteros y 2 decimales.")
        BigDecimal initialBalance,
        @NotNull(message = "El identificador del cliente es obligatorio.") UUID customerId) {
}
