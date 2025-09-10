package com.marketplace.event;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceEvent {
    private Long userId;
    private String eventType;
    private BigDecimal amount;
    private String description;
    private LocalDateTime timestamp;
    private boolean success;
}