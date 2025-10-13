package ru.aston.userservice.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.aston.userservice.dto.*;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.mapper.UserMapper;
import ru.aston.userservice.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final UserMapper mapper;
    private final UserKafkaProducer kafkaProducer;

    @Override
    @Transactional
    public UserDto createUser(UserCreateDto dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email уже существует");
        }
        User user = mapper.toEntity(dto);
        User savedUser = repository.save(user);
        kafkaProducer.sendUserEvent(new UserEvent(OperationType.CREATE,savedUser.getEmail()));
        return mapper.toDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        return mapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserDto updateUser(Long id, UserUpdateDto dto) {
        User user = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        mapper.updateEntity(dto, user);
        User updated = repository.save(user);
        return mapper.toDto(updated);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        String email = user.getEmail();
        repository.deleteById(id);
        kafkaProducer.sendUserEvent(new UserEvent(OperationType.DELETE,email));
    }
}
