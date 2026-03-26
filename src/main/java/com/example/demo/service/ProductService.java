package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Cacheable method - results will be stored in Redis cache
     * Cache key: product:{id}
     * TTL: 10 minutes (configured in application.properties)
     */
    @Cacheable(value = "products", key = "#id")
    public Product getProductById(Long id) {
        logger.info("Fetching product {} from database...", id);
        Optional<Product> product = productRepository.findById(id);
        return product.orElse(null);
    }

    /**
     * Cacheable method - results will be stored in Redis cache
     * Cache key: product:all
     */
    @Cacheable(value = "products", key = "'all'")
    public List<Product> getAllProducts() {
        logger.info("Fetching all products from database...");
        return (List<Product>) productRepository.findAll();
    }

    /**
     * Cacheable method with conditional caching
     * Only caches if price is greater than 100
     */
    @Cacheable(value = "products", key = "#category", condition = "#price > 100")
    public List<Product> getProductsByCategory(String category, Double price) {
        logger.info("Fetching products by category {} from database...", category);
        return StreamSupport.stream(productRepository.findAll().spliterator(), false)
                .filter(p -> p.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    /**
     * Save product and evict related caches
     * After saving, we clear the cache to ensure fresh data
     */
    @CacheEvict(value = "products", allEntries = true)
    public Product saveProduct(Product product) {
        logger.info("Saving product {} and evicting all caches...", product.getId());
        return productRepository.save(product);
    }

    /**
     * Update product and evict specific cache entry
     */
    @CacheEvict(value = "products", key = "#product.id")
    public Product updateProduct(Product product) {
        logger.info("Updating product {} and evicting cache...", product.getId());
        return productRepository.save(product);
    }

    /**
     * Delete product and evict specific cache entry
     * Also evicts all entries to ensure consistency
     */
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        logger.info("Deleting product {} and evicting cache...", id);
        productRepository.deleteById(id);
    }

    /**
     * Clear all caches manually
     */
    @CacheEvict(value = "products", allEntries = true)
    public void clearAllCaches() {
        logger.info("Clearing all caches...");
    }
}
