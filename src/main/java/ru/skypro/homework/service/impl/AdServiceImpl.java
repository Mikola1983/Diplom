package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.mapper.ExtendedAdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final ExtendedAdMapper extendedAdMapper;

    // Папка для хранения картинок.
    // Лучше вынести это в application.properties
    private static final String IMAGE_DIR = "uploads/ads";

    @Override
    public Ads getAllAds() {
        List<AdEntity> entities = adRepository.findAll();
        Ads adsDto = new Ads();
        adsDto.setCount((int) entities.size());
        adsDto.setResults(entities.stream().map(adMapper::toDto).toList());
        return adsDto;
    }

    @Override
    public Ads getMyAds() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return new Ads();
        }

        // findByEmail возвращает Optional.
        // .orElseThrow выбросит исключение, если пользователя нет (хотя при валидной сессии такого быть не должно)
        UserEntity user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден в БД"));

        List<AdEntity> myAds = adRepository.findByAuthorId(user.getId());

        Ads adsDto = new Ads();
        adsDto.setCount((int) myAds.size());
        adsDto.setResults(myAds.stream().map(adMapper::toDto).toList());
        return adsDto;
    }

    @Override
    public Ad addAd(CreateOrUpdateAd adDto, MultipartFile imageFile) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация для создания объявления");
        }

        UserEntity author = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Автор не найден"));

        AdEntity newAd = new AdEntity();
        newAd.setTitle(adDto.getTitle());
        newAd.setPrice(adDto.getPrice());
        newAd.setDescription(adDto.getDescription());
        newAd.setAuthor(author);

        if (imageFile != null && !imageFile.isEmpty()) {
            String filePath = saveImage(imageFile);
            newAd.setImage(filePath);
        }

        AdEntity saved = adRepository.save(newAd);
        return adMapper.toDto(saved);
    }

    @Override
    public ExtendedAd getAdById(int id) {
        // Используем кастомный запрос с JOIN FETCH, чтобы избежать N+1 проблемы при загрузке автора
        AdEntity entity = adRepository.findWithAuthorById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление с ID " + id + " не найдено"));

        return extendedAdMapper.toDto(entity);
    }

    @Override
    public void removeAd(int id) {
        AdEntity ad = adRepository.findById((long) id).orElse(null);

        // Если есть картинка, удаляем файл с диска перед удалением записи из БД
        if (ad != null && ad.getImage() != null) {
            deleteFile(ad.getImage());
        }

        adRepository.deleteById((long) id);
    }

    @Override
    public Ad updateAd(int id, CreateOrUpdateAd adDto) {
        AdEntity entity = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        entity.setTitle(adDto.getTitle());
        entity.setPrice(adDto.getPrice());
        entity.setDescription(adDto.getDescription());

        AdEntity updated = adRepository.save(entity);
        return adMapper.toDto(updated);
    }

    @Override
    public void updateAdImage(int id, MultipartFile imageFile) {
        AdEntity entity = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        if (imageFile != null && !imageFile.isEmpty()) {
            // Удаляем старую картинку, если она была
            if (entity.getImage() != null) {
                deleteFile(entity.getImage());
            }

            String newPath = saveImage(imageFile);
            entity.setImage(newPath);
            adRepository.save(entity);
        }
    }

    // Сохраняем файл в директорию uploads/ads и возвращаем относительный путь.
    private String saveImage(MultipartFile file) {
        try {
            Path dir = Paths.get(IMAGE_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            // Генерируем уникальное имя файла
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = dir.resolve(fileName);

            file.transferTo(filePath);

            log.info("Картинка сохранена: {}", filePath.toAbsolutePath());

            // Возвращаем относительный путь (начинается со слэша)
            return "/" + IMAGE_DIR + "/" + fileName;
        } catch (IOException e) {
            log.error("Ошибка сохранения картинки", e);
            throw new RuntimeException("Не удалось сохранить изображение", e);
        }
    }

    // Удаляем файл с диска по относительному пути. Путь в БД хранится как "/uploads/ads/file.jpg"
    private void deleteFile(String imagePath) {
        if (imagePath == null) return;
        try {
            // Убираем ведущий слэш для корректного формирования пути, если он есть
            String cleanPath = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
            Path path = Paths.get(cleanPath);

            if (Files.exists(path)) {
                Files.delete(path);
                log.info("Файл удален с диска: {}", path);
            }
        } catch (IOException e) {
            log.warn("Не удалось удалить старый файл с диска: {}", imagePath, e);
            // Не выбрасываем исключение, чтобы не ломать процесс обновления, если файл уже удален
        }
    }
}