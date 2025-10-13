package ru.aston.notificationservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.kafka.core.KafkaTemplate;
import ru.aston.notificationservice.dto.OperationType;
import ru.aston.notificationservice.dto.UserEvent;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaNotificationServiceTest {

    @Mock
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @InjectMocks
    private KafkaNotificationService service;

    @Test
    @DisplayName("Отправка события в Kafka")
    void sendNotification_sendsEventToKafka() {
        UserEvent event = new UserEvent(OperationType.CREATE, "user@test.com");

        service.sendNotification(event);

        verify(kafkaTemplate).send("user-actions", event);
    }
}
