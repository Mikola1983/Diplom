package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.CommentEntity;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    // Находим комментарии по полю pk сущности AdEntity
    List<CommentEntity> findByAdPk(Long pk);
}