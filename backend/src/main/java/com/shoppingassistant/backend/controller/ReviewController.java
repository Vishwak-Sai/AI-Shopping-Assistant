package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Review;
import com.shoppingassistant.backend.service.JwtService;
import com.shoppingassistant.backend.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtService jwtService;

    public ReviewController(ReviewService reviewService, JwtService jwtService) {
        this.reviewService = reviewService;
        this.jwtService = jwtService;
    }

    // ==============================
    // CREATE REVIEW
    // POST /api/reviews
    // ==============================
    @PostMapping
    public ResponseEntity<?> createReview(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Long productId = Long.valueOf(request.get("productId").toString());
            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = (String) request.get("comment");

            Review review = reviewService.createReview(userId, productId, rating, comment);
            return ResponseEntity.ok(review);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // GET PRODUCT REVIEWS
    // GET /api/reviews/product/{productId}
    // ==============================
    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getProductReviews(@PathVariable Long productId) {
        try {
            List<Review> reviews = reviewService.getProductReviews(productId);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // GET USER REVIEWS
    // GET /api/reviews/user
    // ==============================
    @GetMapping("/user")
    public ResponseEntity<?> getUserReviews(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            List<Review> reviews = reviewService.getUserReviews(userId);
            return ResponseEntity.ok(reviews);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // UPDATE REVIEW
    // PUT /api/reviews/{reviewId}
    // ==============================
    @PutMapping("/{reviewId}")
    public ResponseEntity<?> updateReview(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long reviewId,
            @RequestBody Map<String, Object> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Review review = reviewService.getReviewById(reviewId)
                    .orElseThrow(() -> new RuntimeException("Review not found"));

            if (!review.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = (String) request.get("comment");

            Review updatedReview = reviewService.updateReview(reviewId, rating, comment);
            return ResponseEntity.ok(updatedReview);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // DELETE REVIEW
    // DELETE /api/reviews/{reviewId}
    // ==============================
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long reviewId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Review review = reviewService.getReviewById(reviewId)
                    .orElseThrow(() -> new RuntimeException("Review not found"));

            if (!review.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            reviewService.deleteReview(reviewId);
            return ResponseEntity.ok("Review deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }
}
