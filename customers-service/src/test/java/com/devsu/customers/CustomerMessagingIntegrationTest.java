package com.devsu.customers;

import static org.assertj.core.api.Assertions.assertThat;

import com.devsu.customers.presentation.dto.CustomerResponse;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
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
class CustomerMessagingIntegrationTest {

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
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;

    @Autowired
    private org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @LocalServerPort
    private int port;

    @Test
    void createsCustomerPersistsOutboxAndPublishesLifecycleEvent() {
        assertThat(jdbcTemplate.queryForObject("SHOW TimeZone", String.class)).isEqualTo("UTC");
        String queueName = "integration.customer.events." + UUID.randomUUID();
        Queue queue = new Queue(queueName, true, false, false);
        TopicExchange exchange = new TopicExchange("customer.lifecycle", true, false);
        rabbitAdmin.declareQueue(queue);
        rabbitAdmin.declareBinding(BindingBuilder.bind(queue).to(exchange).with("customer.created"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> request = Map.of(
                "firstName", "Taylor",
                "lastName", "Jordan",
                "gender", "NO_ESPECIFICADO",
                "age", 31,
                "idNumber", "IT-123456",
                "address", "Integration Street",
                "phoneNumber", "5550199",
                "password", "integration-password");
        ResponseEntity<CustomerResponse> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/customers",
                new HttpEntity<>(request, headers),
                CustomerResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().customerId()).isNotNull();
        assertThat(response.getBody().gender().getValue()).isEqualTo("NO_ESPECIFICADO");
        assertThat(response.getBody().status().getValue()).isEqualTo("ACTIVO");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customer_data.person WHERE id_number = ?",
                Integer.class,
                "IT-123456")).isEqualTo(1);
        ResponseEntity<CustomerResponse> customerLookup = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/v1/customers/" + response.getBody().customerId(),
                CustomerResponse.class);
        assertThat(customerLookup.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(customerLookup.getBody().customerId()).isEqualTo(response.getBody().customerId());

        Awaitility.await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            Object event = rabbitTemplate.receiveAndConvert(queueName, 1000);
            assertThat(event).isNotNull();
            String eventBody = event instanceof byte[] bytes
                    ? new String(bytes, java.nio.charset.StandardCharsets.UTF_8)
                    : event.toString();
            assertThat(eventBody).contains("CustomerCreatedEvent", response.getBody().customerId().toString());
        });
    }
}
