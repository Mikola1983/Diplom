package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.service.AdService;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {
    // Эмуляция автоинкремента
    private static int nextId = 1;

    @Override
    public Ads getAllAds() {
        Ads ads = new Ads();
        ads.setCount(0); // Или любое тестовое значение
        ads.setResults(Collections.emptyList());
        return ads;
    }

    @Override
    public Ads getMyAds() {
        Ads ads = new Ads();
        ads.setCount(0);
        ads.setResults(Collections.emptyList());
        return ads;
    }

    @Override
    public Ad addAd(CreateOrUpdateAd adDto, MultipartFile imageFile) {
        Ad ad = new Ad();
        ad.setPk(nextId++);
        // Поля title, price, description можно скопировать из adDto
        return ad;
    }

    @Override
    public ExtendedAd getAdById(int id) {
        ExtendedAd extendedAd = new ExtendedAd();
        extendedAd.setPk(id);
        return extendedAd;
    }

    @Override
    public void removeAd(int id) {
        // Логика удаления.
    }

    @Override
    public Ad updateAd(int id, CreateOrUpdateAd adDto) {
        Ad ad = new Ad();
        ad.setPk(id);
        // Обновляем поля
        return ad;
    }

    @Override
    public void updateAdImage(int id, MultipartFile imageFile) {
        // Логика замены картинки.
    }
}
