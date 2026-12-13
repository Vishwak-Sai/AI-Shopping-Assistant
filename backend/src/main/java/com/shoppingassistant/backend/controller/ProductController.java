package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Product;
import com.shoppingassistant.backend.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ==============================
    // CREATE PRODUCT
    // POST /api/products
    // ==============================
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestBody Product product) {

        Product createdProduct =
                productService.createProduct(product);

        return ResponseEntity.ok(createdProduct);
    }

    // ==============================
    // GET ALL PRODUCTS
    // GET /api/products
    // ==============================
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {

        List<Product> products =
                productService.getAllProducts();

        return ResponseEntity.ok(products);
    }

    // ==============================
    // GET PRODUCT BY ID
    // GET /api/products/{id}
    // ==============================
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long id) {

        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==============================
    // ADVANCED SEARCH WITH FILTERS
    // GET /api/products/advanced-search
    // ==============================
    @GetMapping("/advanced-search")
    public ResponseEntity<Page<Product>> advancedSearch(

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(required = false)
            String color,

            @RequestParam(required = false)
            String size,

            @RequestParam(required = false)
            String brand,

            @RequestParam(required = false)
            String gender,

            @RequestParam(required = false)
            String occasion,

            @RequestParam(required = false)
            String material,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size_param,

            @RequestParam(defaultValue = "id")
            String sortBy,

            @RequestParam(defaultValue = "ASC")
            String sortDirection) {

        Sort.Direction direction = Sort.Direction.ASC;
        if (sortDirection.equalsIgnoreCase("DESC")) {
            direction = Sort.Direction.DESC;
        }

        Pageable pageable = PageRequest.of(
                page,
                size_param,
                Sort.by(direction, sortBy)
        );

        Page<Product> products =
                productService.advancedSearch(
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

        return ResponseEntity.ok(products);
    }

    // ==============================
    // SEARCH PRODUCTS (BACKWARD COMPATIBLE)
    // GET /api/products/search
    // ==============================
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            BigDecimal maxPrice) {

        List<Product> products =
                productService.searchProducts(
                        category,
                        maxPrice
                );

        return ResponseEntity.ok(products);
    }

    // ==============================
    // UPDATE PRODUCT
    // PUT /api/products/{id}
    // ==============================
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(

            @PathVariable Long id,

            @RequestBody Product product) {

        return productService.updateProduct(id, product)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==============================
    // DELETE PRODUCT
    // DELETE /api/products/{id}
    // ==============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        boolean deleted =
                productService.deleteProduct(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}