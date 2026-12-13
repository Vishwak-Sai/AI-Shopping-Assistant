package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Order;
import com.shoppingassistant.backend.service.JwtService;
import com.shoppingassistant.backend.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final JwtService jwtService;

    public OrderController(OrderService orderService, JwtService jwtService) {
        this.orderService = orderService;
        this.jwtService = jwtService;
    }

    // ==============================
    // CREATE ORDER
    // POST /api/orders
    // ==============================
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Long addressId = Long.valueOf(request.get("addressId").toString());

            Order order = orderService.createOrder(userId, addressId);
            return ResponseEntity.ok(order);

        } catch (NumberFormatException e) {
            return ResponseEntity.status(400).body("Invalid addressId");
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // GET USER ORDERS
    // GET /api/orders
    // ==============================
    @GetMapping
    public ResponseEntity<?> getUserOrders(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            List<Order> orders = orderService.getUserOrders(userId);
            return ResponseEntity.ok(orders);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // GET ORDER BY ID
    // GET /api/orders/{orderId}
    // ==============================
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long orderId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Order order = orderService.getOrderById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Verify order belongs to user
            if (!order.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden: Order does not belong to this user");
            }

            return ResponseEntity.ok(order);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // CANCEL ORDER
    // PUT /api/orders/{orderId}/cancel
    // ==============================
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long orderId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Order order = orderService.getOrderById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Verify order belongs to user
            if (!order.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden: Order does not belong to this user");
            }

            Order cancelledOrder = orderService.cancelOrder(orderId);
            return ResponseEntity.ok(cancelledOrder);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }
}
