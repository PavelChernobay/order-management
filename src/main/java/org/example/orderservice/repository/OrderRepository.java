package org.example.orderservice.repository;

import org.example.orderservice.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findAll(Pageable pageable);

    Page<Order> findAllByUserId(UUID userId, Pageable pageable);

    @Query("SELECT o.user.id FROM Order o WHERE o.id = :orderId")
    Optional<UUID> findUserIdByOrderId(UUID orderId);
}
