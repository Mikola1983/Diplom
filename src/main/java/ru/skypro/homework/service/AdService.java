package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

import java.util.List;

public interface AdService {

    // Получение всех объявлений.
    Ads getAllAds();

    // Получение объявлений текущего пользователя.
    Ads getMyAds();

    // Добавление нового объявления.
    Ad addAd(CreateOrUpdateAd adDto, MultipartFile imageFile);

    // Получение детальной информации об объявлении.
    ExtendedAd getAdById(int id);

    // Удаление объявления.
    void removeAd(int id);

    // Обновление объявления.
    Ad updateAd(int id, CreateOrUpdateAd adDto);

    // Обновление картинки объявления.
    void updateAdImage(int id, MultipartFile imageFile);
}