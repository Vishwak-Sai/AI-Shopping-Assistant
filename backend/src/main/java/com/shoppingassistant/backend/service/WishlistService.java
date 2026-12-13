package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.entity.Wishlist;
import com.shoppingassistant.backend.repository.AppUserRepository;
import com.shoppingassistant.backend.repository.ProductRepository;
import com.shoppingassistant.backend.repository.WishlistRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            AppUserRepository appUserRepository,
            ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.appUserRepository = appUserRepository;
        this.productRepository = productRepository;
    }

    // Add to wishlist
    public Wishlist addToWishlist(Long userId, Long productId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if already in wishlist
        Optional<Wishlist> existing = wishlistRepository
                .findByUserIdAndProductId(userId, productId);

        if (existing.isPresent()) {
            throw new RuntimeException("Product already in wishlist");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setProduct(product);
        wishlist.setAddedAt(LocalDateTime.now());

        return wishlistRepository.save(wishlist);
    }

    // Remove from wishlist
    public void removeFromWishlist(Long userId, Long productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    // Get user's wishlist
    public List<Wishlist> getWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId);
    }

    // Check if product is in wishlist
    public boolean isInWishlist(Long userId, Long productId) {
        return wishlistRepository.findByUserIdAndProductId(userId, productId)
                .isPresent();
    }
}
