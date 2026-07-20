package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;

@Schema(description = "Запрос на обновление пароля")
@Data
public class NewPassword {
    @Schema(description = "Текущий пароль", minLength = 8, maxLength = 16, example = "OldPass123")
    @NotBlank
    @Size(min = 8, max = 16)
    private String currentPassword;

    @Schema(description = "Новый пароль", minLength = 8, maxLength = 16, example = "NewStrongPass456")
    @NotBlank
    @Size(min = 8, max = 16)
    private String newPassword;
}