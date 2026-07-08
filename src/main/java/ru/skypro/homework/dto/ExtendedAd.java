package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Расширенная информация об объявлении с данными автора")
@Data
public class ExtendedAd {
    @Schema(description = "id объявления", example = "5", type = "integer", format = "int32")
    private Integer pk;

    @Schema(description = "имя автора объявления", example = "Иван")
    private String authorFirstName;

    @Schema(description = "фамилия автора объявления", example = "Иванов")
    private String authorLastName;

    @Schema(description = "описание объявления", example = "Велосипед в хорошем состоянии, почти новый")
    private String description;

    @Schema(description = "логин автора объявления", example = "ivan_ivanov")
    private String email;

    @Schema(description = "ссылка на картинку объявления", example = "/images/ads/5.jpg")
    private String image;

    @Schema(description = "телефон автора объявления", example = "+79991234567")
    private String phone;

    @Schema(description = "цена объявления", example = "15000", type = "integer", format = "int32")
    private Integer price;

    @Schema(description = "заголовок объявления", example = "Продам велосипед")
    private String title;
}