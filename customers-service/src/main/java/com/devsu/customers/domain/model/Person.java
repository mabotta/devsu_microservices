package com.devsu.customers.domain.model;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public class Person {

    private static final Pattern IDENTIFICATION_PATTERN = Pattern.compile("[A-Za-z0-9-]{5,32}");

    private final UUID id;
    private String firstName;
    private String lastName;
    private Gender gender;
    private int age;
    private String idNumber;
    private String address;
    private String phoneNumber;

    protected Person(
            UUID id,
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        this.id = Objects.requireNonNull(id, "Se requiere el identificador de la persona.");
        applyDetails(firstName, lastName, gender, age, idNumber, address, phoneNumber);
    }

    public void updateDetails(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        applyDetails(firstName, lastName, gender, age, idNumber, address, phoneNumber);
    }

    private void applyDetails(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        this.firstName = requireText(firstName, "El nombre");
        this.lastName = requireText(lastName, "El apellido");
        this.gender = Objects.requireNonNull(gender, "Se requiere el género.");
        if (age < 18 || age > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 18 y 120 años.");
        }
        String normalizedIdNumber = requireText(idNumber, "El número de identificación");
        if (!IDENTIFICATION_PATTERN.matcher(normalizedIdNumber).matches()) {
            throw new IllegalArgumentException("El número de identificación debe contener de 5 a 32 letras, dígitos o guiones.");
        }
        this.age = age;
        this.idNumber = normalizedIdNumber;
        this.address = requireText(address, "La dirección");
        this.phoneNumber = requireText(phoneNumber, "El número de teléfono");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " es obligatorio.");
        }
        return value.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
