package ru.aston.userservice;

import jakarta.validation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserUpdateDto;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Валидация DTO классов")
class DtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Валидация UserCreateDto: ошибки при некорректных данных, успех при корректных")
    void userCreateDtoValidation() {
        UserCreateDto invalidDto = new UserCreateDto("", "invalid-email", -5);
        Set<ConstraintViolation<UserCreateDto>> violations = validator.validate(invalidDto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));

        UserCreateDto validDto = new UserCreateDto("User1", "user1@example.com", 25);
        assertTrue(validator.validate(validDto).isEmpty());
    }

    @Test
    @DisplayName("Валидация UserUpdateDto: ошибки при некорректных данных, успех при корректных")
    void userUpdateDtoValidation() {
        UserUpdateDto invalidDto = new UserUpdateDto("", "bademail", 130);
        Set<ConstraintViolation<UserUpdateDto>> violations = validator.validate(invalidDto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));

        UserUpdateDto validDto = new UserUpdateDto("User2", "user2@example.com", 40);
        assertTrue(validator.validate(validDto).isEmpty());
    }

    @Test
    @DisplayName("Валидация UserDto не требует ограничений, проверяем отсутствие ошибок")
    void userDtoValidation() {
        UserDto dto = new UserDto(1L, "User3", "user3@example.com", 20, LocalDateTime.now());
        assertTrue(validator.validate(dto).isEmpty());
    }
}
