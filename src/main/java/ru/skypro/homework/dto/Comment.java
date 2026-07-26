package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Комментарий к объявлению")
@Data
public class Comment {
    @Schema(description = "id автора комментария", example = "2", type = "integer", format = "int32")
    private Integer author;

    @Schema(description = "ссылка на аватар автора комментария", example = "/images/users/2.jpg")
    private String authorImage;

    @Schema(description = "имя создателя комментария", example = "Петр")
    private String authorFirstName;

    @Schema(description = "дата и время создания комментария в миллисекундах с 01.01.1970",
            example = "1717234567890", type = "integer", format = "int64")
    private Long createdAt;

    @Schema(description = "id комментария", example = "10", type = "integer", format = "int32")
    private Integer pk;

    @Schema(description = "текст комментария", example = "Хорошее объявление, спасибо!")
    private String text;
}