package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "Список объявлений")
@Data
public class Ads {
    @Schema(description = "общее количество объявлений", example = "42", type = "integer", format = "int32")
    private Integer count;

    @Schema(description = "список объявлений")
    private List<Ad> results;
}