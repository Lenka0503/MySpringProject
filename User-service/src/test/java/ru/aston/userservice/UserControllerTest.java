package ru.aston.userservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.aston.userservice.controller.UserController;
import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserUpdateDto;
import ru.aston.userservice.service.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDto userDto;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @BeforeEach
    void setup() {
        userDto = new UserDto(
                1L,
                "Lena",
                "lena@example.com",
                30,
                LocalDateTime.of(2025, 9, 14, 18, 0, 0)
        );
    }

    @Test
    @DisplayName("GET /api/users/{id} возвращает пользователя с полем createdAt")
    void testGetUserById() throws Exception {
        when(userService.getUserById(1L)).thenReturn(userDto);

        mockMvc.perform(get("/api/users/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userDto.id()))
                .andExpect(jsonPath("$.name").value(userDto.name()))
                .andExpect(jsonPath("$.email").value(userDto.email()))
                .andExpect(jsonPath("$.age").value(userDto.age()))
                .andExpect(jsonPath("$.createdAt").value(userDto.createdAt().format(formatter)));
    }

    @Test
    @DisplayName("GET /api/users возвращает список пользователей с полем createdAt")
    void testGetAllUsers() throws Exception {
        UserDto user2 = new UserDto(
                2L,
                "Masha",
                "masha@example.com",
                25,
                LocalDateTime.of(2025, 9, 14, 20, 30, 0)
        );

        when(userService.getAllUsers()).thenReturn(List.of(userDto, user2));

        mockMvc.perform(get("/api/users")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(userDto.id()))
                .andExpect(jsonPath("$[0].createdAt").value(userDto.createdAt().format(formatter)))
                .andExpect(jsonPath("$[1].id").value(user2.id()))
                .andExpect(jsonPath("$[1].createdAt").value(user2.createdAt().format(formatter)));
    }

    @Test
    @DisplayName("POST /api/users создаёт пользователя и возвращает createdAt")
    void testCreateUser() throws Exception {
        UserCreateDto createDto = new UserCreateDto("New User", "newuser@example.com", 22);

        UserDto createdUser = new UserDto(
                10L,
                createDto.name(),
                createDto.email(),
                createDto.age(),
                LocalDateTime.now()
        );

        when(userService.createUser(any(UserCreateDto.class))).thenReturn(createdUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(createdUser.id()))
                .andExpect(jsonPath("$.name").value(createdUser.name()))
                .andExpect(jsonPath("$.email").value(createdUser.email()))
                .andExpect(jsonPath("$.age").value(createdUser.age()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    @DisplayName("PUT /api/users/{id} обновляет пользователя, поле createdAt не меняется")
    void testUpdateUser() throws Exception {
        UserUpdateDto updateDto = new UserUpdateDto("Updated Name", "updated@example.com", 35);

        UserDto updatedUser = new UserDto(
                1L,
                updateDto.name(),
                updateDto.email(),
                updateDto.age(),
                userDto.createdAt()
        );

        when(userService.updateUser(eq(1L), any(UserUpdateDto.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updatedUser.id()))
                .andExpect(jsonPath("$.name").value(updatedUser.name()))
                .andExpect(jsonPath("$.email").value(updatedUser.email()))
                .andExpect(jsonPath("$.age").value(updatedUser.age()))
                .andExpect(jsonPath("$.createdAt").value(updatedUser.createdAt().format(formatter)));
    }

    @Test
    @DisplayName("DELETE /api/users/{id} удаляет пользователя")
    void testDeleteUser() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }
}
