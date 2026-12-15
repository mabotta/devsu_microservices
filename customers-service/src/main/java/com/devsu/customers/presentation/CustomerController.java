package com.devsu.customers.presentation;

import com.devsu.customers.application.service.CustomerApplicationService;
import com.devsu.customers.application.service.CustomerApplicationService.CreateCustomerCommand;
import com.devsu.customers.application.service.CustomerApplicationService.UpdateCustomerCommand;
import com.devsu.customers.domain.model.Customer;
import com.devsu.customers.presentation.dto.ChangeCustomerStatusRequest;
import com.devsu.customers.presentation.dto.CreateCustomerRequest;
import com.devsu.customers.presentation.dto.CustomerResponse;
import com.devsu.customers.presentation.dto.UpdateCustomerRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerApplicationService customerService;

    public CustomerController(CustomerApplicationService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = customerService.create(new CreateCustomerCommand(
                request.firstName(),
                request.lastName(),
                request.gender(),
                request.age(),
                request.idNumber(),
                request.address(),
                request.phoneNumber(),
                request.password()));
        return ResponseEntity.created(URI.create("/api/v1/customers/" + customer.getCustomerId()))
                .body(CustomerResponse.from(customer));
    }

    @GetMapping
    public Page<CustomerResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return customerService.findAll(PageRequest.of(page, size)).map(CustomerResponse::from);
    }

    @GetMapping("/{customerId}")
    public CustomerResponse findById(@PathVariable UUID customerId) {
        return CustomerResponse.from(customerService.findById(customerId));
    }

    @PutMapping("/{customerId}")
    public CustomerResponse update(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return CustomerResponse.from(customerService.update(customerId, new UpdateCustomerCommand(
                request.firstName(),
                request.lastName(),
                request.gender(),
                request.age(),
                request.idNumber(),
                request.address(),
                request.phoneNumber())));
    }

    @PatchMapping("/{customerId}/status")
    public CustomerResponse changeStatus(
            @PathVariable UUID customerId,
            @Valid @RequestBody ChangeCustomerStatusRequest request) {
        return CustomerResponse.from(customerService.changeStatus(customerId, request.status()));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID customerId) {
        customerService.deactivate(customerId);
        return ResponseEntity.noContent().build();
    }
}
