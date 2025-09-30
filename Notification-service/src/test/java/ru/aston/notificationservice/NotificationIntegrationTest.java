package ru.aston.notificationservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.aston.notificationservice.dto.OperationType;
import ru.aston.notificationservice.dto.UserEvent;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class NotificationIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Container
    static GenericContainer<?> mailhog = new GenericContainer<>("mailhog/mailhog")
            .withExposedPorts(1025, 8025);

    @Test
    @DisplayName("Интеграция: отправка письма при вызове API")
    void sendNotification_createsEmailInMailhog() {
        String baseUrl = "http://localhost:" + port + "/api/notifications/send";

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "?email=user@test.com&operation=CREATE",
                null,
                String.class
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("Письмо отправлено");

        String mailhogUrl = "http://" + mailhog.getHost() + ":" + mailhog.getMappedPort(8025) + "/api/v2/messages";

        String messagesJson = restTemplate.getForObject(mailhogUrl, String.class);
        assertThat(messagesJson).contains("user@test.com");
        assertThat(messagesJson).contains("Аккаунт создан");
    }
}
