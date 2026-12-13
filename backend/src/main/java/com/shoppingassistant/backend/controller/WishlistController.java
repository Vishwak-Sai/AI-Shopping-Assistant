package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Wishlist;
import com.shoppingassistant.backend.service.JwtService;
import com.shoppingassistant.backend.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final JwtService jwtService;

    public WishlistController(WishlistService wishlistService, JwtService jwtService) {
        this.wishlistService = wishlistService;
        this.jwtService = jwtService;
    }

    // ==============================
    // GET WISHLIST
    // GET /api/wishlist
    // ==============================
    @GetMapping
    public ResponseEntity<?> getWishlist(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            List<Wishlist> wishlist = wishlistService.getWishlist(userId);
            return ResponseEntity.ok(wishlist);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // ADD TO WISHLIST
    // POST /api/wishlist/{productId}
    // ==============================
    @PostMapping("/{productId}")
    public ResponseEntity<?> addToWishlist(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long productId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Wishlist wishlist = wishlistService.addToWishlist(userId, productId);
            return ResponseEntity.ok(wishlist);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // REMOVE FROM WISHLIST
    // DELETE /api/wishlist/{productId}
    // ==============================
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromWishlist(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long productId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            wishlistService.removeFromWishlist(userId, productId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Removed from wishlist successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // CHECK IF IN WISHLIST
    // GET /api/wishlist/{productId}/status
    // ==============================
    @GetMapping("/{productId}/status")
    public ResponseEntity<?> checkWishlist(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long productId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            boolean isInWishlist = wishlistService.isInWishlist(userId, productId);

            Map<String, Object> response = new HashMap<>();
            response.put("productId", productId);
            response.put("inWishlist", isInWishlist);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }
}
