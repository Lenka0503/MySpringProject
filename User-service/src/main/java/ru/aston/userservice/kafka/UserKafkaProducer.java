package ru.aston.userservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.aston.userservice.dto.UserEvent;

@Component
public class UserKafkaProducer {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final String topic = "user-events";

    public UserKafkaProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserEvent(UserEvent event) {
        kafkaTemplate.send(topic, event.email(), event);
    }
}
