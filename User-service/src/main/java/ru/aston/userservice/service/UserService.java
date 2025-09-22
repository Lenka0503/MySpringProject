package ru.aston.userservice.service;


import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserUpdateDto;

import java.util.List;

public interface UserService {

    UserDto createUser(UserCreateDto userCreateDto);

    UserDto getUserById(Long id);

    List<UserDto> getAllUsers();

    UserDto updateUser(Long id, UserUpdateDto userUpdateDto);

    void deleteUser(Long id);
}

