package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;

@Mapper(componentModel = "spring")
public interface UserMapper {
    /**
     * Преобразует сущность пользователя {@link UserEntity} в DTO {@link User}.
     * <p>
     * Выполняет маппинг полей, включая автоматическое преобразование типа Long (ID сущности)
     * в Integer (ID DTO).
     * </p>
     *
     * @param entity сущность пользователя из базы данных
     * @return объект DTO с информацией о пользователе
     */
    @Mapping(source = "id", target = "id")
    User toDto(UserEntity entity);

    /**
     * Преобразует DTO {@link User} в сущность {@link UserEntity}.
     * <p>
     * Игнорирует поле пароля при маппинге, чтобы предотвратить случайную перезапись
     * хешированного пароля в базе данных некорректными данными. Пароль должен
     * устанавливаться отдельно через сервис безопасности.
     * </p>
     *
     * @param dto объект DTO с данными пользователя
     * @return сущность пользователя для сохранения в базу данных
     */
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(User dto);
}