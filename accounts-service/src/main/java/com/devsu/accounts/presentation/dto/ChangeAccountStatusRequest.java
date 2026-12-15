package com.devsu.accounts.presentation.dto;

import com.devsu.accounts.domain.model.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeAccountStatusRequest(@NotNull AccountStatus status) {
}
