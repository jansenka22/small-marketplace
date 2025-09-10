package com.marketplace.controller;

import com.marketplace.model.Product;
import com.marketplace.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product createdProduct = productService.createProduct(product);
        return ResponseEntity.ok(createdProduct);
    }

    @PostMapping("/{productId}/purchase")
    public ResponseEntity<Product> purchaseProduct(
            @PathVariable Long productId,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int quantity) {

        if (quantity <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Product product = productService.purchaseProduct(userId, productId, quantity);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProduct(@PathVariable Long productId) {
        Product product = productService.getProduct(productId);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
}