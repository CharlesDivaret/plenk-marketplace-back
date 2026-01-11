package com.marketplace.pleenk_marketplace.config;


import com.marketplace.pleenk_marketplace.model.Product;
import com.marketplace.pleenk_marketplace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            log.info("Initializing products...");

            Product laptop = new Product(
                    null,
                    "PC 17\"",
                    "Ordinateur portable ",
                    new BigDecimal("1899.99"),
                    "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400",
                    10
            );

            Product headphones = new Product(
                    null,
                    "Casque Sans fil",
                    "Casque audio sans fil",
                    new BigDecimal("249.99"),
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400",
                    25
            );

            Product smartwatch = new Product(
                    null,
                    "Montre connectée",
                    "Montre connectée avec suivi d'activités",
                    new BigDecimal("0.99"),
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400",
                    15
            );

            productRepository.save(laptop);
            productRepository.save(headphones);
            productRepository.save(smartwatch);

            log.info("products initialized ");
        } else {
            log.info("Products already exist in database");
        }
    }
}