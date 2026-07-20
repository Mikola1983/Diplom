package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.entity.CommentEntity;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    /**
     * Преобразует сущность комментария {@link CommentEntity} в DTO {@link Comment}.
     * <p>
     * Осуществляет маппинг следующих данных:
     * <ul>
     *     <li>ID комментария.</li>
     *     <li>Данные автора (ID, аватар, имя).</li>
     *     <li>Текст комментария.</li>
     *     <li>Дата создания: конвертирует {@link java.time.Instant} в количество
     *         миллисекунд с начала эпохи (long) для удобства передачи по сети.</li>
     * </ul>
     * </p>
     *
     * @param entity сущность комментария из базы данных
     * @return объект DTO с информацией о комментарии
     */
    @Mapping(source = "pk", target = "pk")
    @Mapping(source = "author.id", target = "author")
    @Mapping(source = "author.image", target = "authorImage")
    @Mapping(source = "author.firstName", target = "authorFirstName")
    @Mapping(target = "createdAt", expression = "java(entity.getCreatedAt() != null ? entity.getCreatedAt().toEpochMilli() : null)")
    Comment toDto(CommentEntity entity);
}