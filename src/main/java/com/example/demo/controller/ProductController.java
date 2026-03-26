package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/products/{id}
     * Demonstrates @Cacheable - subsequent calls will hit Redis cache
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return product != null
                ? ResponseEntity.ok(product)
                : ResponseEntity.notFound().build();
    }

    /**
     * GET /api/products
     * Demonstrates @Cacheable with a fixed cache key
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * GET /api/products/category/{category}?price=150.0
     * Demonstrates @Cacheable with conditional caching
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(required = false) Double price) {
        List<Product> products;
        if (price != null) {
            products = productService.getProductsByCategory(category, price);
        } else {
            products = productService.getAllProducts().stream()
                    .filter(p -> p.getCategory().equals(category))
                    .toList();
        }
        return ResponseEntity.ok(products);
    }

    /**
     * POST /api/products
     * Demonstrates @CacheEvict - saves and clears cache
     */
    @PostMapping
    public ResponseEntity<Product> saveProduct(@RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(savedProduct);
    }

    /**
     * PUT /api/products
     * Demonstrates @CacheEvict - updates and clears cache
     */
    @PutMapping
    public ResponseEntity<Product> updateProduct(@RequestBody Product product) {
        Product updatedProduct = productService.updateProduct(product);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * DELETE /api/products/{id}
     * Demonstrates @CacheEvict - deletes and clears cache
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/products/cache/clear
     * Manually clear all caches
     */
    @DeleteMapping("/cache/clear")
    public ResponseEntity<Void> clearCache() {
        productService.clearAllCaches();
        return ResponseEntity.ok().build();
    }
}
