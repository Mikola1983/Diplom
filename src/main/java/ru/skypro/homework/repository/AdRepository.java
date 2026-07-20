package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.skypro.homework.entity.AdEntity;

import java.util.List;
import java.util.Optional;

public interface AdRepository extends JpaRepository<AdEntity, Long> {

    /**
     * Получает список объявлений, созданных пользователем с указанным идентификатором автора.
     *
     * @param authorId идентификатор пользователя ({@code UserEntity.id}), который является автором объявлений
     * @return список сущностей {@link AdEntity}, принадлежащих указанному автору;
     * пустой список, если объявления не найдены
     */
    List<AdEntity> findByAuthorId(Long authorId);

    /**
     * Находит объявление по его идентификатору с предварительной загрузкой данных об авторе.
     * <p>
     * Использование {@code JOIN FETCH} позволяет избежать проблемы N+1 запросов при обращении
     * к связанным данным автора ({@code ad.author}) сразу после получения объявления.
     * Это критически важно для формирования DTO типа {@link ru.skypro.homework.dto.ExtendedAd}.
     * </p>
     *
     * @param id идентификатор объявления для поиска
     * @return {@link Optional} содержащий сущность {@link AdEntity} с загруженным автором,
     * если объявление найдено; пустой {@link Optional}, если не найдено
     */
    @Query("SELECT a FROM AdEntity a JOIN FETCH a.author WHERE a.pk = :id")
    Optional<AdEntity> findWithAuthorById(Long id);
}