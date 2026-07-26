package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.service.AdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import javax.validation.Valid;

@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
@Tag(name = "Объявления")
public class AdController {

    private final AdService adService;

    /**
     * Получает список всех объявлений, доступных в системе.
     *
     * @return ResponseEntity с объектом {@link Ads}, содержащим общее количество и список объявлений.
     */
    @Operation(operationId = "getAllAds", summary = "Получение всех объявлений", tags = {"Объявления"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Ads.class)))
    @GetMapping
    public ResponseEntity<Ads> getAllAds() {
        return ResponseEntity.ok(adService.getAllAds());
    }

    /**
     * Получает список объявлений, созданных авторизованным пользователем.
     * Требует наличия валидной сессии аутентификации.
     *
     * @return ResponseEntity с объектом {@link Ads}, содержащим объявления текущего пользователя.
     */
    @Operation(operationId = "getAdsMe", summary = "Получение объявлений авторизованного пользователя", tags = {"Объявления"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Ads.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @GetMapping("/me")
    public ResponseEntity<Ads> getMyAds() {
        return ResponseEntity.ok(adService.getMyAds());
    }

    /**
     * Создает новое объявление.
     * Поддерживает загрузку изображения вместе с данными объявления через multipart/form-data.
     * Поле изображения является необязательным.
     *
     * @param adDto     Объект {@link CreateOrUpdateAd} с данными объявления (заголовок, цена, описание).
     * @param imageFile Опциональный файл изображения объявления.
     * @return ResponseEntity со статусом 201 Created и объектом созданного объявления {@link Ad}.
     */
   /* @Operation(operationId = "addAd", summary = "Добавление объявления", tags = {"Объявления"})
    @ApiResponse(responseCode = "201", description = "Created", content = @Content(schema = @Schema(implementation = Ad.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)*/
    @PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE })
   // @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity addAd(
            @RequestPart("properties") @Valid CreateOrUpdateAd properties,
            @RequestPart("image") MultipartFile image)


    /*public ResponseEntity<Ad> addAd(
            @Parameter(description = "Данные объявления (заголовок, цена, описание)", required = true)
           @RequestPart("properties") @Schema(type = "object") CreateOrUpdateAd properties,

           // @ModelAttribute CreateOrUpdateAd adDto,

            @Parameter(description = "Файл изображения (опционально)", required = false)
           @RequestPart(value = "image", required = false) MultipartFile image){
           // @RequestParam(required = false, name = "image") MultipartFile imageFile) */{

        Ad createdAd = adService.addAd(properties, image);
        return ResponseEntity.status(201).body(createdAd);
    }

    /**
     * Получает детальную информацию об объявлении по его идентификатору.
     * Возвращает расширенные данные, включая информацию об авторе объявления.
     *
     * @param id Идентификатор объявления.
     * @return ResponseEntity с объектом {@link ExtendedAd} или 404 Not Found, если объявление не найдено.
     */
    @Operation(operationId = "getAds", summary = "Получение информации об объявлении", tags = {"Объявления"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ExtendedAd.class)))
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAd> getAdById(@PathVariable int id) {
        ExtendedAd extendedAd = adService.getAdById(id);
        if (extendedAd == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(extendedAd);
    }

    /**
     * Удаляет объявление по его идентификатору.
     * Операция доступна только автору объявления или администратору.
     * При удалении также производится очистка файла изображения с диска.
     *
     * @param id Идентификатор удаляемого объявления.
     * @return ResponseEntity со статусом 204 No Content.
     */
    @Operation(operationId = "removeAd", summary = "Удаление объявления", tags = {"Объявления"})
    @ApiResponse(responseCode = "204", description = "No Content")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeAd(@PathVariable int id) {
        adService.removeAd(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет информацию об существующем объявлении.
     * Позволяет изменить заголовок, цену и описание.
     * Доступ к обновлению имеют только автор объявления или администратор.
     *
     * @param id    Идентификатор обновляемого объявления.
     * @param adDto Объект {@link CreateOrUpdateAd} с новыми данными объявления.
     * @return ResponseEntity с обновленным объектом {@link Ad} или 404 Not Found.
     */
    @Operation(operationId = "updateAds", summary = "Обновление информации об объявлении", tags = {"Объявления"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Ad.class)))
    @PutMapping("/{id}")
    public ResponseEntity<Ad> updateAd(@PathVariable int id, @RequestBody CreateOrUpdateAd adDto) {
        Ad updatedAd = adService.updateAd(id, adDto);
        return ResponseEntity.ok(updatedAd);
    }

    /**
     * Обновляет изображение объявления.
     * Загружает новый файл изображения и заменяет им старое.
     * Старый файл автоматически удаляется с диска при наличии.
     * Доступ к обновлению изображения имеют только автор объявления или администратор.
     *
     * @param id        Идентификатор объявления, для которого обновляется изображение.
     * @param imageFile Файл нового изображения.
     * @return ResponseEntity со статусом 200 OK.
     */
    @Operation(operationId = "updateImage", summary = "Обновление картинки объявления", tags = {"Объявления"})
    @ApiResponse(responseCode = "200", description = "OK")
    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateAdImage(@PathVariable int id, @RequestPart("image") MultipartFile imageFile) {
        adService.updateAdImage(id, imageFile);
        return ResponseEntity.ok().build();
    }
}