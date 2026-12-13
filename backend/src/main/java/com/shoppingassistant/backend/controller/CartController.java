package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Cart;
import com.shoppingassistant.backend.service.CartService;
import com.shoppingassistant.backend.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final JwtService jwtService;

    public CartController(CartService cartService, JwtService jwtService) {
        this.cartService = cartService;
        this.jwtService = jwtService;
    }

    // ==============================
    // GET CART
    // GET /api/cart
    // ==============================
    @GetMapping
    public ResponseEntity<?> getCart(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Cart cart = cartService.getCart(userId);
            return ResponseEntity.ok(cart);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // ADD TO CART
    // POST /api/cart/items
    // ==============================
    @PostMapping("/items")
    public ResponseEntity<?> addToCart(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());

            Cart cart = cartService.addToCart(userId, productId, quantity);
            return ResponseEntity.ok(cart);

        } catch (NumberFormatException e) {
            return ResponseEntity.status(400).body("Invalid productId or quantity");
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // UPDATE CART ITEM
    // PUT /api/cart/items/{cartItemId}
    // ==============================
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<?> updateCartItem(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long cartItemId,
            @RequestBody Map<String, Object> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Integer quantity = Integer.valueOf(request.get("quantity").toString());

            Cart cart = cartService.updateCartItem(userId, cartItemId, quantity);
            return ResponseEntity.ok(cart);

        } catch (NumberFormatException e) {
            return ResponseEntity.status(400).body("Invalid quantity");
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // REMOVE FROM CART
    // DELETE /api/cart/items/{cartItemId}
    // ==============================
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<?> removeFromCart(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long cartItemId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Cart cart = cartService.removeFromCart(userId, cartItemId);
            return ResponseEntity.ok(cart);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // CLEAR CART
    // DELETE /api/cart
    // ==============================
    @DeleteMapping
    public ResponseEntity<?> clearCart(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            cartService.clearCart(userId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Cart cleared successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }
}
