package com.order.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.order.entity.Order;
import com.order.entity.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/shopify")
@RequiredArgsConstructor
@Slf4j
public class ShopifyWebhookController {

    private final com.order.service.OrderService orderService;
    private final ObjectMapper objectMapper; // ✅ Spring injected

    @PostMapping("/orders")
    public ResponseEntity<String> receiveOrder(@RequestBody String payload) {

        try {
            log.info("📩 Shopify webhook received");

            JsonNode root = objectMapper.readTree(payload);

            // ==========================
            // SAFE PARSING
            // ==========================
            String orderId = root.path("id").asText(null);

            JsonNode customer = root.path("customer");
            String customerName =
                    customer.path("first_name").asText("") + " " +
                            customer.path("last_name").asText("");

            double totalAmount = root.path("total_price").asDouble(0.0);

            if (orderId == null) {
                return ResponseEntity.badRequest().body("Missing order id");
            }

            // ==========================
            // CREATE ORDER
            // ==========================
            Order order = Order.builder()
                    .externalOrderId(orderId)
                    .source("SHOPIFY")
                    .customerName(customerName.trim())
                    .totalAmount(totalAmount)
                    .status(OrderStatus.CREATED)
                    .build();

            orderService.createOrder(order);

            log.info("✅ Order created from Shopify: {}", orderId);

            return ResponseEntity.ok("Order received successfully");

        } catch (Exception e) {
            log.error("❌ Error processing Shopify webhook", e);

            return ResponseEntity
                    .badRequest()
                    .body("Invalid webhook payload");
        }
    }
}