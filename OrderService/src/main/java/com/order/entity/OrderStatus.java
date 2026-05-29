package com.order.entity;

public enum OrderStatus {

    CREATED,        // Order placed
    MANUFACTURED,   // Production completed
    ASSEMBLED,      // Components assembled
    PACKED,         // Packaging done
    SHIPPED,        // Dispatched
    DELIVERED       // Final stage
}