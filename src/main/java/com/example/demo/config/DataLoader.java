package com.example.demo.config;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final ProductRepository productRepository;

    @Autowired
    public DataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Initialize with sample products if database is empty
        if (productRepository.count() == 0) {
            logger.info("Initializing database with sample products...");

            Product p1 = new Product(1L, "Laptop", "Electronics", 1299.99);
            Product p2 = new Product(2L, "Smartphone", "Electronics", 899.99);
            Product p3 = new Product(3L, "Book", "Books", 29.99);
            Product p4 = new Product(4L, "Coffee Maker", "Home", 199.99);
            Product p5 = new Product(5L, "Desk Chair", "Furniture", 349.99);

            productRepository.save(p1);
            productRepository.save(p2);
            productRepository.save(p3);
            productRepository.save(p4);
            productRepository.save(p5);

            logger.info("Sample products loaded successfully!");
        } else {
            logger.info("Database already contains {} products", productRepository.count());
        }
    }
}
