package com.order.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders") // FIX: avoid reserved keyword
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // External system reference (Amazon / Shopify / Flipkart)
    @Column(unique = true)
    private String externalOrderId;

    // Source system
    private String source;

    private String customerName;

    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // 🔥 NEW: tracking fields (important for real systems)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}