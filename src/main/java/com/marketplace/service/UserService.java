package com.marketplace.service;

import com.marketplace.event.BalanceEvent;
import com.marketplace.model.User;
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
public class UserService {
    private final UserRepository userRepository;
    private final KafkaTemplate<String, BalanceEvent> kafkaTemplate;

    @Transactional
    public User topUpBalance(Long userId, BigDecimal amount) {
        User user = userRepository.findByIdWithLock(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setBalance(user.getBalance().add(amount));
        User savedUser = userRepository.save(user);

        BalanceEvent event = BalanceEvent.builder()
                .userId(userId)
                .eventType("TOP_UP")
                .amount(amount)
                .description("Balance top up")
                .timestamp(LocalDateTime.now())
                .success(true)
                .build();

        kafkaTemplate.send("balance-events", event);

        return savedUser;
    }

    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}