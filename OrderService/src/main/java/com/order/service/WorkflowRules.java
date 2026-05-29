package com.order.service;

import com.order.entity.OrderStatus;
import com.order.entity.Role;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class WorkflowRules {

    // ==============================
    // ROLE → ALLOWED TRANSITIONS
    // ==============================
    private static final Map<Role, Set<Transition>> ROLE_RULES = Map.of(
            Role.MANUFACTURING, Set.of(
                    new Transition(OrderStatus.CREATED, OrderStatus.MANUFACTURED)
            ),

            Role.ASSEMBLY, Set.of(
                    new Transition(OrderStatus.MANUFACTURED, OrderStatus.ASSEMBLED)
            ),

            Role.PACKAGING, Set.of(
                    new Transition(OrderStatus.ASSEMBLED, OrderStatus.PACKED)
            ),

            Role.SHIPPING, Set.of(
                    new Transition(OrderStatus.PACKED, OrderStatus.SHIPPED),
                    new Transition(OrderStatus.SHIPPED, OrderStatus.DELIVERED)
            )
    );

    // ==============================
    // VALIDATION METHOD
    // ==============================
    public void validate(Role role, OrderStatus current, OrderStatus next) {

        // ADMIN bypass
        if (role == Role.ADMIN) return;

        Set<Transition> allowedTransitions = ROLE_RULES.get(role);

        if (allowedTransitions == null) {
            throw new RuntimeException("Role not allowed: " + role);
        }

        boolean valid = allowedTransitions.contains(new Transition(current, next));

        if (!valid) {
            throw new RuntimeException(
                    "Invalid transition for " + role +
                            ": " + current + " → " + next
            );
        }
    }

    // ==============================
    // TRANSITION MODEL
    // ==============================
    private record Transition(OrderStatus from, OrderStatus to) {}
}