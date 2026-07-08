package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.entity.AdEntity;

@Mapper(componentModel = "spring")
public interface AdMapper {

    @Mapping(source = "pk", target = "pk")
    @Mapping(source = "author.id", target = "author") // AdDTO.author это Integer ID автора
    @Mapping(source = "image", target = "image")
    Ad toDto(AdEntity entity);
}
