package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

public interface AdService {

    /**
     * Получает список всех активных объявлений в системе.
     *
     * @return объект {@link Ads}, содержащий общее количество и список объявлений
     */
    Ads getAllAds();

    /**
     * Получает список объявлений, созданных текущим авторизованным пользователем.
     *
     * @return объект {@link Ads} с объявлениями текущего пользователя
     */
    Ads getMyAds();

    /**
     * Создает новое объявление.
     * Объявление привязывается к авторизованному пользователю.
     * Поддерживает загрузку изображения.
     *
     * @param adDto     объект с данными объявления (заголовок, цена, описание)
     * @param imageFile опциональный файл изображения
     * @return созданное объявление в виде объекта {@link Ad}
     * @throws IllegalStateException если пользователь не авторизован
     */
    Ad addAd(CreateOrUpdateAd adDto, MultipartFile imageFile);

    /**
     * Получает детальную информацию об объявлении, включая данные автора.
     * Использует оптимизированный запрос с JOIN FETCH для избежания проблемы N+1.
     *
     * @param id идентификатор объявления
     * @return расширенная информация об объявлении в виде {@link ExtendedAd}
     * @throws IllegalArgumentException если объявление с таким ID не найдено
     */
    ExtendedAd getAdById(int id);

    /**
     * Удаляет объявление по его идентификатору.
     * Удалить объявление может только его автор или администратор.
     * При удалении также удаляется файл изображения с диска.
     *
     * @param id идентификатор удаляемого объявления
     * @throws IllegalArgumentException если объявление не найдено
     */
    void removeAd(int id);

    /**
     * Обновляет основные данные объявления (заголовок, цену, описание).
     * Изменить данные может только автор объявления или администратор.
     *
     * @param id    идентификатор обновляемого объявления
     * @param adDto объект с новыми данными объявления
     * @return обновленное объявление в виде {@link Ad}
     * @throws IllegalArgumentException если объявление не найдено
     */
    Ad updateAd(int id, CreateOrUpdateAd adDto);

    /**
     * Обновляет изображение объявления.
     * Старое изображение удаляется с диска, новое сохраняется.
     *
     * @param id        идентификатор объявления
     * @param imageFile новый файл изображения
     */
    void updateAdImage(int id, MultipartFile imageFile);
}