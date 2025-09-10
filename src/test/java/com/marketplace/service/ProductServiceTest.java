package com.marketplace.service;

import com.marketplace.event.PurchaseEvent;
import com.marketplace.exception.BusinessException;
import com.marketplace.model.Product;
import com.marketplace.model.User;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    @InjectMocks
    private ProductService productService;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setBalance(new BigDecimal("1000.00"));
        testUser.setVersion(0L);

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(new BigDecimal("100.00"));
        testProduct.setStockQuantity(10);
    }

    @Test
    void purchaseProduct_Success() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product result = productService.purchaseProduct(1L, 1L, 2);

        assertNotNull(result);
        assertEquals(8, result.getStockQuantity());
        assertEquals(new BigDecimal("800.00"), testUser.getBalance());

        verify(userRepository).findByIdWithLock(1L);
        verify(productRepository).findByIdWithLock(1L);
        verify(userRepository).save(testUser);
        verify(productRepository).save(testProduct);
        verify(kafkaTemplate).send(eq("purchase-events"), any(PurchaseEvent.class));
    }

    @Test
    void purchaseProduct_UserNotFound() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.purchaseProduct(1L, 1L, 1);
        });

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findByIdWithLock(1L);
        verify(productRepository, never()).findByIdWithLock(any());
    }

    @Test
    void purchaseProduct_ProductNotFound() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.purchaseProduct(1L, 1L, 1);
        });

        assertEquals("Product not found", exception.getMessage());
        verify(userRepository).findByIdWithLock(1L);
        verify(productRepository).findByIdWithLock(1L);
    }

    @Test
    void purchaseProduct_InsufficientStock() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testProduct));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.purchaseProduct(1L, 1L, 20);
        });

        assertEquals("Insufficient stock", exception.getMessage());
        verify(userRepository).findByIdWithLock(1L);
        verify(productRepository).findByIdWithLock(1L);
    }

    @Test
    void purchaseProduct_InsufficientBalance() {
        testUser.setBalance(new BigDecimal("50.00"));
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testProduct));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.purchaseProduct(1L, 1L, 1);
        });

        assertEquals("Insufficient balance", exception.getMessage());
        verify(userRepository).findByIdWithLock(1L);
        verify(productRepository).findByIdWithLock(1L);
    }

    @Test
    void getProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        Product result = productService.getProduct(1L);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).findById(1L);
    }

    @Test
    void getProduct_NotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.getProduct(1L);
        });

        assertEquals("Product not found", exception.getMessage());
        verify(productRepository).findById(1L);
    }

    @Test
    void createProduct_Success() {
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product result = productService.createProduct(testProduct);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).save(testProduct);
    }

    @Test
    void getAllProducts_Success() {
        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("Another Product");
        product2.setPrice(new BigDecimal("200.00"));
        product2.setStockQuantity(5);

        List<Product> products = Arrays.asList(testProduct, product2);
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productRepository).findAll();
    }

    @Test
    void purchaseProduct_KafkaEventSent() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.purchaseProduct(1L, 1L, 2);

        verify(kafkaTemplate).send(eq("purchase-events"), argThat(event -> {
            assertEquals(1L, event.getUserId());
            assertEquals(1L, event.getProductId());
            assertEquals(new BigDecimal("200.00"), event.getAmount());
            assertTrue(event.isSuccess());
            assertEquals("Purchase successful", event.getMessage());
            assertNotNull(event.getTimestamp());
            return true;
        }));
    }

    @Test
    void purchaseProduct_ExceptionHandling() {
        when(userRepository.findByIdWithLock(1L)).thenThrow(new RuntimeException("Database error"));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            productService.purchaseProduct(1L, 1L, 1);
        });

        assertTrue(exception.getMessage().contains("Purchase failed: Database error"));
    }
}