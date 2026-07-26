package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.CommentEntity;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    /**
     * Получает список всех комментариев, привязанных к объявлению с указанным первичным ключом.
     * <p>
     * Метод использует поле {@code ad.pk} сущности {@link ru.skypro.homework.entity.AdEntity}
     * для фильтрации результатов.
     * </p>
     *
     * @param pk первичный ключ объявления ({@code AdEntity.pk}), к которому относятся комментарии
     * @return список сущностей {@link CommentEntity}, соответствующих указанному объявлению;
     * пустой список, если комментарии не найдены
     */
    List<CommentEntity> findByAdPk(Long pk);
}