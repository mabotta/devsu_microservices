package com.devsu.customers.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.OutboxRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.domain.exception.DuplicateIdentificationException;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.Gender;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerApplicationServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OutboxRepository outboxRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private CustomerApplicationService service;

    @BeforeEach
    void setUp() {
        service = new CustomerApplicationService(customerRepository, outboxRepository, passwordHasher);
    }

    @Test
    void hashesPasswordAndWritesCreationEventWhenCreatingCustomer() {
        var command = new CustomerApplicationService.CreateCustomerCommand(
                "Alex", "Morgan", Gender.UNSPECIFIED, 30, "ID-12345",
                "Main Street", "5550100", "valid-password");
        when(customerRepository.existsByIdNumber(command.idNumber())).thenReturn(false);
        when(passwordHasher.hash(command.password())).thenReturn("bcrypt-hash");
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer customer = service.create(command);

        assertEquals("bcrypt-hash", customer.getPasswordHash());
        assertNotEquals(command.password(), customer.getPasswordHash());
        ArgumentCaptor<CustomerLifecycleEvent> eventCaptor = ArgumentCaptor.forClass(CustomerLifecycleEvent.class);
        verify(outboxRepository).add(eventCaptor.capture());
        assertEquals("CustomerCreatedEvent", eventCaptor.getValue().eventType());
        assertEquals(customer.getCustomerId(), eventCaptor.getValue().payload().customerId());
    }

    @Test
    void rejectsDuplicateIdentificationBeforeHashingPassword() {
        var command = new CustomerApplicationService.CreateCustomerCommand(
                "Alex", "Morgan", Gender.UNSPECIFIED, 30, "ID-12345",
                "Main Street", "5550100", "valid-password");
        when(customerRepository.existsByIdNumber(command.idNumber())).thenReturn(true);

        assertThrows(DuplicateIdentificationException.class, () -> service.create(command));

        verify(passwordHasher, never()).hash(any());
        verify(customerRepository, never()).save(any());
        verify(outboxRepository, never()).add(any());
    }
}
