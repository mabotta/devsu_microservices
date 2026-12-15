package com.devsu.customers.infrastructure.config;

import com.devsu.customers.application.port.CustomerRepository;
import com.devsu.customers.application.service.CustomerApplicationService;
import com.devsu.customers.application.service.CustomerApplicationService.CreateCustomerCommand;
import com.devsu.customers.domain.model.Gender;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DemoCustomerSeeder implements ApplicationRunner {
    private final CustomerRepository customerRepository;
    private final CustomerApplicationService customerService;

    public DemoCustomerSeeder(
            CustomerRepository customerRepository,
            CustomerApplicationService customerService) {
        this.customerRepository = customerRepository;
        this.customerService = customerService;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        seed("Jose", "Lema", "EC000001", "Otavalo sn y principal", "098254785", "1234");
        seed("Marianela", "Montalvo", "EC000002", "Amazonas y NNUU", "097548965", "5678");
        seed("Juan", "Osorio", "EC000003", "13 junio y Equinoccial", "098874587", "1245");
    }

    private void seed(
            String firstName, String lastName, String idNumber,
            String address, String phoneNumber, String password) {
        if (customerRepository.existsByIdNumber(idNumber)) {
            return;
        }
        customerService.create(new CreateCustomerCommand(
                firstName, lastName, Gender.UNSPECIFIED, 30, idNumber, address, phoneNumber, password));
    }
}
