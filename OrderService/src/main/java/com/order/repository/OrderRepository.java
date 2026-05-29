package com.order.repository;

import com.order.entity.Order;
import com.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 🔥 Filter by status (used by workflow panels)
    List<Order> findByStatus(OrderStatus status);

    // 🔥 Find by external system reference (Amazon/Shopify sync)
    Optional<Order> findByExternalOrderId(String externalOrderId);

    // 🔥 Filter by source system
    List<Order> findBySource(String source);

    // 🔥 Dashboard: status + source combo filter (very useful)
    List<Order> findByStatusAndSource(OrderStatus status, String source);
}