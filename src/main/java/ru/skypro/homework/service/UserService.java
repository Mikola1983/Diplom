package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;

public interface UserService {

    // Получение информации об авторизованном пользователе.
    User getMe();

    //Обновление информации об авторизованном пользователе (firstName, lastName, phone).
    User updateMe(UpdateUser updateUser);

    // Обновление пароля пользователя.
    void setPassword(NewPassword newPassword);

    //Обновление аватара пользователя.
    void uploadAvatar(MultipartFile imageFile);
}