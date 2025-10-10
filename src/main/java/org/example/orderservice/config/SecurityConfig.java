package org.example.orderservice.config;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.security.jwt.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Конфигурация безопасности приложения.
 * <p>
 * Настраивает JWT-фильтр, шифрование паролей, правила доступа к эндпоинтам
 * и стратегию управления сессиями (stateless).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    /**
     * Бин для кодирования паролей пользователей с использованием BCrypt.
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Бин для стандартного AuthenticationManager.
     * Используется для аутентификации пользователей.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Настраивает цепочку фильтров безопасности.
     * <p>
     * - Отключает CSRF,
     * - Использует Stateless-сессии,
     * - Настраивает правила доступа к эндпоинтам,
     * - Добавляет JWT-фильтр.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**","/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.POST,"/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/api/users/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,"/api/orders").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/orders").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/orders/all").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/api/orders/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/api/orders/*").authenticated()
                        .anyRequest().denyAll()

                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
