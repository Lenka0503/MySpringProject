package ru.aston.notificationservice.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.aston.notificationservice.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@Validated
public class NotificationController {

    private final NotificationService notificationService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public NotificationController(NotificationService notificationService, KafkaTemplate<String, String> kafkaTemplate) {
        this.notificationService = notificationService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(
            @RequestParam @NotBlank @Email String email,
            @RequestParam @NotBlank String operation
    ) {

        String message = email + ";" + operation.toUpperCase();
        kafkaTemplate.send("user-actions", email, message);

        return ResponseEntity.ok("Notification request sent to Kafka");
    }

    @KafkaListener(topics = "user-actions", groupId = "notification-group")
    public void listenToKafka(String message) {
        String[] messageParts = message.split(";");
        String userEmail = messageParts[0];
        String action = messageParts[1];

        if ("CREATE".equalsIgnoreCase(action)) {
            notificationService.sendWelcomeEmail(userEmail);
        } else if ("DELETE".equalsIgnoreCase(action)) {
            notificationService.sendFarewellEmail(userEmail);
        }
    }
}
