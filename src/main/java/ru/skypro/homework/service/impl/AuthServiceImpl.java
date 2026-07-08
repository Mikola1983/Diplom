package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AuthService;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Override
    public boolean login(String userName, String password) {
        // findByEmail теперь возвращает Optional<UserEntity>
        return userRepository.findByEmail(userName)
                .filter(user -> encoder.matches(password, user.getPassword()))
                .isPresent();

        // Логика:
        // 1. findByEmail(...) -> Optional<User>
        // 2. .filter(...) -> проверяет пароль. Если пароль не подходит, Optional станет пустым.
        // 3. .isPresent() -> возвращает true, если пользователь найден И пароль верный.
    }

    @Override
    public boolean register(Register register) {
        // Проверяем, существует ли пользователь. Используем isPresent() на Optional
        if (userRepository.findByEmail(register.getUsername()).isPresent()) {
            log.warn("Попытка регистрации существующего пользователя: {}", register.getUsername());
            return false;
        }

        Role roleEnum;
        try {
            roleEnum = Role.valueOf(register.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Неверная роль при регистрации: {}", register.getRole());
            return false;
        }

        UserEntity newUser = new UserEntity();
        newUser.setEmail(register.getUsername());
        newUser.setPassword(encoder.encode(register.getPassword()));
        newUser.setRole(roleEnum);
        newUser.setFirstName(register.getFirstName());
        newUser.setLastName(register.getLastName());

        try {
            userRepository.save(newUser);
            log.info("Пользователь успешно зарегистрирован: {}", newUser.getEmail());
            return true;
        } catch (Exception e) {
            log.error("Ошибка при регистрации пользователя", e);
            return false;
        }
    }
}