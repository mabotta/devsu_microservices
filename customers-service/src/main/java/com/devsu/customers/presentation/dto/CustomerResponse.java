package com.devsu.customers.presentation.dto;

import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.CustomerStatus;
import com.devsu.customers.domain.model.Gender;
import java.util.UUID;

public record CustomerResponse(
        UUID customerId,
        String firstName,
        String lastName,
        Gender gender,
        int age,
        String idNumber,
        String address,
        String phoneNumber,
        CustomerStatus status) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getGender(),
                customer.getAge(),
                customer.getIdNumber(),
                customer.getAddress(),
                customer.getPhoneNumber(),
                customer.getStatus());
    }
}
