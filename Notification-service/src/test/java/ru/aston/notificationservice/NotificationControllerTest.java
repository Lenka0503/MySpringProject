package ru.aston.notificationservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;

import ru.aston.notificationservice.controller.NotificationController;
import ru.aston.notificationservice.service.NotificationService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private NotificationController notificationController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(notificationController).build();
    }

    @Test
    void sendNotification_createUser() throws Exception {
        String email = "user@example.com";
        String operation = "CREATE";

        // Send message to Kafka
        doNothing().when(kafkaTemplate).send(eq("user-actions"), eq(email), eq(email + ";" + operation.toUpperCase()));

        // Perform POST request
        mockMvc.perform(post("/api/notifications/send")
                        .param("email", email)
                        .param("operation", operation)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification request sent to Kafka"));

        // Verify Kafka interaction
        verify(kafkaTemplate, times(1)).send(eq("user-actions"), eq(email), eq(email + ";" + operation.toUpperCase()));
    }

    @Test
    void sendNotification_invalidOperation() throws Exception {
        mockMvc.perform(post("/api/notifications/send")
                        .param("email", "user@example.com")
                        .param("operation", "INVALID")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isBadRequest());
    }
}
