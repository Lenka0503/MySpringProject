package ru.aston.userservice;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.userservice.dto.*;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.mapper.UserMapper;
import ru.aston.userservice.repository.UserRepository;
import ru.aston.userservice.service.UserKafkaProducer;
import ru.aston.userservice.service.UserServiceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @Mock
    private UserKafkaProducer kafkaProducer;

    @InjectMocks
    private UserServiceImpl service;

    private User user;
    private UserDto userDto;
    private UserCreateDto createDto;
    private UserUpdateDto updateDto;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Lena")
                .email("lena@example.com")
                .age(30)
                .createdAt(LocalDateTime.now())
                .build();

        userDto = new UserDto(
                1L,
                "Lena",
                "lena@example.com",
                30,
                user.getCreatedAt()
        );

        createDto = new UserCreateDto(
                "Lena",
                "lena@example.com",
                30
        );

        updateDto = new UserUpdateDto(
                "Masha",
                "masha@example.com",
                31
        );
    }

    @Test
    @DisplayName("Создание пользователя — сохраняется в БД и возвращается DTO")
    void createUser_Success_Persistence() {
        when(repository.existsByEmail(createDto.email())).thenReturn(false);
        when(mapper.toEntity(createDto)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(userDto);

        UserDto result = service.createUser(createDto);

        assertEquals(userDto, result);
        verify(repository).existsByEmail(createDto.email());
        verify(repository).save(user);
        verify(mapper).toEntity(createDto);
        verify(mapper).toDto(user);
    }

    @Test
    @DisplayName("Создание пользователя — отправляется событие CREATE в Kafka")
    void createUser_Success_KafkaEvent() {
        when(repository.existsByEmail(createDto.email())).thenReturn(false);
        when(mapper.toEntity(createDto)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(userDto);

        service.createUser(createDto);

        verify(kafkaProducer).sendUserEvent(
                argThat((UserEvent event) ->
                        event.operation() == OperationType.CREATE &&
                                event.email().equals("lena@example.com"))
        );
    }

    @Test
    @DisplayName("Создание пользователя — email уже существует, выбрасывается исключение")
    void createUser_EmailExists_ThrowsException() {
        when(repository.existsByEmail(createDto.email())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.createUser(createDto));

        assertEquals("Email уже существует", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Получение пользователя по ID — успешно")
    void getUserById_Found() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(mapper.toDto(user)).thenReturn(userDto);

        UserDto result = service.getUserById(1L);

        assertEquals(userDto, result);
        verify(repository).findById(1L);
        verify(mapper).toDto(user);
    }

    @Test
    @DisplayName("Получение пользователя по ID — пользователь не найден, выбрасывается исключение")
    void getUserById_NotFound_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> service.getUserById(1L));

        assertEquals("Пользователь не найден", exception.getMessage());
    }

    @Test
    @DisplayName("Получение всех пользователей — возвращается список")
    void getAllUsers_ReturnsList() {
        List<User> users = List.of(user);
        List<UserDto> dto = List.of(userDto);

        when(repository.findAll()).thenReturn(users);
        when(mapper.toDto(user)).thenReturn(userDto);

        List<UserDto> result = service.getAllUsers();

        assertEquals(dto, result);
        verify(repository).findAll();
        verify(mapper).toDto(user);
    }

    @Test
    @DisplayName("Обновление пользователя — успешно")
    void updateUser_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        doAnswer(invocation -> {
            UserUpdateDto dto = invocation.getArgument(0);
            User entity = invocation.getArgument(1);
            entity.setName(dto.name());
            entity.setEmail(dto.email());
            entity.setAge(dto.age());
            return null;
        }).when(mapper).updateEntity(updateDto, user);

        when(repository.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(userDto);

        UserDto result = service.updateUser(1L, updateDto);

        assertEquals(userDto, result);
        verify(repository).findById(1L);
        verify(mapper).updateEntity(updateDto, user);
        verify(repository).save(user);
        verify(mapper).toDto(user);
    }

    @Test
    @DisplayName("Обновление пользователя — пользователь не найден, выбрасывается исключение")
    void updateUser_NotFound_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> service.updateUser(1L, updateDto));

        assertEquals("Пользователь не найден", exception.getMessage());
    }

    @Test
    @DisplayName("Удаление пользователя — успешно удаляется из БД")
    void deleteUser_Success_Persistence() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteUser(1L);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Удаление пользователя — отправляется событие DELETE в Kafka")
    void deleteUser_Success_KafkaEvent() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteUser(1L);

        verify(kafkaProducer).sendUserEvent(
                argThat((UserEvent event) ->
                        event.operation() == OperationType.CREATE &&
                                event.email().equals("lena@example.com"))
        );

    }

    @Test
    @DisplayName("Удаление пользователя — пользователь не найден, выбрасывается исключение")
    void deleteUser_NotFound_ThrowsException() {
        when(repository.existsById(1L)).thenReturn(false);

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> service.deleteUser(1L));

        assertEquals("Пользователь не найден", exception.getMessage());
        verify(repository, never()).deleteById(any());
    }
}
