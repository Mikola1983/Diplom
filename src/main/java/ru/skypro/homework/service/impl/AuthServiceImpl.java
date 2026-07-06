package ru.skypro.homework.service.impl;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserDetailsManager manager;
    private final PasswordEncoder encoder;

    public AuthServiceImpl(UserDetailsManager manager,
                           PasswordEncoder passwordEncoder) {
        this.manager = manager;
        this.encoder = passwordEncoder;
    }

    @Override
    public boolean login(String userName, String password) {
        if (!manager.userExists(userName)) {
            return false;
        }
        UserDetails userDetails = manager.loadUserByUsername(userName);
        return encoder.matches(password, userDetails.getPassword());
    }

    @Override
    public boolean register(Register register) {
        if (manager.userExists(register.getUsername())) {
            return false;
        }
        // 1. Преобразуем строку из DTO в наш Enum Role
        Role roleEnum;
        try {
            roleEnum = Role.valueOf(register.getRole().toUpperCase());
            // toUpperCase() нужен, если фронтенд может прислать "user" вместо "USER"
        } catch (IllegalArgumentException e) {
            // Обработка случая, когда передали несуществующую роль
            throw new IllegalArgumentException("Неверная роль: " + register.getRole());
        }
        manager.createUser(
                User.builder()
                        .passwordEncoder(this.encoder::encode)
                        .password(register.getPassword())
                        .username(register.getUsername())
                        // 2. Теперь безопасно вызываем .name() у enum
                        .roles(roleEnum.name())
                        .build());
        return true;
    }

}
