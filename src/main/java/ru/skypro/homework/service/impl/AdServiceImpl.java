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

    /**
     * Получает список всех объявлений из базы данных.
     *
     * @return объект {@link Ads}, содержащий общее количество объявлений и список их кратких представлений
     */
    @Override
    public Ads getAllAds() {
        List<AdEntity> entities = adRepository.findAll();
        Ads adsDto = new Ads();
        adsDto.setCount((int) entities.size());
        adsDto.setResults(entities.stream().map(adMapper::toDto).toList());
        return adsDto;
    }

    /**
     * Получает список объявлений, созданных текущим авторизованным пользователем.
     * Если пользователь не авторизован, возвращается пустой список.
     *
     * @return объект {@link Ads}, содержащий количество и список объявлений текущего пользователя
     */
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

    /**
     * Создает новое объявление от имени текущего авторизованного пользователя.
     * Поддерживает загрузку изображения вместе с данными объявления.
     *
     * @param adDto     объект с данными объявления ({@link CreateOrUpdateAd})
     * @param imageFile файл изображения (может быть null)
     * @return созданный объект объявления в формате DTO ({@link Ad})
     * @throws IllegalStateException если пользователь не авторизован
     */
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

    /**
     * Получает детальную информацию об объявлении по его идентификатору.
     * Использует JOIN FETCH для загрузки данных автора, чтобы избежать проблемы N+1 запросов.
     *
     * @param id идентификатор объявления
     * @return расширенный объект объявления ({@link ExtendedAd})
     * @throws IllegalArgumentException если объявление с указанным ID не найдено
     */
    @Override
    public ExtendedAd getAdById(int id) {
        AdEntity entity = adRepository.findWithAuthorById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление с ID " + id + " не найдено"));

        return extendedAdMapper.toDto(entity);
    }

    /**
     * Удаляет объявление по его идентификатору.
     * Проверка прав доступа: удалять может только автор объявления или администратор.
     * При удалении также удаляется файл изображения с диска, если он существует.
     *
     * @param id идентификатор удаляемого объявления
     * @throws IllegalArgumentException если объявление не найдено
     * @throws AccessDeniedException    если у текущего пользователя нет прав на удаление
     * @throws IllegalStateException    если пользователь не авторизован
     */
    @Override
    public void removeAd(int id) {
        AdEntity ad = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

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

    /**
     * Обновляет информацию об объявлении.
     * Проверка прав доступа: обновлять может только автор объявления или администратор.
     *
     * @param id    идентификатор обновляемого объявления
     * @param adDto объект с новыми данными объявления ({@link CreateOrUpdateAd})
     * @return обновленный объект объявления в формате DTO ({@link Ad})
     * @throws IllegalArgumentException если объявление не найдено
     * @throws AccessDeniedException    если у текущего пользователя нет прав на обновление
     * @throws IllegalStateException    если пользователь не авторизован
     */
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

        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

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

    /**
     * Обновляет изображение объявления.
     * Старая картинка удаляется с диска перед сохранением новой.
     *
     * @param id        идентификатор объявления
     * @param imageFile файл нового изображения
     */
    @Override
    public void updateAdImage(int id, MultipartFile imageFile) {
        AdEntity entity = adRepository.findById((long) id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        if (imageFile != null && !imageFile.isEmpty()) {
            if (entity.getImage() != null) {
                deleteFile(entity.getImage());
            }

            String newPath = saveImage(imageFile, "ads");
            entity.setImage(newPath);
            adRepository.save(entity);
        }
    }

    /**
     * Сохраняет файл изображения в директорию uploads и возвращает относительный путь к нему.
     * Генерирует уникальное имя файла на основе UUID.
     *
     * @param file      файл изображения ({@link MultipartFile})
     * @param subFolder подпапка внутри директории загрузки (например, "ads" или "users")
     * @return относительный путь к сохраненному файлу в формате "/uploads/{subFolder}/{filename}"
     * @throws RuntimeException если произошла ошибка при сохранении файла
     */
    private String saveImage(MultipartFile file, String subFolder) {
        try {
            Path dir = Paths.get(IMAGE_UPLOAD_DIR, subFolder);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = dir.resolve(fileName);

            file.transferTo(filePath);

            log.info("Картинка сохранена: {}", filePath.toAbsolutePath());

            return "/" + IMAGE_UPLOAD_DIR + "/" + subFolder + "/" + fileName;
        } catch (IOException e) {
            log.error("Ошибка сохранения картинки", e);
            throw new RuntimeException("Не удалось сохранить изображение", e);
        }
    }

    /**
     * Удаляет файл изображения с диска по указанному относительному пути.
     * Путь в БД хранится в формате "/uploads/ads/file.jpg".
     * Метод безопасен: не выбрасывает исключение, если файл уже удален или не существует.
     *
     * @param imagePath относительный путь к файлу изображения
     */
    private void deleteFile(String imagePath) {
        if (imagePath == null) return;
        try {
            String cleanPath = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
            Path path = Paths.get(cleanPath);

            if (Files.exists(path)) {
                Files.delete(path);
                log.info("Файл удален с диска: {}", path);
            }
        } catch (IOException e) {
            log.warn("Не удалось удалить старый файл с диска: {}", imagePath, e);
        }
    }
}