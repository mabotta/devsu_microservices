package com.devsu.customers.application.service;

import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.port.OutboxRepository;
import com.devsu.customers.application.port.PasswordHasher;
import com.devsu.customers.domain.exception.CustomerNotFoundException;
import com.devsu.customers.domain.exception.DuplicateIdentificationException;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.domain.model.CustomerStatus;
import com.devsu.customers.domain.model.Gender;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerApplicationService {

    private final CustomerRepository customerRepository;
    private final OutboxRepository outboxRepository;
    private final PasswordHasher passwordHasher;

    public CustomerApplicationService(
            CustomerRepository customerRepository,
            OutboxRepository outboxRepository,
            PasswordHasher passwordHasher) {
        this.customerRepository = customerRepository;
        this.outboxRepository = outboxRepository;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public Customer create(CreateCustomerCommand command) {
        if (customerRepository.existsByIdNumber(command.idNumber())) {
            throw new DuplicateIdentificationException(command.idNumber());
        }

        Customer customer = new Customer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                command.firstName(),
                command.lastName(),
                command.gender(),
                command.age(),
                command.idNumber(),
                command.address(),
                command.phoneNumber(),
                passwordHasher.hash(command.password()),
                CustomerStatus.ACTIVE,
                1);
        Customer savedCustomer = customerRepository.save(customer);
        addLifecycleEvent(savedCustomer, "CustomerCreatedEvent");
        return savedCustomer;
    }

    @Transactional(readOnly = true)
    public Page<Customer> findAll(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Customer findById(UUID customerId) {
        return getCustomer(customerId);
    }

    @Transactional
    public Customer update(UUID customerId, UpdateCustomerCommand command) {
        Customer customer = getCustomer(customerId);
        if (!customer.getIdNumber().equals(command.idNumber())
                && customerRepository.existsByIdNumber(command.idNumber())) {
            throw new DuplicateIdentificationException(command.idNumber());
        }

        customer.updateDetails(
                command.firstName(),
                command.lastName(),
                command.gender(),
                command.age(),
                command.idNumber(),
                command.address(),
                command.phoneNumber());
        Customer savedCustomer = customerRepository.save(customer);
        addLifecycleEvent(savedCustomer, "CustomerUpdatedEvent");
        return savedCustomer;
    }

    @Transactional
    public Customer changeStatus(UUID customerId, CustomerStatus status) {
        Customer customer = getCustomer(customerId);
        if (!customer.changeStatus(status)) {
            return customer;
        }

        Customer savedCustomer = customerRepository.save(customer);
        String eventType = status == CustomerStatus.INACTIVE
                ? "CustomerDeactivatedEvent"
                : "CustomerUpdatedEvent";
        addLifecycleEvent(savedCustomer, eventType);
        return savedCustomer;
    }

    @Transactional
    public void deactivate(UUID customerId) {
        changeStatus(customerId, CustomerStatus.INACTIVE);
    }

    private Customer getCustomer(UUID customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    private void addLifecycleEvent(Customer customer, String eventType) {
        CustomerLifecycleEvent event = new CustomerLifecycleEvent(
                UUID.randomUUID(),
                eventType,
                1,
                customer.getCustomerId(),
                customer.getAggregateVersion(),
                Instant.now(),
                new CustomerLifecycleEvent.CustomerPayload(
                        customer.getCustomerId(),
                        customer.getFirstName(),
                        customer.getLastName(),
                        customer.getStatus().name()));
        outboxRepository.add(event);
    }

    public record CreateCustomerCommand(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber,
            String password) {
    }

    public record UpdateCustomerCommand(
            String firstName,
            String lastName,
            Gender gender,
            int age,
            String idNumber,
            String address,
            String phoneNumber) {
    }
}
