package ru.aston.notificationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${mail.from:no-reply@myspringproject.local}")
    private String from;

    public void sendWelcomeEmail(String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom(from);
        message.setSubject("Аккаунт создан");
        message.setText("Здравствуйте! Ваш аккаунт на сайте был успешно создан.");
        mailSender.send(message);
    }

    public void sendFarewellEmail(String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom(from);
        message.setSubject("Аккаунт удалён");
        message.setText("Здравствуйте! Ваш аккаунт был удалён.");
        mailSender.send(message);
    }
}
