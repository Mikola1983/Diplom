package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;

public interface UserService {

    /**
     * Получает информацию об авторизованном пользователе.
     *
     * @return объект {@link User} с данными текущего пользователя
     * @throws IllegalStateException если пользователь не авторизован
     */
    User getMe();

    /**
     * Обновляет информацию об авторизованном пользователе (имя, фамилия, телефон).
     * Изменяются только переданные в DTO поля.
     *
     * @param updateUser объект с новыми данными пользователя
     * @return обновленный объект {@link User}
     * @throws IllegalStateException если пользователь не найден в БД
     */
    User updateMe(UpdateUser updateUser);

    /**
     * Обновляет пароль пользователя.
     * Требует указания текущего пароля для подтверждения.
     *
     * @param newPassword объект с текущим и новым паролем
     * @throws IllegalArgumentException если текущий пароль неверен
     * @throws IllegalStateException    если пользователь не авторизован или не найден
     */
    void setPassword(NewPassword newPassword);

    /**
     * Загружает и сохраняет новый аватар пользователя.
     * Файл сохраняется в директорию uploads/users с уникальным именем.
     * Путь к файлу сохраняется в базе данных.
     *
     * @param imageFile загружаемый файл изображения
     * @throws RuntimeException      при ошибке сохранения файла
     * @throws IllegalStateException если пользователь не найден
     */
    void uploadAvatar(MultipartFile imageFile);
}