package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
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

import static ru.skypro.homework.constants.AppConstants.IMAGE_UPLOAD_DIR;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final ExtendedAdMapper extendedAdMapper;
    private final String imageDir = IMAGE_UPLOAD_DIR;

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
            String filePath = saveImage(imageFile, "ads");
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
        AdEntity ad = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        // ПРОВЕРКА БЕЗОПАСНОСТИ: Удалять может только автор
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
        String currentUserEmail = auth.getName();

        UserDetails currentUserDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        boolean isAdmin = currentUserDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin && !ad.getAuthor().getEmail().equals(currentUserDetails.getUsername())) {
            log.warn("Попытка удаления чужого объявления ID: {} пользователем: {}", id, currentUserEmail);
            throw new AccessDeniedException("Вы не можете удалять чужие объявления");
        }

        if (ad.getImage() != null) {
            deleteFile(ad.getImage());
        }

        adRepository.deleteById((long) id);
    }

    @Override
    public Ad updateAd(int id, CreateOrUpdateAd adDto) {
        AdEntity entity = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }

        String currentUserEmail = auth.getName();
        UserDetails currentUserDetails = (UserDetails) auth.getPrincipal();

        // Проверка на админа
        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        // Разрешаем обновление, если это автор или это админ
        if (!isAdmin && !entity.getAuthor().getEmail().equals(currentUserEmail)) {
            log.warn("Попытка обновления чужого объявления ID: {} пользователем: {}", id, currentUserEmail);
            throw new AccessDeniedException("Вы не можете обновлять чужие объявления");
        }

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

            String newPath = saveImage(imageFile, "ads");
            entity.setImage(newPath);
            adRepository.save(entity);
        }
    }

    // Сохраняем файл в директорию uploads/ads и возвращаем относительный путь.
    private String saveImage(MultipartFile file, String subFolder) {
        try {
            Path dir = Paths.get(IMAGE_UPLOAD_DIR, subFolder);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            // Генерируем уникальное имя файла
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = dir.resolve(fileName);

            file.transferTo(filePath);

            log.info("Картинка сохранена: {}", filePath.toAbsolutePath());

            // Возвращаем относительный путь (начинается со слэша)
            return "/" + IMAGE_UPLOAD_DIR + "/" + subFolder + "/" + fileName;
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