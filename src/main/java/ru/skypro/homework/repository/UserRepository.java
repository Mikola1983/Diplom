package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.UserEntity;

import java.util.Optional;

/**
 * Находит пользователя по адресу электронной почты.
 *
 * @return {@link Optional} содержащий найденную сущность {@link UserEntity},
 * если пользователь существует; пустой {@link Optional}, если не найден
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
}