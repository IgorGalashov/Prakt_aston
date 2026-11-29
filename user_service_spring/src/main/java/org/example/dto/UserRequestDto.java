package org.example.dto;

import jakarta.validation.constraints.*;

public record  UserRequestDto(
        @NotBlank(message = "Имя не может быть пустым")
        String name,
        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
        String email,
        @Min(value = 0, message = "Возраст не может быть отрицательным")
        @Max(value = 150, message = "Возраст не может превышать 150 лет")
        Integer age

)
{}
