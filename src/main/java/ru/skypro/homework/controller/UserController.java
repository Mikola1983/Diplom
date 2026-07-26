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
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи")
public class UserController {



    private final UserService userService;

    /**
     * Получает информацию об авторизованном пользователе.
     * <p>
     * Требует наличия активной сессии аутентификации. Возвращает DTO {@link User}
     * с данными текущего пользователя (id, email, имя, фамилия, телефон, роль, аватар).
     * </p>
     *
     * @return ResponseEntity с объектом {@link User} при успешном выполнении (200 OK)
     * @throws IllegalStateException если пользователь не авторизован
     */
    @Operation(operationId = "getUser", summary = "Получение информации об авторизованном пользователе", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = User.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @GetMapping("/me")
    public ResponseEntity<User> getMe() {
        return ResponseEntity.ok(userService.getMe());
    }

    /**
     * Обновляет информацию об авторизованном пользователе (имя, фамилия, телефон).
     * <p>
     * Принимает DTO {@link UpdateUser}. Обновляются только переданные поля.
     * Пароль не может быть изменен через этот эндпоинт.
     * </p>
     *
     * @param updateUser объект {@link UpdateUser} с новыми данными пользователя
     * @return ResponseEntity с обновленным объектом {@link User} (200 OK)
     * @throws IllegalStateException если пользователь не авторизован
     */
    @Operation(operationId = "updateUser", summary = "Обновление информации об авторизованном пользователе", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = UpdateUser.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PutMapping("/me")
    public ResponseEntity<User> updateMe(@RequestBody UpdateUser updateUser) {
        return ResponseEntity.ok(userService.updateMe(updateUser));
    }

    /**
     * Обновляет пароль авторизованного пользователя.
     * <p>
     * Принимает DTO {@link NewPassword}, содержащий текущий и новый пароль.
     * Производится проверка текущего пароля перед установкой нового.
     * </p>
     *
     * @param newPassword объект {@link NewPassword} с текущим и новым паролем
     * @return пустой ResponseEntity (200 OK) при успешном изменении
     * @throws IllegalArgumentException если текущий пароль неверен
     * @throws IllegalStateException    если пользователь не авторизован
     */
    @Operation(operationId = "setPassword", summary = "Обновление пароля", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @PostMapping("/set_password")
    public ResponseEntity<?> setPassword(@RequestBody NewPassword newPassword) {
        userService.setPassword(newPassword);
        return ResponseEntity.ok().build();
    }

    /**
     * Загружает и устанавливает новый аватар для авторизованного пользователя.
     * <p>
     * Принимает файл изображения в формате multipart/form-data. Файл сохраняется
     * в директорию uploads/users, путь сохраняется в БД.
     * </p>
     *
     * @param imageFile объект {@link MultipartFile} с изображением аватара
     * @return пустой ResponseEntity (200 OK) при успешной загрузке
     * @throws RuntimeException если произошла ошибка при сохранении файла
     */

    @Operation(operationId = "updateUserImage", summary = "Обновление аватара авторизованного пользователя", tags = {"Пользователи"})
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PutMapping(value = "/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateUserImage(
            @RequestPart("image")
            MultipartFile imageFile) {
        try {
            userService.uploadAvatar(imageFile);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Ошибка загрузки аватара", e);
            return ResponseEntity.status(500).body("Ошибка загрузки файла: " + e.getMessage());
        }
    }
}