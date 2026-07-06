package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи")
public class UserController {

    private final UserService userService;

    @Operation(operationId = "getUser", summary = "Получение информации об авторизованном пользователе", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = User.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @GetMapping("/me")
    public ResponseEntity<User> getMe() {
        // Возвращаем пустой объект DTO согласно требованию скелета
        return ResponseEntity.ok(new User());
    }

    @Operation(operationId = "updateUser", summary = "Обновление информации об авторизованном пользователе", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UpdateUser.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PutMapping("/me")
    public ResponseEntity<UpdateUser> updateMe(@RequestBody UpdateUser updateUser) {
        // В реальной реализации здесь был бы вызов сервиса.
        // Для скелета возвращаем переданный объект (или пустой, если требуется строго заглушка)
        return ResponseEntity.ok(updateUser);
    }

    @Operation(operationId = "setPassword", summary = "Обновление пароля", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @PostMapping("/set_password")
    public ResponseEntity<?> setPassword(@RequestBody NewPassword newPassword) {
        userService.setPassword(newPassword);
        return ResponseEntity.ok().build();
    }

    @Operation(operationId = "updateUserImage", summary = "Обновление аватара авторизованного пользователя", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PutMapping(value = "/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateUserImage(@RequestPart("image") MultipartFile imageFile) {
        // Конвертируем MultipartFile в byte[] для передачи в сервис
        try {
            userService.updateImage(imageFile.getBytes());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Ошибка загрузки аватара", e);
            return ResponseEntity.status(500).build();
        }
    }
}