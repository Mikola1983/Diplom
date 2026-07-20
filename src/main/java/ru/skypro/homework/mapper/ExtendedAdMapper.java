package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;

@Mapper(componentModel = "spring")
public interface ExtendedAdMapper {
    /**
     * Преобразует сущность объявления {@link AdEntity} в расширенный DTO {@link ExtendedAd}.
     * <p>
     * Выполняет сложный маппинг, извлекая данные об авторе (имя, фамилия, email, телефон)
     * из связанной сущности и помещая их в соответствующие поля DTO. Также копирует
     * основные данные объявления (заголовок, цена, описание, изображение).
     * </p>
     *
     * @param entity сущность объявления вместе с загруженным автором
     * @return расширенный объект DTO с полной информацией об объявлении и его авторе
     */
    @Mapping(source = "pk", target = "pk")
    @Mapping(source = "author.firstName", target = "authorFirstName")
    @Mapping(source = "author.lastName", target = "authorLastName")
    @Mapping(source = "author.email", target = "email")
    @Mapping(source = "author.phone", target = "phone")
    @Mapping(source = "image", target = "image")
    ExtendedAd toDto(AdEntity entity);
}