package com.order.service;

import com.order.entity.Order;
import com.order.entity.OrderStatus;
import com.order.entity.Role;
import com.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    // ==============================
    // WORKFLOW ENGINE (STATE MACHINE)
    // ==============================
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.CREATED, Set.of(OrderStatus.MANUFACTURED));
        ALLOWED_TRANSITIONS.put(OrderStatus.MANUFACTURED, Set.of(OrderStatus.ASSEMBLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.ASSEMBLED, Set.of(OrderStatus.PACKED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PACKED, Set.of(OrderStatus.SHIPPED));
        ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, Set.of());
    }

    // ==============================
    // CREATE ORDER
    // ==============================
    public Order createOrder(Order order) {
        order.setStatus(OrderStatus.CREATED);
        return orderRepository.save(order);
    }

    // ==============================
    // GET ALL
    // ==============================
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ==============================
    // GET BY STATUS
    // ==============================
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    // ==============================
    // GET BY ID
    // ==============================
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    // ==============================
    // UPDATE STATUS (ROLE CONTROLLED)
    // ==============================
    public Order updateStatus(Long id, OrderStatus newStatus, Role role) {

        Order order = getOrderById(id);

        if (order.getStatus() == newStatus) {
            throw new RuntimeException("Order already in status: " + newStatus);
        }

        // 1. workflow validation
        validateWorkflow(order.getStatus(), newStatus);

        // 2. role validation
        validateRole(role, order.getStatus(), newStatus);

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // ==============================
    // WORKFLOW VALIDATION
    // ==============================
    private void validateWorkflow(OrderStatus current, OrderStatus next) {

        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(current);

        if (allowed == null || !allowed.contains(next)) {
            throw new RuntimeException(
                    "Invalid workflow transition: " + current + " → " + next
            );
        }
    }

    // ==============================
    // ROLE VALIDATION (PANEL SYSTEM)
    // ==============================
    private void validateRole(Role role,
                              OrderStatus current,
                              OrderStatus next) {

        if (role == Role.ADMIN) return; // full access

        switch (role) {

            case MANUFACTURING -> {
                if (!(current == OrderStatus.CREATED && next == OrderStatus.MANUFACTURED)) {
                    throw new RuntimeException("MANUFACTURING panel restriction");
                }
            }

            case ASSEMBLY -> {
                if (!(current == OrderStatus.MANUFACTURED && next == OrderStatus.ASSEMBLED)) {
                    throw new RuntimeException("ASSEMBLY panel restriction");
                }
            }

            case PACKAGING -> {
                if (!(current == OrderStatus.ASSEMBLED && next == OrderStatus.PACKED)) {
                    throw new RuntimeException("PACKAGING panel restriction");
                }
            }

            case SHIPPING -> {
                if (!(current == OrderStatus.PACKED &&
                        (next == OrderStatus.SHIPPED || next == OrderStatus.DELIVERED))) {
                    throw new RuntimeException("SHIPPING panel restriction");
                }
            }

            default -> throw new RuntimeException("Unknown role");
        }
    }
}