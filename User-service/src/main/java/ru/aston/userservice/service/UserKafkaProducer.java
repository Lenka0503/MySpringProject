package ru.aston.userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.aston.userservice.dto.UserEvent;

@Service
@RequiredArgsConstructor
public class UserKafkaProducer {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Value("${kafka.topic.user-actions}")
    private String topic;

    public void sendUserEvent(UserEvent event) {
        kafkaTemplate.send(topic, event);
    }
}
