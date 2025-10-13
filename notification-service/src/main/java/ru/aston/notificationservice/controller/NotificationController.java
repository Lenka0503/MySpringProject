package ru.aston.notificationservice.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.aston.notificationservice.dto.OperationType;
import ru.aston.notificationservice.dto.UserEvent;
import ru.aston.notificationservice.service.KafkaNotificationService;
import ru.aston.notificationservice.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@Validated
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final KafkaNotificationService kafkaNotificationService;

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(
            @RequestParam @NotBlank OperationType operation,
            @RequestParam @NotBlank @Email String email
    ) {
        UserEvent event = new UserEvent(operation, email);
        switch (event.operation()) {
            case CREATE -> notificationService.sendWelcomeEmail(email);
            case DELETE -> notificationService.sendFarewellEmail(email);
        }
        return ResponseEntity.ok("Письмо отправлено: " + event);
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publishEvent(
            @RequestParam @NotBlank OperationType operation,
            @RequestParam @NotBlank @Email String email
    ) {
        UserEvent event = new UserEvent(operation, email);
        kafkaNotificationService.sendNotification(event);
        return ResponseEntity.ok("Событие отправлено в Kafka: " + event);
    }
}
