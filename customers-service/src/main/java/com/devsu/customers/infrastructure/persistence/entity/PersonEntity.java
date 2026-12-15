package com.devsu.customers.infrastructure.persistence.entity;

import com.devsu.customers.domain.model.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "person", schema = "customer_data")
@Inheritance(strategy = InheritanceType.JOINED)
public class PersonEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "id_number", nullable = false, unique = true, length = 32)
    private String idNumber;

    @Column(name = "address", nullable = false, length = 300)
    private String address;

    @Column(name = "phone_number", nullable = false, length = 30)
    private String phoneNumber;

    protected PersonEntity() {
    }

    protected PersonEntity(
            UUID id,
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        this.id = id;
        update(firstName, lastName, gender, age, idNumber, address, phoneNumber);
    }

    protected void update(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.age = age;
        this.idNumber = idNumber;
        this.address = address;
        this.phoneNumber = phoneNumber;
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
