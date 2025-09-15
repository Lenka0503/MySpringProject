package ru.aston.myspringproject.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.aston.myspringproject.dto.UserCreateDto;
import ru.aston.myspringproject.dto.UserDto;
import ru.aston.myspringproject.dto.UserUpdateDto;
import ru.aston.myspringproject.entity.User;
import ru.aston.myspringproject.mapper.UserMapper;
import ru.aston.myspringproject.repository.UserRepository;


import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    public UserServiceImpl(UserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public UserDto createUser(UserCreateDto dto) {
        if (repository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email уже существует");
        }
        User user = mapper.toEntity(dto);
        User saved = repository.save(user);
        return mapper.toDto(saved);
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

