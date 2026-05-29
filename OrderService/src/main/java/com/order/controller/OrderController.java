package com.order.controller;

import com.order.entity.Order;
import com.order.entity.OrderStatus;
import com.order.entity.Role;
import com.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // CREATE ORDER
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        return new ResponseEntity<>(orderService.createOrder(order), HttpStatus.CREATED);
    }

    // GET ALL / FILTER BY STATUS
    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
            @RequestParam(required = false) OrderStatus status) {

        return ResponseEntity.ok(
                status != null
                        ? orderService.getOrdersByStatus(status)
                        : orderService.getAllOrders()
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // UPDATE STATUS (FIXED)
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            @RequestParam Role role) {

        return ResponseEntity.ok(
                orderService.updateStatus(id, status, role)
        );
    }
}