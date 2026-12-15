package com.devsu.customers.presentation.dto;

import com.devsu.customers.domain.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull Gender gender,
        @Min(18) @Max(120) int age,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{5,32}") String idNumber,
        @NotBlank @Size(max = 300) String address,
        @NotBlank @Size(max = 30) String phoneNumber,
        @NotBlank @Size(min = 8, max = 72) String password) {
}
