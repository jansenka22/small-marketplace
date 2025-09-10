package com.marketplace.config;

import com.marketplace.model.Product;
import com.marketplace.model.User;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @PostConstruct
    public void init() {

        User user1 = User.builder()
                .username("andy_andy")
                .email("andy@example.com")
                .balance(BigDecimal.ZERO)
                .build();

        User user2 = User.builder()
                .username("budy_dybu")
                .email("budy@example.com")
                .balance(BigDecimal.ZERO)
                .build();

        userRepository.save(user1);
        userRepository.save(user2);

        Product product1 = Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(999.99))
                .stockQuantity(10)
                .build();

        Product product2 = Product.builder()
                .name("Smartphone")
                .price(BigDecimal.valueOf(499.99))
                .stockQuantity(20)
                .build();

        productRepository.save(product1);
        productRepository.save(product2);
    }
}