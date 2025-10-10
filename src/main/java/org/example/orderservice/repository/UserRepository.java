package org.example.orderservice.repository;

import org.example.orderservice.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий для работы с пользователем {@link User}
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Получаем пользователя по username (логину)
     *
     * @param username имя пользователя (логин)
     * @return пользователя {@link User}
     */
    Optional<User> findByUsername(String username);

    /**
     * Получаем всех пользователей с пагинацией
     * @param pageable информация о странице и сортировке {@link Pageable}
     * @return страница всех пользователей {@link User}
     */
    Page<User> findAll(Pageable pageable);
}
