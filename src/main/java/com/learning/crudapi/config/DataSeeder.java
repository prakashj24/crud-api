package com.learning.crudapi.config;

import com.learning.crudapi.product.Product;
import com.learning.crudapi.product.ProductRepository;
import com.learning.crudapi.user.Role;
import com.learning.crudapi.user.User;
import com.learning.crudapi.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds demo data on startup so the API is immediately explorable. Because the
 * H2 database is in-memory, this runs fresh on every boot.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User("Admin User", "admin@example.com",
                    passwordEncoder.encode("admin12345"), Role.ADMIN));
            userRepository.save(new User("Ada Lovelace", "ada@example.com",
                    passwordEncoder.encode("user12345"), Role.USER));
            log.info("Seeded users: admin@example.com / admin12345 (ADMIN), ada@example.com / user12345 (USER)");
        }

        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                    new Product("Mechanical Keyboard", "Hot-swappable 75% mechanical keyboard",
                            "KB-75-BLK", new BigDecimal("129.99"), 50, "Electronics"),
                    new Product("Wireless Mouse", "Ergonomic 6-button wireless mouse",
                            "MS-ERG-01", new BigDecimal("49.50"), 120, "Electronics"),
                    new Product("USB-C Hub", "7-in-1 USB-C hub with HDMI and PD",
                            "HUB-7IN1", new BigDecimal("39.99"), 80, "Accessories"),
                    new Product("Noise-Cancelling Headphones", "Over-ear ANC headphones",
                            "HP-ANC-22", new BigDecimal("199.00"), 35, "Audio"),
                    new Product("Laptop Stand", "Aluminium adjustable laptop stand",
                            "STD-ALU-09", new BigDecimal("34.95"), 0, "Accessories")
            ));
            log.info("Seeded {} demo products", productRepository.count());
        }
    }
}
