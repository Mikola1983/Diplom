package ru.skypro.homework.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ru.skypro.homework.entity.UserEntity;

import java.util.Collections;
import java.util.Collection;

public class UserDetailsImpl implements UserDetails {

    private final UserEntity user;

    /**
     * Конструктор для создания экземпляра UserDetailsImpl.
     *
     * @param user сущность пользователя ({@link UserEntity}), данные которой будут использованы
     */
    public UserDetailsImpl(UserEntity user) {
        this.user = user;
    }

    /**
     * Возвращает коллекцию полномочий (ролей) пользователя.
     * <p>
     * Преобразует роль из перечисления {@link ru.skypro.homework.entity.Role} в формат
     * SimpleGrantedAuthority, добавляя префикс "ROLE_", что является стандартом Spring Security.
     * </p>
     *
     * @return коллекция объектов {@link GrantedAuthority}, представляющих роли пользователя
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    /**
     * Возвращает пароль пользователя.
     * <p>
     * Предоставляет зашифрованный пароль, хранящийся в базе данных, для проверки подлинности
     * механизмом аутентификации Spring Security.
     * </p>
     *
     * @return строка с хешированным паролем пользователя
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Возвращает имя пользователя (username) для аутентификации.
     * <p>
     * В данном приложении в качестве логина используется email пользователя.
     * </p>
     *
     * @return email пользователя, используемый как логин
     */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /**
     * Проверяет, не истек ли срок действия учетной записи пользователя.
     * <p>
     * В текущей реализации все учетные записи считаются действительными бессрочно.
     * </p>
     *
     * @return {@code true}, если учетная запись не просрочена
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Проверяет, не заблокирована ли учетная запись пользователя.
     * <p>
     * В текущей реализации блокировка учетных записей не предусмотрена.
     * </p>
     *
     * @return {@code true}, если учетная запись не заблокирована
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Проверяет, не истек ли срок действия пароля пользователя.
     * <p>
     * В текущей реализации срок действия пароля не ограничен.
     * </p>
     *
     * @return {@code true}, если пароль действителен
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Проверяет, активна ли учетная запись пользователя (включена ли она).
     * <p>
     * В текущей реализации все зарегистрированные пользователи считаются активными.
     * </p>
     *
     * @return {@code true}, если пользователь активен
     */
    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Возвращает исходную сущность пользователя ({@link UserEntity}).
     * <p>
     * Используется для доступа к дополнительным данным пользователя (ID, телефон, аватар и т.д.),
     * которые не требуются напрямую интерфейсу {@link UserDetails}, но могут понадобиться в контроллерах или сервисах.
     * </p>
     *
     * @return объект {@link UserEntity}, содержащий полные данные пользователя
     */
    public UserEntity getUserEntity() {
        return user;
    }
}