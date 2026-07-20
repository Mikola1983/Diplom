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

    /**
     * Регистрирует нового пользователя в системе.
     * Проверяет уникальность email, определяет роль (по умолчанию USER), хеширует пароль.
     *
     * @param register объект с данными для регистрации (логин, пароль, имя, фамилия и т.д.).
     * @return true, если регистрация прошла успешно; false, если пользователь уже существует или произошла ошибка.
     */
    @Override
    public boolean register(Register register) {
        if (userRepository.findByEmail(register.getUsername()).isPresent()) {
            log.warn("Попытка регистрации существующего пользователя: {}", register.getUsername());
            return false;
        }

        Role roleEnum;
        try {
            roleEnum = Role.valueOf(register.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            roleEnum = Role.USER;
            log.info("Роль не указана или неверна для пользователя {}, установлена ROLE_USER", register.getUsername());
        }

        UserEntity newUser = new UserEntity();
        newUser.setEmail(register.getUsername());
        newUser.setPassword(encoder.encode(register.getPassword()));
        newUser.setRole(roleEnum);
        newUser.setFirstName(register.getFirstName());
        newUser.setLastName(register.getLastName());
        newUser.setPhone(register.getPhone());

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