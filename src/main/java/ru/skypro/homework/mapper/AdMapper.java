package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.entity.AdEntity;

@Mapper(componentModel = "spring")
public interface AdMapper {
    /**
     * Преобразует сущность объявления {@link AdEntity} в краткий DTO {@link Ad}.
     * <p>
     * Копирует основные поля объявления: ID, ID автора, ссылку на изображение,
     * цену и заголовок. Не включает подробное описание или данные автора,
     * так как предназначен для отображения списков.
     * </p>
     *
     * @param entity сущность объявления из базы данных
     * @return краткий объект DTO с основными данными объявления
     */
    @Mapping(source = "pk", target = "pk")
    @Mapping(source = "author.id", target = "author")
    @Mapping(source = "image", target = "image")
    Ad toDto(AdEntity entity);
}
