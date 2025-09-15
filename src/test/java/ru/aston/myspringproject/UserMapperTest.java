package ru.aston.myspringproject;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.aston.myspringproject.dto.UserCreateDto;
import ru.aston.myspringproject.dto.UserDto;
import ru.aston.myspringproject.dto.UserUpdateDto;
import ru.aston.myspringproject.entity.User;
import ru.aston.myspringproject.mapper.UserMapper;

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
        assertEquals(user.getId(), dto.getId());
        assertEquals(user.getName(), dto.getName());
        assertEquals(user.getEmail(), dto.getEmail());
        assertEquals(user.getAge(), dto.getAge());
        assertEquals(user.getCreatedAt(), dto.getCreatedAt());
    }

    @Test
    @DisplayName("toDto должен возвращать null, если входящий User равен null")
    void toDto_shouldReturnNull_whenUserIsNull() {
        assertNull(mapper.toDto(null));
    }

    @Test
    @DisplayName("toEntity должен корректно мапить все поля из UserCreateDto")
    void toEntity_shouldMapAllFields() {
        UserCreateDto dto = UserCreateDto.builder()
                .name("Masha")
                .email("masha@example.com")
                .age(25)
                .build();

        User user = mapper.toEntity(dto);

        assertNotNull(user);
        assertNull(user.getId(), "id не должен устанавливаться из DTO");
        assertEquals(dto.getName(), user.getName());
        assertEquals(dto.getEmail(), user.getEmail());
        assertEquals(dto.getAge(), user.getAge());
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
        UserUpdateDto dto = UserUpdateDto.builder()
                .name("Tima")
                .email("tima@example.com")
                .age(10)
                .build();

        User user = User.builder()
                .id(5L)
                .name("Old Name")
                .email("old@example.com")
                .age(50)
                .createdAt(LocalDateTime.now())
                .build();

        mapper.updateEntity(dto, user);

        assertEquals(dto.getName(), user.getName());
        assertEquals(dto.getEmail(), user.getEmail());
        assertEquals(dto.getAge(), user.getAge());
        assertEquals(5L, user.getId(), "id не должен измениться");
        assertNotNull(user.getCreatedAt(), "createdAt не должен измениться");
    }

    @Test
    @DisplayName("updateEntity не должен ничего делать, если dto или user равны null")
    void updateEntity_shouldDoNothing_whenDtoOrUserIsNull() {
        User user = User.builder().build();

        mapper.updateEntity(null, user);
        mapper.updateEntity(UserUpdateDto.builder().build(), null);

        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getAge());
    }
}
