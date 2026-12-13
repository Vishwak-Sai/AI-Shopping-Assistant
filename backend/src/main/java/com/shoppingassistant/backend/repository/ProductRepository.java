package com.shoppingassistant.backend.repository;

import com.shoppingassistant.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByPriceLessThanEqual(BigDecimal maxPrice);

    List<Product> findByCategoryIgnoreCaseAndPriceLessThanEqual(
            String category,
            BigDecimal maxPrice
    );

    List<Product> findByColorIgnoreCase(String color);

    List<Product> findBySizeIgnoreCase(String size);

    List<Product> findByBrandIgnoreCase(String brand);

    List<Product> findByGenderIgnoreCase(String gender);

    List<Product> findByOccasionIgnoreCase(String occasion);

    List<Product> findByMaterialIgnoreCase(String material);

    // Advanced search with multiple filters
    @Query("SELECT p FROM Product p WHERE " +
            "(:category IS NULL OR LOWER(p.category) = LOWER(:category)) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:color IS NULL OR LOWER(p.color) = LOWER(:color)) AND " +
            "(:size IS NULL OR LOWER(p.size) = LOWER(:size)) AND " +
            "(:brand IS NULL OR LOWER(p.brand) = LOWER(:brand)) AND " +
            "(:gender IS NULL OR LOWER(p.gender) = LOWER(:gender)) AND " +
            "(:occasion IS NULL OR LOWER(p.occasion) = LOWER(:occasion)) AND " +
            "(:material IS NULL OR LOWER(p.material) = LOWER(:material)) AND " +
            "(p.stock > 0)")
    Page<Product> searchProducts(
            @Param("category") String category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("color") String color,
            @Param("size") String size,
            @Param("brand") String brand,
            @Param("gender") String gender,
            @Param("occasion") String occasion,
            @Param("material") String material,
            Pageable pageable
    );

    // Find by rating threshold
    Page<Product> findByRatingGreaterThanEqual(Double rating, Pageable pageable);

    // Free text keyword search across multiple fields
    @Query("SELECT p FROM Product p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.occasion) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.material) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.color) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByKeyword(@Param("keyword") String keyword);
}