package ru.skypro.homework.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.skypro.homework.constants.AppConstants;

@ControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Обрабатывает исключение {@link BadCredentialsException}, возникающее при неверном логине или пароле.
     * Возвращает HTTP статус 401 (Unauthorized).
     *
     * @param ex объект исключения с деталями ошибки аутентификации
     * @return ResponseEntity с сообщением "Неверный логин или пароль"
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(401).body("Неверный логин или пароль");
    }

    /**
     * Обрабатывает исключение {@link AccessDeniedException}, возникающее при попытке доступа
     * к ресурсу без необходимых прав (например, удаление чужого объявления).
     * Возвращает HTTP статус 403 (Forbidden).
     *
     * @param ex объект исключения с деталями нарушения прав доступа
     * @return ResponseEntity с сообщением "Недостаточно прав"
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(403).body("Недостаточно прав");
    }

    /**
     * Обрабатывает исключения типа {@link IllegalArgumentException}.
     * <p>
     * Используется для валидации данных, например, при проверке текущего пароля при смене.
     * Если сообщение об ошибке содержит константу {@link AppConstants#ERROR_INVALID_CURRENT_PASSWORD},
     * возвращается статус 400 (Bad Request) с соответствующим сообщением.
     * </p>
     *
     * @param ex объект исключения с сообщением об ошибке валидации
     * @return ResponseEntity со статусом 400 и текстом ошибки
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        if (ex.getMessage().contains(AppConstants.ERROR_INVALID_CURRENT_PASSWORD)) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    /**
     * Обрабатывает исключения типа {@link IllegalStateException}.
     * <p>
     * Чаще всего возникает при отсутствии авторизации пользователя или некорректном состоянии сессии.
     * Логика обработки дифференцирует тип ошибки по тексту сообщения:
     * <ul>
     *     <li>Если сообщение содержит фразу "не авторизован", возвращается статус 401.</li>
     *     <li>В остальных случаях возвращается статус 500 (Internal Server Error).</li>
     * </ul>
     * </p>
     *
     * @param ex объект исключения, описывающий недопустимое состояние приложения
     * @return ResponseEntity с соответствующим статусом и сообщением об ошибке
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(IllegalStateException ex) {
        if (ex.getMessage().contains("не авторизован")) {
            return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}