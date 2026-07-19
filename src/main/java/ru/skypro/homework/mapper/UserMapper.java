package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "id", target = "id")
        // Long -> Integer (автоматически)
    User toDto(UserEntity entity);

    @Mapping(target = "password", ignore = true)
        // Никогда не возвращаем пароль в DTO!
    UserEntity toEntity(User dto);
}