package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
@Slf4j
public class ImageController {

    // Эндпоинт для получения картинки.
    @GetMapping(value = "/{path:.*}", produces = {
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_GIF_VALUE,
            "image/webp"
    })
    public ResponseEntity<FileSystemResource> getImage(@PathVariable String path) {
        try {
            // Убираем первый слэш, чтобы корректно собрать абсолютный путь к файлу
            String cleanPath = path.startsWith("/") ? path.substring(1) : path;

            Path file = Paths.get(cleanPath);

            if (Files.exists(file) && Files.isRegularFile(file)) {
                return ResponseEntity.ok(new FileSystemResource(file));
            } else {
                log.warn("Файл не найден на диске: {}", file);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Ошибка получения изображения", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}