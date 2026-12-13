package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create a new product
    public Product createProduct(Product product) {
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        if (product.getAvailability() == null) {
            product.setAvailability("IN_STOCK");
        }
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Search products by category and/or maximum price (backward compatible)
    public List<Product> searchProducts(String category, BigDecimal maxPrice) {

        if (category != null && maxPrice != null) {
            return productRepository
                    .findByCategoryIgnoreCaseAndPriceLessThanEqual(
                            category,
                            maxPrice
                    );
        }

        if (category != null) {
            return productRepository.findByCategoryIgnoreCase(category);
        }

        if (maxPrice != null) {
            return productRepository.findByPriceLessThanEqual(maxPrice);
        }

        return productRepository.findAll();
    }

    // Advanced search with multiple filters and pagination
    public Page<Product> advancedSearch(
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String color,
            String size,
            String brand,
            String gender,
            String occasion,
            String material,
            Pageable pageable) {

        return productRepository.searchProducts(
                category,
                minPrice,
                maxPrice,
                color,
                size,
                brand,
                gender,
                occasion,
                material,
                pageable
        );
    }

    // Find by rating
    public Page<Product> findByMinRating(Double rating, Pageable pageable) {
        return productRepository.findByRatingGreaterThanEqual(rating, pageable);
    }

    // Update an existing product
    public Optional<Product> updateProduct(
            Long id,
            Product updatedProduct) {

        return productRepository.findById(id)
                .map(existingProduct -> {

                    existingProduct.setName(updatedProduct.getName());
                    existingProduct.setCategory(updatedProduct.getCategory());
                    existingProduct.setPrice(updatedProduct.getPrice());
                    existingProduct.setBrand(updatedProduct.getBrand());
                    existingProduct.setDescription(updatedProduct.getDescription());
                    existingProduct.setStock(updatedProduct.getStock());
                    existingProduct.setSize(updatedProduct.getSize());
                    existingProduct.setColor(updatedProduct.getColor());
                    existingProduct.setImageUrl(updatedProduct.getImageUrl());
                    existingProduct.setGender(updatedProduct.getGender());
                    existingProduct.setOccasion(updatedProduct.getOccasion());
                    existingProduct.setMaterial(updatedProduct.getMaterial());
                    existingProduct.setRating(updatedProduct.getRating());
                    existingProduct.setReviewCount(updatedProduct.getReviewCount());
                    existingProduct.setDiscountPercentage(updatedProduct.getDiscountPercentage());
                    existingProduct.setOriginalPrice(updatedProduct.getOriginalPrice());
                    existingProduct.setAvailability(updatedProduct.getAvailability());
                    existingProduct.setUpdatedAt(LocalDateTime.now());

                    return productRepository.save(existingProduct);
                });
    }

    // Delete a product
    public boolean deleteProduct(Long id) {

        if (!productRepository.existsById(id)) {
            return false;
        }

        productRepository.deleteById(id);
        return true;
    }
}