package ru.skypro.homework.service;

import ru.skypro.homework.dto.Register;

public interface AuthService {
    /**
     * Регистрирует нового пользователя в системе.
     * Проверяет уникальность email (логина) перед созданием.
     * Назначает роль по умолчанию (USER), если переданная роль некорректна.
     *
     * @param register объект с данными для регистрации
     * @return true, если регистрация успешна; false, если пользователь уже существует или произошла ошибка
     */
    boolean register(Register register);
}
