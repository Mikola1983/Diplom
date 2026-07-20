package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;

@Schema(description = "Запрос на создание или обновление комментария")
@Data
public class CreateOrUpdateComment {
    @Schema(description = "Текст комментария", minLength = 8, maxLength = 64, example = "Отличное предложение, хочу купить!")
    @NotBlank
    @Size(min = 8, max = 64)
    private String text;
}