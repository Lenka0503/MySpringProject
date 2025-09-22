package ru.aston.notificationservice.service;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@EnableKafka
public class NotificationService {

    private final JavaMailSender javaMailSender;

    @Autowired
    public NotificationService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    @KafkaListener(topics = "user-actions", groupId = "notification-group")
    public void listen(ConsumerRecord<String, String> record) {
        String message = record.value();
        System.out.println("Received message: " + message);

        String[] messageParts = message.split(";");
        String userEmail = messageParts[0];
        String action = messageParts[1];

        if ("CREATE".equals(action)) {
            sendWelcomeEmail(userEmail);
        } else if ("DELETE".equals(action)) {
            sendFarewellEmail(userEmail);
        }
    }

    public void sendWelcomeEmail(String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Welcome Notification");
        message.setText("Здравствуйте! Ваш аккаунт на сайте был успешно создан.");

        javaMailSender.send(message);
        System.out.printf("Sending Welcome email to %s%n", email);
    }

    public void sendFarewellEmail(String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Delete Notification");
        message.setText("Здравствуйте! Ваш аккаунт был удалён.");

        javaMailSender.send(message);
        System.out.printf("Sending Farewell email to %s%n", email);
    }
}
