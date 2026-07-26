package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Ответ на успешную авторизацию")
@Data
public class LoginResponse {
    @Schema(description = "JWT‑токен для доступа к защищённым ресурсам", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String accessToken;

    public LoginResponse(String accessToken) {
        this.accessToken = accessToken;
    }
}