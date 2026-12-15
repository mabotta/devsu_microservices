package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRequest(@NotNull AccountType accountType) {
}
