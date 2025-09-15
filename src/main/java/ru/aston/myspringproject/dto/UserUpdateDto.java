package ru.aston.myspringproject.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateDto {
    @NotBlank(message = "Поле name должно быть заполнено")
    private String name;

    @Email(message = "Email должен быть корректным")
    @NotBlank(message = "Email должен быть заполнен")
    private String email;

    @Min(0)
    @Max(120)
    private Integer age;
}

