package org.example.orderservice.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Провайдер JWT-токенов для аутентификации и обновления.
 */
@Component
@Slf4j
public class JwtTokenProvider {

    private final SecretKey key;
    private final long jwtExpirationInMs;
    private final long jwtRefreshExpirationInMs;

    /**
     * Создаёт провайдер JWT и шифрует секретный ключ для токена.
     *
     * @param secret                  секретный ключ для подписи токена
     * @param jwtExpirationInMs       время жизни JWT-токена в миллисекундах
     * @param jwtRefreshExpirationInMs время жизни refresh-токена в миллисекундах
     */
    public JwtTokenProvider(@Value("${security.jwt.secret}") String secret,
                            @Value("${security.jwt.expiration-ms}") long jwtExpirationInMs,
                            @Value("${security.jwt.refresh-expiration-ms}") long jwtRefreshExpirationInMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.jwtExpirationInMs = jwtExpirationInMs;
        this.jwtRefreshExpirationInMs = jwtRefreshExpirationInMs;
    }

    /**
     * Генерирует JWT для пользователя.
     *
     * @param username имя пользователя
     * @return JWT-токен
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    /**
     * Генерирует refresh-токен для пользователя.
     *
     * @param username имя пользователя
     * @return refresh-токен
     */
    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtRefreshExpirationInMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    /**
     * Извлекает имя пользователя из JWT.
     *
     * @param token JWT-токен
     * @return имя пользователя
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    /**
     * Проверяет валидность токена.
     *
     * @param token JWT-токен
     * @return true, если токен валиден
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception ex) {
            log.error("Invalid JWT token", ex);
            return false;
        }
    }

    /**
     * Проверяет токен на соответствие пользователю.
     *
     * @param token       JWT-токен
     * @param userDetails данные пользователя
     * @return true, если токен валиден и принадлежит пользователю
     */
    public boolean validateTokenForUser(String token, UserDetails userDetails) {
        String usernameFromToken = getUsernameFromToken(token);
        return usernameFromToken.equals(userDetails.getUsername()) && validateToken(token);
    }
}
