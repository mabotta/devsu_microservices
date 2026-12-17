package com.devsu.accounts;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.awaitility.Awaitility;
import java.time.Duration;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerEventIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.4")
            .withCommand("postgres", "-c", "timezone=UTC", "-c", "log_timezone=UTC");
    @Container
    static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4-management-alpine")
            .withAdminUser("service")
            .withAdminPassword("service-password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.rabbitmq.host", RABBIT::getHost);
        registry.add("spring.rabbitmq.port", RABBIT::getAmqpPort);
        registry.add("spring.rabbitmq.username", () -> "service");
        registry.add("spring.rabbitmq.password", () -> "service-password");
    }

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @LocalServerPort
    private int port;

    @Test
    void consumesCustomerEventCreatesAccountAndGeneratesStatement() throws Exception {
        assertThat(jdbcTemplate.queryForObject("SHOW TimeZone", String.class)).isEqualTo("UTC");
        UUID customerId = UUID.randomUUID();
        String event = objectMapper.writeValueAsString(Map.of(
                "eventId", UUID.randomUUID(),
                "eventType", "CustomerCreatedEvent",
                "schemaVersion", 1,
                "aggregateId", customerId,
                "aggregateVersion", 1,
                "occurredAt", Instant.now(),
                "payload", Map.of(
                        "customerId", customerId,
                        "firstName", "Taylor",
                        "lastName", "Jordan",
                        "status", "ACTIVE")));
        rabbitTemplate.convertAndSend("customer.lifecycle", "customer.created", event);

        Awaitility.await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertThat(jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM account_data.customer_reference WHERE customer_id = ?",
                        Integer.class,
                        customerId)).isEqualTo(1));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<JsonNode> accountResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/accounts",
                new HttpEntity<>(Map.of(
                        "accountNumber", "INT-585545",
                        "accountType", "CORRIENTE",
                        "initialBalance", 1000.00,
                        "customerId", customerId), headers),
                JsonNode.class);
        assertThat(accountResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID accountId = UUID.fromString(accountResponse.getBody().get("accountId").asText());

        ResponseEntity<JsonNode> transactionResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/transactions",
                new HttpEntity<>(Map.of(
                        "accountId", accountId,
                        "amount", 50.00,
                        "idempotencyKey", UUID.randomUUID()), headers),
                JsonNode.class);
        assertThat(transactionResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(transactionResponse.getBody().get("balanceAfterTransaction").decimalValue())
                .isEqualByComparingTo("1050.00");

        ResponseEntity<JsonNode> withdrawalResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/transactions",
                new HttpEntity<>(Map.of(
                        "accountId", accountId,
                        "amount", -25.00,
                        "idempotencyKey", UUID.randomUUID()), headers),
                JsonNode.class);
        assertThat(withdrawalResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(withdrawalResponse.getBody().get("balanceAfterTransaction").decimalValue())
                .isEqualByComparingTo("1025.00");

        ResponseEntity<JsonNode> insufficientFundsResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/transactions",
                new HttpEntity<>(Map.of(
                        "accountId", accountId,
                        "amount", -5000.00,
                        "idempotencyKey", UUID.randomUUID()), headers),
                JsonNode.class);
        assertThat(insufficientFundsResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(insufficientFundsResponse.getBody().get("code").asText()).isEqualTo("INSUFFICIENT_FUNDS");

        String start = LocalDate.now().minusDays(1).toString();
        String end = LocalDate.now().plusDays(1).toString();
        ResponseEntity<JsonNode> statementResponse = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/statements?customerId={customerId}&startDate={start}&endDate={end}",
                JsonNode.class,
                customerId,
                start,
                end);
        assertThat(statementResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statementResponse.getBody().get("accounts")).hasSize(1);
        assertThat(statementResponse.getBody().get("transactions").get("content")).hasSize(2);
    }
}
