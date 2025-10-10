package org.example.orderservice.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.security.CustomUserDetailsService;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Фильтр JWT для проверки авторизации пользователей в каждом запросе.
 * <p>
 * Выполняется один раз на каждый HTTP-запрос и проверяет наличие и валидность JWT-токена.
 * Если токен валиден, устанавливает аутентификацию в {@link SecurityContextHolder}.
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * Основной метод фильтрации запросов.
     * <p>
     * Проверяет наличие JWT в заголовке Authorization, валидирует токен,
     * загружает пользователя и устанавливает его аутентификацию.
     *
     * @param request     HTTP-запрос
     * @param response    HTTP-ответ
     * @param filterChain цепочка фильтров
     * @throws ServletException при ошибке сервлета
     * @throws IOException      при ошибке ввода/вывода
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getTokenFromRequest(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtTokenProvider.getUsernameFromToken(token);
        if (username == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
        if (!jwtTokenProvider.validateTokenForUser(token, userDetails)) {
            filterChain.doFilter(request, response);
            return;
        }

        setSecurityContextHolder(request, userDetails);

        filterChain.doFilter(request, response);
    }

    /**
     * Устанавливает аутентификацию пользователя в {@link SecurityContextHolder}.
     *
     * @param request     HTTP-запрос
     * @param userDetails данные пользователя
     */
    private void setSecurityContextHolder(HttpServletRequest request, CustomUserDetails userDetails) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * Извлекает JWT-токен из заголовка Authorization.
     *
     * @param request HTTP-запрос
     * @return токен без префикса "Bearer ", или {@code null}, если токен отсутствует
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }

}
