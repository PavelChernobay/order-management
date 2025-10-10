package org.example.orderservice.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.example.orderservice.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Сервис для загрузки деталей пользователя для Spring Security.
 *<p>
 * Использует {@link UserRepository} для поиска пользователя по имени.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Загружает пользователя по имени (username) для аутентификации.
     *
     * @param username имя пользователя
     * @return детали пользователя {@link CustomUserDetails}
     * @throws UsernameNotFoundException если пользователь с таким именем не найден
     */
    @Override
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new CustomUserDetails(user);
    }
}
