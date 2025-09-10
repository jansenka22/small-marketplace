package com.marketplace.service;

import com.marketplace.event.BalanceEvent;
import com.marketplace.event.PurchaseEvent;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;
import com.marketplace.repository.TransactionRepository;
import com.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private TransactionRepository transactionRepository;
    private UserRepository userRepository;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        userRepository = mock(UserRepository.class);
        transactionService = new TransactionService(transactionRepository, userRepository);
    }


    @Test
    void handleBalanceEvent_userExists_shouldSaveTransaction() {
        User user = User.builder().id(1L).balance(BigDecimal.valueOf(100)).build();
        BalanceEvent event = new BalanceEvent(1L, "TOP_UP", BigDecimal.valueOf(50), "Top-up", LocalDateTime.now(),true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        transactionService.handleBalanceEvent(event);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        Transaction savedTx = captor.getValue();

        assertEquals(user, savedTx.getUser());
        assertEquals(Transaction.TransactionType.TOP_UP, savedTx.getType());
        assertEquals(BigDecimal.valueOf(50), savedTx.getAmount());
        assertEquals("Top-up", savedTx.getDescription());
    }

    @Test
    void handleBalanceEvent_userNotFound_shouldNotSaveTransaction() {
        BalanceEvent event = new BalanceEvent(1L, "TOP_UP", BigDecimal.valueOf(50), "Top-up", LocalDateTime.now(),true);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        transactionService.handleBalanceEvent(event);

        verify(transactionRepository, never()).save(any(Transaction.class));
    }


    @Test
    void handlePurchaseEvent_successButUserNotFound_shouldThrowException() {
        PurchaseEvent event = new PurchaseEvent(1L, 1L, BigDecimal.valueOf(50), true,"SUCCESS", LocalDateTime.now());
        when(userRepository.findByIdWithLock(42L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> transactionService.handlePurchaseEvent(event));

        assertTrue(ex.getMessage().contains("User not found"));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void handlePurchaseEvent_successButInsufficientBalance_shouldThrowException() {
        User user = User.builder().id(1L).balance(BigDecimal.valueOf(5)).build();
        PurchaseEvent event = new PurchaseEvent(1L, 1L, BigDecimal.valueOf(50), true,"SUCCESS", LocalDateTime.now());

        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(user));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> transactionService.handlePurchaseEvent(event));

        assertTrue(ex.getMessage().contains("Insufficient balance"));
        verify(transactionRepository, never()).save(any());
    }

}
