package com.devsu.customers.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class CustomerTest {

    @Test
    void createsCustomerWithActiveStatusAndVersionOne() {
        Customer customer = new Customer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Alex",
                "Morgan",
                Gender.UNSPECIFIED,
                30,
                "ID-12345",
                "Main Street",
                "5550100",
                "$2a$12$hashed-password",
                CustomerStatus.ACTIVE,
                1);

        assertEquals(CustomerStatus.ACTIVE, customer.getStatus());
        assertEquals(1, customer.getAggregateVersion());
        assertEquals("Alex", customer.getFirstName());
    }

    @Test
    void rejectsIdentificationOutsideSupportedFormat() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Alex",
                "Morgan",
                Gender.UNSPECIFIED,
                30,
                "ID!",
                "Main Street",
                "5550100",
                "$2a$12$hashed-password",
                CustomerStatus.ACTIVE,
                1));
    }

    @Test
    void incrementsVersionWhenCustomerDetailsChange() {
        Customer customer = new Customer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Alex",
                "Morgan",
                Gender.UNSPECIFIED,
                30,
                "ID-12345",
                "Main Street",
                "5550100",
                "$2a$12$hashed-password",
                CustomerStatus.ACTIVE,
                1);

        customer.updateDetails("Alex", "Morgan", Gender.UNSPECIFIED, 31,
                "ID-12345", "Main Street", "5550100");

        assertEquals(2, customer.getAggregateVersion());
        assertEquals(31, customer.getAge());
    }
}
