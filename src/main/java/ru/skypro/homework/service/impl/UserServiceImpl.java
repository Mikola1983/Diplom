package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.skypro.homework.constants.AppConstants;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.UserService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public User getMe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Пользователь не авторизован");
        }

        String email = authentication.getName(); // В конфигурации логин - это email

        Optional<UserEntity> userEntityOpt = userRepository.findByEmail(email);

        return userEntityOpt.map(userMapper::toDto)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден в БД"));
    }

    @Override
    public User updateMe(UpdateUser updateUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));

        // Обновляем только переданные поля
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

    @Override
    public void setPassword(NewPassword newPassword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Проверка на наличие аутентификации
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Пользователь не авторизован");
        }

        String email = authentication.getName();

        // Дополнительная страховка: если getName() вдруг вернул null (крайний случай)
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

    @Override
    public void updateImage(byte[] imageBytes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Пользователь не найден"));

        // В реальном проекте здесь было бы сохранение файла в папку и запись пути в БД
        // Для примера сохраняем байты как строку (Base64) или просто заглушку пути
        // Так как в DTO поле image - это String (путь), а в Entity тоже String (image_path)
        // Мы должны сохранить путь к файлу.
        // Эмуляция сохранения:
        String fakePath = "/images/users/" + System.currentTimeMillis() + ".jpg";
        userEntity.setImage(fakePath);

        // Здесь должна быть логика записи байтов в файловую систему
        log.info("Image bytes received for user {}. Path will be saved: {}", email, fakePath);

        userRepository.save(userEntity);
    }
}