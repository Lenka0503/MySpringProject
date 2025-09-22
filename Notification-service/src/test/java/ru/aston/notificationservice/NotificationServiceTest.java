package ru.aston.notificationservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import ru.aston.notificationservice.service.NotificationService;

import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Mock
    private JavaMailSender javaMailSender;

    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(javaMailSender);
    }

    @Test
    void sendWelcomeEmail() {
        String email = "user@example.com";

        notificationService.sendWelcomeEmail(email);

        verify(javaMailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendFarewellEmail() {
        String email = "user@example.com";

        notificationService.sendFarewellEmail(email);

        verify(javaMailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}
