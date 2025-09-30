package ru.aston.userservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.aston.userservice.dto.*;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Валидация DTO классов")
class UserDtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void userCreateDto_invalid_returnsViolations() {
        UserCreateDto invalidDto = new UserCreateDto("", "invalid-email", -5);

        Set<ConstraintViolation<UserCreateDto>> violations = validator.validate(invalidDto);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("name", "email", "age");
    }

    @Test
    void userCreateDto_valid_returnsNoViolations() {
        UserCreateDto validDto = new UserCreateDto("User1", "user1@example.com", 25);

        assertThat(validator.validate(validDto)).isEmpty();
    }

    @Test
    void userUpdateDto_invalid_returnsViolations() {
        UserUpdateDto invalidDto = new UserUpdateDto("", "bademail", 130);

        Set<ConstraintViolation<UserUpdateDto>> violations = validator.validate(invalidDto);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("name", "email", "age");
    }

    @Test
    void userUpdateDto_valid_returnsNoViolations() {
        UserUpdateDto validDto = new UserUpdateDto("User2", "user2@example.com", 40);

        assertThat(validator.validate(validDto)).isEmpty();
    }

    @Test
    void userEvent_invalid_returnsViolations() {
        UserEvent invalidEvent = new UserEvent(null, "not-an-email");

        Set<ConstraintViolation<UserEvent>> violations = validator.validate(invalidEvent);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("operation", "email");
    }

    @Test
    void userEvent_valid_returnsNoViolations() {
        UserEvent validEvent = new UserEvent(OperationType.CREATE, "user@test.com");

        assertThat(validator.validate(validEvent)).isEmpty();
    }
}
