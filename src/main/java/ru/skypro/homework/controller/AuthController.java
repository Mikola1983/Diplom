package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequiredArgsConstructor
@Tag(name = "Авторизация")
public class AuthController {

    private final AuthService authService;

    /**
     * Регистрирует нового пользователя в системе.
     * <p>
     * Принимает данные для регистрации в формате DTO {@link Register}.
     * Проверяет уникальность email. Если пользователь с таким email уже существует,
     * регистрация отклоняется. Пароль хешируется перед сохранением.
     * </p>
     *
     * @param register объект {@link Register} с данными нового пользователя
     * @return ResponseEntity со статусом 201 Created при успешной регистрации,
     * либо 400 Bad Request, если регистрация не удалась (например, дубликат email)
     */
    @Operation(operationId = "register", summary = "Регистрация пользователя", tags = {"Авторизация"})
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Bad Request")
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Register register) {
        if (authService.register(register)) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}