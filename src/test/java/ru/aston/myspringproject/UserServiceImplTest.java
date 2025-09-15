package ru.aston.myspringproject;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.myspringproject.dto.UserCreateDto;
import ru.aston.myspringproject.dto.UserDto;
import ru.aston.myspringproject.dto.UserUpdateDto;
import ru.aston.myspringproject.entity.User;
import ru.aston.myspringproject.mapper.UserMapper;
import ru.aston.myspringproject.repository.UserRepository;
import ru.aston.myspringproject.service.UserServiceImpl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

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

        userDto = UserDto.builder()
                .id(1L)
                .name("Lena")
                .email("lena@example.com")
                .age(30)
                .createdAt(user.getCreatedAt())
                .build();

        createDto = UserCreateDto.builder()
                .name("Lena")
                .email("lena@example.com")
                .age(30)
                .build();

        updateDto = UserUpdateDto.builder()
                .name("Masha")
                .email("masha@example.com")
                .age(31)
                .build();
    }

    @Test
    @DisplayName("Создание пользователя — успешно")
    void createUser_Success() {
        when(repository.existsByEmail(createDto.getEmail())).thenReturn(false);
        when(mapper.toEntity(createDto)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(userDto);

        UserDto result = service.createUser(createDto);

        assertEquals(userDto, result);
        verify(repository).existsByEmail(createDto.getEmail());
        verify(repository).save(user);
        verify(mapper).toEntity(createDto);
        verify(mapper).toDto(user);
    }

    @Test
    @DisplayName("Создание пользователя — email уже существует, выбрасывается исключение")
    void createUser_EmailExists_ThrowsException() {
        when(repository.existsByEmail(createDto.getEmail())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createUser(createDto));

        assertEquals("Email уже существует", ex.getMessage());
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

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.getUserById(1L));

        assertEquals("Пользователь не найден", ex.getMessage());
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
            entity.setName(dto.getName());
            entity.setEmail(dto.getEmail());
            entity.setAge(dto.getAge());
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

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.updateUser(1L, updateDto));

        assertEquals("Пользователь не найден", ex.getMessage());
    }

    @Test
    @DisplayName("Удаление пользователя — успешно")
    void deleteUser_Success() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteUser(1L);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Удаление пользователя — пользователь не найден, выбрасывается исключение")
    void deleteUser_NotFound_ThrowsException() {
        when(repository.existsById(1L)).thenReturn(false);

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> service.deleteUser(1L));

        assertEquals("Пользователь не найден", ex.getMessage());
        verify(repository, never()).deleteById(any());
    }
}

