package ru.aston.notificationservice.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import ru.aston.notificationservice.dto.UserEvent;
import ru.aston.notificationservice.dto.OperationType;

@Service
@RequiredArgsConstructor
public class KafkaListenerService {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${kafka.topic.user-actions}", groupId = "notification-group")
    public void listen(UserEvent event) {

        OperationType operationType = event.operation();

        switch (operationType) {
            case CREATE:
                notificationService.sendWelcomeEmail(event.email());
                break;
            case DELETE:
                notificationService.sendFarewellEmail(event.email());
                break;
            default:
                throw new IllegalArgumentException("Unhandled operation type: " + operationType);
        }
    }
}
