package ru.aston.myspringproject;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import ru.aston.myspringproject.controller.UserController;
import ru.aston.myspringproject.dto.UserCreateDto;
import ru.aston.myspringproject.dto.UserDto;
import ru.aston.myspringproject.dto.UserUpdateDto;
import ru.aston.myspringproject.service.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@ContextConfiguration(classes = {UserController.class, UserControllerTest.TestConfig.class})
class UserControllerTest {

    @Configuration
    static class TestConfig {
        @Bean
        @Primary
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService; // мок из TestConfig

    @Autowired
    private ObjectMapper objectMapper;

    private UserDto userDto;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @BeforeEach
    void setup() {
        userDto = UserDto.builder()
                .id(1L)
                .name("Lena")
                .email("lena@example.com")
                .age(30)
                .createdAt(LocalDateTime.of(2025, 9, 14, 18, 0, 0))
                .build();
    }

    @Test
    @DisplayName("GET /api/users/{id} возвращает пользователя с полем createdAt")
    void testGetUserById() throws Exception {
        when(userService.getUserById(1L)).thenReturn(userDto);

        mockMvc.perform(get("/api/users/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userDto.getId()))
                .andExpect(jsonPath("$.name").value(userDto.getName()))
                .andExpect(jsonPath("$.email").value(userDto.getEmail()))
                .andExpect(jsonPath("$.age").value(userDto.getAge()))
                .andExpect(jsonPath("$.createdAt").value(userDto.getCreatedAt().format(formatter)));
    }

    @Test
    @DisplayName("GET /api/users возвращает список пользователей с полем createdAt")
    void testGetAllUsers() throws Exception {
        UserDto user2 = UserDto.builder()
                .id(2L)
                .name("Masha")
                .email("masha@example.com")
                .age(25)
                .createdAt(LocalDateTime.of(2025, 9, 14, 20, 30, 0))
                .build();

        when(userService.getAllUsers()).thenReturn(List.of(userDto, user2));

        mockMvc.perform(get("/api/users")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(userDto.getId()))
                .andExpect(jsonPath("$[0].createdAt").value(userDto.getCreatedAt().format(formatter)))
                .andExpect(jsonPath("$[1].id").value(user2.getId()))
                .andExpect(jsonPath("$[1].createdAt").value(user2.getCreatedAt().format(formatter)));
    }

    @Test
    @DisplayName("POST /api/users создаёт пользователя и возвращает createdAt")
    void testCreateUser() throws Exception {
        UserCreateDto createDto = UserCreateDto.builder()
                .name("New User")
                .email("newuser@example.com")
                .age(22)
                .build();

        UserDto createdUser = UserDto.builder()
                .id(10L)
                .name(createDto.getName())
                .email(createDto.getEmail())
                .age(createDto.getAge())
                .createdAt(LocalDateTime.now())
                .build();

        when(userService.createUser(any(UserCreateDto.class))).thenReturn(createdUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(createdUser.getId()))
                .andExpect(jsonPath("$.name").value(createdUser.getName()))
                .andExpect(jsonPath("$.email").value(createdUser.getEmail()))
                .andExpect(jsonPath("$.age").value(createdUser.getAge()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    @DisplayName("PUT /api/users/{id} обновляет пользователя, поле createdAt не меняется")
    void testUpdateUser() throws Exception {
        UserUpdateDto updateDto = UserUpdateDto.builder()
                .name("Updated Name")
                .email("updated@example.com")
                .age(35)
                .build();

        UserDto updatedUser = UserDto.builder()
                .id(1L)
                .name(updateDto.getName())
                .email(updateDto.getEmail())
                .age(updateDto.getAge())
                .createdAt(userDto.getCreatedAt()) // createdAt обычно не меняется
                .build();

        when(userService.updateUser(eq(1L), any(UserUpdateDto.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updatedUser.getId()))
                .andExpect(jsonPath("$.name").value(updatedUser.getName()))
                .andExpect(jsonPath("$.email").value(updatedUser.getEmail()))
                .andExpect(jsonPath("$.age").value(updatedUser.getAge()))
                .andExpect(jsonPath("$.createdAt").value(updatedUser.getCreatedAt().format(formatter)));
    }

    @Test
    @DisplayName("DELETE /api/users/{id} удаляет пользователя")
    void testDeleteUser() throws Exception {
        Mockito.doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }
}

