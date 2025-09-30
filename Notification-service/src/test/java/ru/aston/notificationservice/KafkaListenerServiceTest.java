package ru.aston.notificationservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ru.aston.notificationservice.dto.OperationType;
import ru.aston.notificationservice.dto.UserEvent;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class KafkaListenerServiceTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private KafkaListenerService listenerService;

    @Test
    @DisplayName("При событии CREATE вызывается sendWelcomeEmail")
    void listen_createEvent_callsWelcomeEmail() {
        UserEvent event = new UserEvent(OperationType.CREATE, "user@test.com");

        listenerService.listen(event);

        verify(notificationService).sendWelcomeEmail("user@test.com");
    }

    @Test
    @DisplayName("При событии DELETE вызывается sendFarewellEmail")
    void listen_deleteEvent_callsFarewellEmail() {
        UserEvent event = new UserEvent(OperationType.DELETE, "user@test.com");

        listenerService.listen(event);

        verify(notificationService).sendFarewellEmail("user@test.com");
    }

    @Test
    @DisplayName("При null-событии методы не вызываются")
    void listen_nullEvent_doesNothing() {
        listenerService.listen(null);

        verify(notificationService, never()).sendWelcomeEmail(null);
        verify(notificationService, never()).sendFarewellEmail(null);
    }
}
