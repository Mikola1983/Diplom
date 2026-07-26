package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;

@Schema(description = "Запрос на создание или обновление объявления (без картинки)")
//@Data
public class CreateOrUpdateAd {
    @Schema(description = "Заголовок объявления", minLength = 4, maxLength = 32, example = "Продам велосипед")
    @Size(min = 4, max = 32)
    private String title;

    @Schema(description = "Цена объявления", minimum = "0", maximum = "10000000", example = "5000")
    @Min(0)
    @Max(10000000)
    private Integer price;

    @Schema(description = "Описание объявления", minLength = 8, maxLength = 64, example = "Велосипед в хорошем состоянии")
    @Size(min = 8, max = 64)
    private String description;

    public CreateOrUpdateAd(String title, Integer price, String description) {
        this.title = title;
        this.price = price;
        this.description = description;
    }

    public CreateOrUpdateAd() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}