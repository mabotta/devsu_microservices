package com.devsu.accounts.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI accountsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API del servicio de cuentas")
                .version("v1")
                .description("API REST para cuentas, transacciones financieras y estados de cuenta."));
    }
}
