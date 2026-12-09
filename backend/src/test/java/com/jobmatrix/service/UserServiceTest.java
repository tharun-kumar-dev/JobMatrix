package com.jobmatrix.service;

import com.jobmatrix.model.User;
import com.jobmatrix.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * Tests user management operations and statistics.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password");
        testUser.setId(1L);
    }

    @Test
    void getAllUsers_ReturnsAllUsers() {
        // Given
        User user2 = new User("user2", "user2@example.com", "password2");
        user2.setId(2L);
        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertThat(result).hasSize(2);
        verify(userRepository).findAll();
    }

    @Test
    void getAllUsers_WhenEmpty_ReturnsEmptyList() {
        // Given
        when(userRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getTotalUsers_ReturnsUserCount() {
        // Given
        when(userRepository.count()).thenReturn(1500L);

        // When
        long count = userService.getTotalUsers();

        // Then
        assertThat(count).isEqualTo(1500L);
        verify(userRepository).count();
    }

    @Test
    void getTotalUsers_WhenNoUsers_ReturnsZero() {
        // Given
        when(userRepository.count()).thenReturn(0L);

        // When
        long count = userService.getTotalUsers();

        // Then
        assertThat(count).isZero();
    }

    @Test
    void deleteUser_WhenUserExists_DeletesUser() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = userService.deleteUser(1L);

        // Then
        assertThat(result).isTrue();
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_WhenUserNotExists_ReturnsFalse() {
        // Given
        when(userRepository.existsById(999L)).thenReturn(false);

        // When
        boolean result = userService.deleteUser(999L);

        // Then
        assertThat(result).isFalse();
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteUser_WhenUserIdZero_ReturnsFalse() {
        // Given
        when(userRepository.existsById(0L)).thenReturn(false);

        // When
        boolean result = userService.deleteUser(0L);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void deleteUser_WhenUserIdNegative_ReturnsFalse() {
        // Given
        when(userRepository.existsById(-1L)).thenReturn(false);

        // When
        boolean result = userService.deleteUser(-1L);

        // Then
        assertThat(result).isFalse();
    }
}