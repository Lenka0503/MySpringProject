package ru.aston.userservice.mapper;

import org.springframework.stereotype.Component;
import ru.aston.userservice.dto.UserCreateDto;
import ru.aston.userservice.dto.UserDto;
import ru.aston.userservice.dto.UserUpdateDto;
import ru.aston.userservice.entity.User;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }

    public User toEntity(UserCreateDto dto) {
        if (dto == null) return null;
        return User.builder()
                .name(dto.name())
                .email(dto.email())
                .age(dto.age())
                .build();
    }

    public void updateEntity(UserUpdateDto dto, User user) {
        if (dto == null || user == null) return;
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setAge(dto.age());
    }
}
