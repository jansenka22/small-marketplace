package com.marketplace.service;

import com.marketplace.event.BalanceEvent;
import com.marketplace.event.PurchaseEvent;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;
import com.marketplace.repository.TransactionRepository;
import com.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @KafkaListener(topics = "balance-events", groupId = "transaction-group")
    @Transactional
    public void handleBalanceEvent(BalanceEvent event) {
        User user = userRepository.findById(event.getUserId()).orElse(null);
        if (user == null) {

            System.out.println("Warning: User not found for balance event: " + event.getUserId());
            return;
        }

        Transaction transaction = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.valueOf(event.getEventType()))
                .amount(event.getAmount())
                .description(event.getDescription())
                .timestamp(event.getTimestamp())
                .build();

        transactionRepository.save(transaction);
    }

    @KafkaListener(topics = "purchase-events", groupId = "transaction-group")
    @Transactional
    public void handlePurchaseEvent(PurchaseEvent event) {
        if (event.isSuccess()) {
            User user = userRepository.findByIdWithLock(event.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found during transaction recording: " + event.getUserId()));

            if (user.getBalance().compareTo(event.getAmount()) < 0) {
                throw new RuntimeException("Insufficient balance during transaction recording for user: " + event.getUserId());
            }

            user.setBalance(user.getBalance().subtract(event.getAmount()));
            userRepository.save(user);

            Transaction transaction = Transaction.builder()
                    .user(user)
                    .type(Transaction.TransactionType.PURCHASE)
                    .amount(event.getAmount().negate())
                    .description("Purchase of product: " + event.getProductId())
                    .timestamp(event.getTimestamp())
                    .build();

            transactionRepository.save(transaction);
        }
    }
}