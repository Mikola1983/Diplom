package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Информация о пользователе")
@Data
public class User {
    @Schema(description = "id пользователя", example = "1", type = "integer", format = "int32")
    private Integer id;

    @Schema(description = "логин пользователя", example = "ivan_ivanov")
    private String email;

    @Schema(description = "имя пользователя", example = "Иван")
    private String firstName;

    @Schema(description = "фамилия пользователя", example = "Иванов")
    private String lastName;

    @Schema(description = "телефон пользователя", example = "+79991234567")
    private String phone;

    @Schema(description = "роль пользователя", example = "USER", allowableValues = {"USER", "ADMIN"})
    private String role;

    @Schema(description = "ссылка на аватар пользователя", example = "/images/users/1.jpg")
    private String image;
}