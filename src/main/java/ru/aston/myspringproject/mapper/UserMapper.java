package ru.aston.myspringproject.mapper;

import org.springframework.stereotype.Component;
import ru.aston.myspringproject.dto.UserCreateDto;
import ru.aston.myspringproject.dto.UserDto;
import ru.aston.myspringproject.dto.UserUpdateDto;
import ru.aston.myspringproject.entity.User;


@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public User toEntity(UserCreateDto dto) {
        if (dto == null) return null;
        return User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .age(dto.getAge())
                .build();
    }

    public void updateEntity(UserUpdateDto dto, User user) {
        if (dto == null || user == null) return;
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAge(dto.getAge());
    }
}

