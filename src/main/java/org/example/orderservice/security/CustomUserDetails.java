package org.example.orderservice.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Класс, представляющий детали пользователя для Spring Security.
 * <p>
 * Оборачивает сущность {@link User} и предоставляет данные для аутентификации
 * и авторизации.
 */
@RequiredArgsConstructor
@Getter
public class CustomUserDetails implements UserDetails {

    private final User user;

    /**
     * Возвращает список ролей пользователя в формате Spring Security.
     *
     * @return список ролей
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    /**
     * Возвращает зашифрованный пароль пользователя.
     *
     * @return пароль
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Возвращает имя пользователя.
     *
     * @return имя пользователя
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Проверяет, что аккаунт не истёк.
     *
     * @return всегда true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Проверяет, что аккаунт не заблокирован.
     *
     * @return всегда true
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Проверяет, что учётные данные не истекли.
     *
     * @return всегда true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Проверяет, что пользователь включён.
     *
     * @return всегда true
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
