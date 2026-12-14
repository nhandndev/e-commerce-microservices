package com.example.shopcore.order.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.order.entity.Order;
import com.example.shopcore.order.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    @Query("select o from Order o where o.customerId = :userId")
    Page<Order> findAllByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("select o from Order o where o.customerId = :userId and o.status = :status")
    Page<Order> findAllByUserIdAndStatus(
            @Param("userId") UUID userId, @Param("status") OrderStatus status, Pageable pageable);

    // Find an order only if it belongs to this customer.
    @Query("select o from Order o where o.id = :id and o.customerId = :userId")
    Optional<Order> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id and o.customerId = :userId")
    Optional<Order> findAndLockOrderByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    // Find the order that contains this order item.
    Order findByOrderItems_Id(UUID id);
}
