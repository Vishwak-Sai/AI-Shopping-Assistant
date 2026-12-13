package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.entity.Review;
import com.shoppingassistant.backend.repository.AppUserRepository;
import com.shoppingassistant.backend.repository.ProductRepository;
import com.shoppingassistant.backend.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            AppUserRepository appUserRepository,
            ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.appUserRepository = appUserRepository;
        this.productRepository = productRepository;
    }

    // Create review
    public Review createReview(Long userId, Long productId, Integer rating, String comment) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    // Get product reviews
    public List<Review> getProductReviews(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    // Get user reviews
    public List<Review> getUserReviews(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    // Get review by ID
    public Optional<Review> getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId);
    }

    // Update review
    public Review updateReview(Long reviewId, Integer rating, String comment) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    // Delete review
    public void deleteReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
