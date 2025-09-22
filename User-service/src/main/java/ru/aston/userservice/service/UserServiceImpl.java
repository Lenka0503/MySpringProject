package ru.aston.userservice.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserEvent;
import ru.aston.userservice.dto.UserUpdateDto;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.kafka.UserKafkaProducer;
import ru.aston.userservice.mapper.UserMapper;
import ru.aston.userservice.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final UserMapper mapper;
    private final UserKafkaProducer kafkaProducer;

    public UserServiceImpl(UserRepository repository, UserMapper mapper, UserKafkaProducer kafkaProducer) {
        this.repository = repository;
        this.mapper = mapper;
        this.kafkaProducer = kafkaProducer;
    }

    @Override
    public UserDto createUser(UserCreateDto dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email уже существует");
        }
        User user = mapper.toEntity(dto);
        User savedUser = repository.save(user);
        kafkaProducer.sendUserEvent(new UserEvent("CREATE",savedUser.getEmail()));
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
    public UserDto updateUser(Long id, UserUpdateDto dto) {
        User user = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        mapper.updateEntity(dto, user);
        User updated = repository.save(user);
        return mapper.toDto(updated);
    }

    @Override
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Пользователь не найден");
        }
        repository.deleteById(id);
    }
}
