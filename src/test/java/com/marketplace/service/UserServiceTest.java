package com.marketplace.service;

import com.marketplace.event.BalanceEvent;
import com.marketplace.model.User;
import com.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private KafkaTemplate<String, BalanceEvent> kafkaTemplate;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        userService = new UserService(userRepository, kafkaTemplate);
    }


    @Test
    void topUpBalance_userExists_shouldUpdateBalanceAndSendEvent() {
        User user = User.builder().id(1L).balance(BigDecimal.valueOf(100)).build();

        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = userService.topUpBalance(1L, BigDecimal.valueOf(50));

        assertEquals(BigDecimal.valueOf(150), updated.getBalance());

        verify(userRepository).save(user);

        ArgumentCaptor<BalanceEvent> captor = ArgumentCaptor.forClass(BalanceEvent.class);
        verify(kafkaTemplate).send(eq("balance-events"), captor.capture());
        BalanceEvent sentEvent = captor.getValue();

        assertEquals(1L, sentEvent.getUserId());
        assertEquals("TOP_UP", sentEvent.getEventType());
        assertEquals(BigDecimal.valueOf(50), sentEvent.getAmount());
        assertTrue(sentEvent.isSuccess());
    }

    @Test
    void topUpBalance_userNotFound_shouldThrowException() {
        when(userRepository.findByIdWithLock(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.topUpBalance(99L, BigDecimal.TEN));

        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(kafkaTemplate);
    }


    @Test
    void getUser_userExists_shouldReturnUser() {
        User user = User.builder().id(1L).balance(BigDecimal.valueOf(100)).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUser(1L);

        assertEquals(user, result);
    }

    @Test
    void getUser_userNotFound_shouldThrowException() {
        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getUser(42L));

        assertEquals("User not found", ex.getMessage());
    }


    @Test
    void createUser_shouldSaveAndReturnUser() {
        User user = User.builder().id(1L).balance(BigDecimal.ZERO).build();
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertEquals(user, result);
        verify(userRepository).save(user);
    }


    @Test
    void getAllUsers_shouldReturnListOfUsers() {
        User u1 = User.builder().id(1L).balance(BigDecimal.TEN).build();
        User u2 = User.builder().id(2L).balance(BigDecimal.ONE).build();
        when(userRepository.findAll()).thenReturn(List.of(u1, u2));

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertTrue(result.contains(u1));
        assertTrue(result.contains(u2));
    }
}
