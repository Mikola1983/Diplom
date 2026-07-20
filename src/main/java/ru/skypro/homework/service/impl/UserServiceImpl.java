package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.constants.AppConstants;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.UserService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    /**
     * Получает информацию об авторизованном пользователе.
     *
     * @return DTO объекта пользователя.
     * @throws IllegalStateException если пользователь не авторизован или не найден в базе данных.
     */
    @Override
    public User getMe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Пользователь не авторизован");
        }

        String email = authentication.getName();

        Optional<UserEntity> userEntityOpt = userRepository.findByEmail(email);

        return userEntityOpt.map(userMapper::toDto)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден в БД"));
    }

    /**
     * Обновляет информацию об авторизованном пользователе (имя, фамилия, телефон).
     * Обновляются только те поля, которые переданы в запросе и не равны null.
     *
     * @param updateUser объект с новыми данными пользователя.
     * @return обновленный DTO объекта пользователя.
     * @throws IllegalStateException если пользователь не найден в базе данных.
     */
    @Override
    public User updateMe(UpdateUser updateUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));

        if (updateUser.getFirstName() != null) {
            userEntity.setFirstName(updateUser.getFirstName());
        }
        if (updateUser.getLastName() != null) {
            userEntity.setLastName(updateUser.getLastName());
        }
        if (updateUser.getPhone() != null) {
            userEntity.setPhone(updateUser.getPhone());
        }

        UserEntity updatedEntity = userRepository.save(userEntity);
        return userMapper.toDto(updatedEntity);
    }

    /**
     * Устанавливает новый пароль для авторизованного пользователя.
     * Выполняет проверку текущего пароля перед обновлением.
     *
     * @param newPassword объект, содержащий текущий и новый пароль.
     * @throws IllegalStateException    если пользователь не авторизован.
     * @throws IllegalArgumentException если текущий пароль неверен.
     */
    @Override
    public void setPassword(NewPassword newPassword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Пользователь не авторизован");
        }

        String email = authentication.getName();

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Некорректные данные аутентификации");
        }

        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден в БД"));

        if (!passwordEncoder.matches(newPassword.getCurrentPassword(), userEntity.getPassword())) {
            throw new IllegalArgumentException(AppConstants.ERROR_INVALID_CURRENT_PASSWORD);
        }

        userEntity.setPassword(passwordEncoder.encode(newPassword.getNewPassword()));
        userRepository.save(userEntity);
    }

    /**
     * Загружает и сохраняет аватар пользователя.
     * Файл сохраняется в директорию uploads/users с уникальным именем.
     * Путь к файлу сохраняется в базе данных.
     *
     * @param imageFile загружаемый файл изображения.
     * @throws RuntimeException если произошла ошибка при сохранении файла.
     */
    @Override
    public void uploadAvatar(MultipartFile imageFile) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));

        try {
            Path dir = Paths.get(AppConstants.IMAGE_UPLOAD_DIR, "users");
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String fileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
            Path filePath = dir.resolve(fileName);

            imageFile.transferTo(filePath);

            String relativePath = "/" + AppConstants.IMAGE_UPLOAD_DIR + "/users/" + fileName;
            userEntity.setImage(relativePath);

            userRepository.save(userEntity);
            log.info("Аватар пользователя {} обновлен: {}", email, relativePath);

        } catch (IOException e) {
            log.error("Ошибка при загрузке аватара", e);
            throw new RuntimeException("Не удалось загрузить аватар", e);
        }
    }
}