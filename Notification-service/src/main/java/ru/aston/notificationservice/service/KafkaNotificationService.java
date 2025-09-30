package ru.aston.notificationservice.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.aston.notificationservice.dto.UserEvent;

@Getter
@RequiredArgsConstructor
@Service
public class KafkaNotificationService {
    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Value("${kafka.topic.user-actions}")
    private String topic;

    public void sendNotification(UserEvent event) {
        kafkaTemplate.send(topic, event);
    }
}
