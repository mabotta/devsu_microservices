package com.devsu.customers.presentation.dto;

import com.devsu.customers.domain.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.") String firstName,
        @NotBlank(message = "El apellido es obligatorio.")
        @Size(max = 100, message = "El apellido no puede superar los 100 caracteres.") String lastName,
        @NotNull(message = "El género es obligatorio.") Gender gender,
        @Min(value = 18, message = "La edad mínima es de 18 años.")
        @Max(value = 120, message = "La edad máxima es de 120 años.") int age,
        @NotBlank(message = "El número de identificación es obligatorio.")
        @Pattern(regexp = "[A-Za-z0-9-]{5,32}", message = "El número de identificación debe tener de 5 a 32 letras, dígitos o guiones.")
        String idNumber,
        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres.") String address,
        @NotBlank(message = "El número de teléfono es obligatorio.")
        @Size(max = 30, message = "El número de teléfono no puede superar los 30 caracteres.") String phoneNumber,
        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.") String password) {
}
