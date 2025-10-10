package org.example.orderservice.repository;

import org.example.orderservice.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий для работы с сущностью Order {@link Order}
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Получаем все заказы с указанием пагинации
     *
     * @param pageable указание о странице и сортировке {@link Pageable}
     * @return страница заказов Order {@link Order}
     */
    Page<Order> findAll(Pageable pageable);

    /**
     * Получаем все заказы с указанием пагинации конкретного пользователя
     *
     * @param userId указываем идентификатор пользователя
     * @param pageable указание о странице и сортировке {@link Pageable}
     * @return страница заказов Order {@link Order}
     */
    Page<Order> findAllByUserId(UUID userId, Pageable pageable);

    /**
     * Получаем идентификатор пользователя по идентификатору заказа
     *
     * @param orderId идентификатор заказа
     * @return идентификатор пользователя
     */
    @Query("SELECT o.user.id FROM Order o WHERE o.id = :orderId")
    Optional<UUID> findUserIdByOrderId(UUID orderId);
}
