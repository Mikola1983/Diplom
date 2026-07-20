package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
@Slf4j
public class ImageController {
    /**
     * Обрабатывает запросы на получение изображений по указанному пути.
     * <p>
     * Поддерживает форматы PNG, JPEG, GIF и WebP. Путь к файлу передается в URL.
     * Метод проверяет существование файла на диске и возвращает его содержимое.
     * Если файл не найден, возвращается статус 404.
     * </p>
     *
     * @param path относительный путь к изображению (например, /uploads/ads/1.jpg)
     * @return ResponseEntity с файлом {@link FileSystemResource} при успехе,
     * либо пустой ResponseEntity со статусом 404, если файл не найден
     */
    @GetMapping(value = "/{path:.*}", produces = {
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_GIF_VALUE,
            "image/webp"
    })
    public ResponseEntity<FileSystemResource> getImage(@PathVariable String path) {
        try {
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