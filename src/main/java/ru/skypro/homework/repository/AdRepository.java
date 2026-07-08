package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.skypro.homework.entity.AdEntity;

import java.util.List;
import java.util.Optional;

public interface AdRepository extends JpaRepository<AdEntity, Long> {

    // Получаем объявления конкретного пользователя
    List<AdEntity> findByAuthorId(Long authorId);

    // Для ExtendedAd нам нужны данные автора, лучше делать JOIN запрос
    @Query("SELECT a FROM AdEntity a JOIN FETCH a.author WHERE a.pk = :id")
    Optional<AdEntity> findWithAuthorById(Long id);
}