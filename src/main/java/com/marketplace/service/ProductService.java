package com.marketplace.service;

import com.marketplace.event.PurchaseEvent;
import com.marketplace.exception.BusinessException;
import com.marketplace.model.Product;
import com.marketplace.model.User;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    @Transactional
    public Product purchaseProduct(Long userId, Long productId, int quantity) {
        try {
            User user = userRepository.findByIdWithLock(userId)
                    .orElseThrow(() -> new BusinessException("User not found"));

            Product product = productRepository.findByIdWithLock(productId)
                    .orElseThrow(() -> new BusinessException("Product not found"));

            BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));


            if (product.getStockQuantity() < quantity) {
                throw new BusinessException("Insufficient stock");
            }

            if (user.getBalance().compareTo(totalAmount) < 0) {
                throw new BusinessException("Insufficient balance");
            }


            user.setBalance(user.getBalance().subtract(totalAmount));
            userRepository.save(user);


            product.setStockQuantity(product.getStockQuantity() - quantity);
            Product savedProduct = productRepository.save(product);

            PurchaseEvent event = PurchaseEvent.builder()
                    .userId(userId)
                    .productId(productId)
                    .amount(totalAmount)
                    .success(true)
                    .message("Purchase successful")
                    .timestamp(LocalDateTime.now())
                    .build();

            kafkaTemplate.send("purchase-events", event);

            return savedProduct;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Purchase failed: " + e.getMessage());
        }
    }

    public Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Product not found"));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}