package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;

@Schema(description = "Запрос на регистрацию пользователя")
@Data
public class Register {
    @Schema(description = "Логин пользователя", minLength = 4, maxLength = 32, example = "john_doe")
    @NotBlank
    @Size(min = 4, max = 32)
    private String username;

    @Schema(description = "Пароль пользователя", minLength = 8, maxLength = 16, example = "StrongPass123")
    @NotBlank
    @Size(min = 8, max = 16)
    private String password;

    @Schema(description = "Имя пользователя", minLength = 2, maxLength = 16, example = "John")
    @NotBlank
    @Size(min = 2, max = 16)
    private String firstName;

    @Schema(description = "Фамилия пользователя", minLength = 2, maxLength = 16, example = "Doe")
    @NotBlank
    @Size(min = 2, max = 16)
    private String lastName;

    @Schema(description = "Телефон пользователя", example = "+7 (999) 123-45-67")
    @Pattern(regexp = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    private String phone;

    @Schema(description = "Роль пользователя", allowableValues = {"USER", "ADMIN"}, example = "USER")
    private String role;
}