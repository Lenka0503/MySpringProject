package ru.aston.userservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.aston.userservice.dto.UserEvent;

@Service
@RequiredArgsConstructor
public class UserKafkaProducer {

    private static final Logger logger = LoggerFactory.getLogger(UserKafkaProducer.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Value("${kafka.topic.user-actions}")
    private String topic;

    @CircuitBreaker(name = "userKafkaCircuitBreaker", fallbackMethod = "fallbackSendEvent")
    public void sendUserEvent(UserEvent event) {
        kafkaTemplate.send(topic, event);
    }

    @SuppressWarnings("unused")
    public void fallbackSendEvent(UserEvent event, Throwable t) {
        logger.error("Circuit Breaker triggered for user event: {}. Fallback activated due to: {}", event, t.getMessage());
    }
}
