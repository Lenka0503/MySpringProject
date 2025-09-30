package ru.aston.notificationservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserEvent(
        @NotNull OperationType operation,
        @NotBlank @Email String email
) {
}
