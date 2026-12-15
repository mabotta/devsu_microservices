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
        @NotBlank @Size(max = 34) @Pattern(regexp = "[A-Za-z0-9-]+") String accountNumber,
        @NotNull AccountType accountType,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal initialBalance,
        @NotNull UUID customerId) {
}
