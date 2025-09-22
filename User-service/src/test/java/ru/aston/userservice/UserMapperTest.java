package ru.aston.userservice;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserUpdateDto;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.mapper.UserMapper;

import java.time.LocalDateTime;

@SpringBootTest
@DisplayName("Юнит-тесты для UserMapper")
class UserMapperTest {

    @Autowired
    private UserMapper mapper;

    @Test
    @DisplayName("toDto должен корректно мапить все поля")
    void toDto_shouldMapAllFields() {
        User user = User.builder()
                .id(1L)
                .name("Lena")
                .email("lena@example.com")
                .age(30)
                .createdAt(LocalDateTime.of(2025, 9, 14, 23, 0))
                .build();

        UserDto dto = mapper.toDto(user);

        assertNotNull(dto);
        assertEquals(user.getId(), dto.id());
        assertEquals(user.getName(), dto.name());
        assertEquals(user.getEmail(), dto.email());
        assertEquals(user.getAge(), dto.age());
        assertEquals(user.getCreatedAt(), dto.createdAt());
    }

    @Test
    @DisplayName("toDto должен возвращать null, если входящий User равен null")
    void toDto_shouldReturnNull_whenUserIsNull() {
        assertNull(mapper.toDto(null));
    }

    @Test
    @DisplayName("toEntity должен корректно мапить все поля из UserCreateDto")
    void toEntity_shouldMapAllFields() {
        UserCreateDto dto = new UserCreateDto("Masha", "masha@example.com", 25);

        User user = mapper.toEntity(dto);

        assertNotNull(user);
        assertNull(user.getId(), "id не должен устанавливаться из DTO");
        assertEquals(dto.name(), user.getName());
        assertEquals(dto.email(), user.getEmail());
        assertEquals(dto.age(), user.getAge());
        assertNull(user.getCreatedAt(), "createdAt не должен устанавливаться");
    }

    @Test
    @DisplayName("toEntity должен возвращать null, если входящий DTO равен null")
    void toEntity_shouldReturnNull_whenDtoIsNull() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    @DisplayName("updateEntity должен обновлять все изменяемые поля")
    void updateEntity_shouldUpdateAllFields() {
        UserUpdateDto dto = new UserUpdateDto("Tima", "tima@example.com", 10);

        User user = User.builder()
                .id(5L)
                .name("Old Name")
                .email("old@example.com")
                .age(50)
                .createdAt(LocalDateTime.now())
                .build();

        mapper.updateEntity(dto, user);

        assertEquals(dto.name(), user.getName());
        assertEquals(dto.email(), user.getEmail());
        assertEquals(dto.age(), user.getAge());
        assertEquals(5L, user.getId(), "id не должен измениться");
        assertNotNull(user.getCreatedAt(), "createdAt не должен измениться");
    }

    @Test
    @DisplayName("updateEntity не должен ничего делать, если dto или user равны null")
    void updateEntity_shouldDoNothing_whenDtoOrUserIsNull() {
        User user = User.builder().build();

        mapper.updateEntity(null, user);
        mapper.updateEntity(new UserUpdateDto(null, null, 0), null);

        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getAge());
    }
}
