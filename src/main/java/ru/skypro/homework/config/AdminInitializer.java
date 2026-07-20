package ru.skypro.homework.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AuthService;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthService authService;

    @Override
    public void run(String... args) {
        boolean adminExists = userRepository.findByEmail("admin@skypro.ru").isPresent();

        if (!adminExists) {
            log.info("Администратор не найден. Создаю пользователя admin@skypro.ru с паролем admin123");

            ru.skypro.homework.dto.Register registerDto = new ru.skypro.homework.dto.Register();
            registerDto.setUsername("admin@skypro.ru");
            registerDto.setPassword("admin123");
            registerDto.setFirstName("Admin");
            registerDto.setLastName("Super");
            registerDto.setRole("ADMIN");

            boolean success = authService.register(registerDto);
            if (success) {
                log.info("Администратор успешно создан!");
            } else {
                log.error("Не удалось создать администратора!");
            }
        } else {
            log.info("Администратор уже существует в базе данных.");
        }
    }
}