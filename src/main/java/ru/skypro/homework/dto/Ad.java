package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Краткое представление объявления")
@Data
public class Ad {
    @Schema(description = "id автора объявления", example = "1", type = "integer", format = "int32")
    private Integer author;

    @Schema(description = "ссылка на картинку объявления", example = "/images/ads/1.jpg")
    private String image;

    @Schema(description = "id объявления", example = "5", type = "integer", format = "int32")
    private Integer pk;

    @Schema(description = "цена объявления", example = "15000", type = "integer", format = "int32")
    private Integer price;

    @Schema(description = "заголовок объявления", example = "Продам велосипед")
    private String title;

}