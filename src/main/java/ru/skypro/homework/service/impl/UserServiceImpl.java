package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    @Override
    public User getMe() {
        // Возвращаем пустой объект DTO.
        return new User();
    }

    @Override
    public User updateMe(UpdateUser updateUser) {
        // Логика обновления полей пользователя.
        // Возвращаем обновленный объект (или тот же самый, если данные не сохраняются).
        User user = new User();
        // Возвращаем валидный DTO.
        return user;
    }

    @Override
    public void setPassword(NewPassword newPassword) {
        // Здесь должна быть логика проверки текущего пароля и установки нового.
    }

    @Override
    public void updateImage(byte[] imageBytes) {
        // Обработка байтов картинки.
    }
}