package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "Список комментариев")
@Data
public class Comments {
    @Schema(description = "общее количество комментариев", example = "7", type = "integer", format = "int32")
    private Integer count;

    @Schema(description = "список комментариев")
    private List<Comment> results;
}