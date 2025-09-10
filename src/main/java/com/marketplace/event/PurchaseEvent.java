package com.marketplace.event;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseEvent {
    private Long userId;
    private Long productId;
    private BigDecimal amount;
    private boolean success;
    private String message;
    private LocalDateTime timestamp;
}