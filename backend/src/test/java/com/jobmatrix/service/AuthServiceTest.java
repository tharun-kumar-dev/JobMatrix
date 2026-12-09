package com.jobmatrix.service;

import com.jobmatrix.config.JwtTokenProvider;
import com.jobmatrix.dto.AuthResponse;
import com.jobmatrix.model.CandidateProfile;
import com.jobmatrix.model.EmployerProfile;
import com.jobmatrix.model.Role;
import com.jobmatrix.model.User;
import com.jobmatrix.repository.CandidateProfileRepository;
import com.jobmatrix.repository.EmployerProfileRepository;
import com.jobmatrix.repository.RoleRepository;
import com.jobmatrix.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 * Tests authentication, registration, and availability checking logic.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private CandidateProfileRepository candidateProfileRepository;

    @Mock
    private EmployerProfileRepository employerProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Role candidateRole;
    private Role employerRole;

    @BeforeEach
    void setUp() {
        candidateRole = new Role("ROLE_CANDIDATE");
        candidateRole.setId(1L);

        employerRole = new Role("ROLE_EMPLOYER");
        employerRole.setId(2L);

        testUser = new User("testuser", "test@example.com", "encodedPassword");
        testUser.setId(1L);
        Set<Role> roles = new HashSet<>();
        roles.add(candidateRole);
        testUser.setRoles(roles);
    }

    // ==================== AUTHENTICATE TESTS ====================

    @Test
    void authenticate_WithValidCredentials_ReturnsAuthResponse() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken("testuser", Set.of("ROLE_CANDIDATE")))
                .thenReturn("jwt.token.here");

        // When
        AuthResponse response = authService.authenticate("testuser", "password123");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt.token.here");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getRoles()).containsExactly("ROLE_CANDIDATE");

        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("password123", "encodedPassword");
        verify(jwtTokenProvider).generateToken("testuser", Set.of("ROLE_CANDIDATE"));
    }

    @Test
    void authenticate_WithInvalidUsername_ThrowsRuntimeException() {
        // Given
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> authService.authenticate("nonexistent", "password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(userRepository).findByUsername("nonexistent");
        verifyNoInteractions(passwordEncoder, jwtTokenProvider);
    }

    @Test
    void authenticate_WithInvalidPassword_ThrowsRuntimeException() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> authService.authenticate("testuser", "wrongPassword"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid credentials");

        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("wrongPassword", "encodedPassword");
        verifyNoInteractions(jwtTokenProvider);
    }

    @Test
    void authenticate_WithMultipleRoles_ReturnsAllRoles() {
        // Given
        Role adminRole = new Role("ROLE_ADMIN");
        adminRole.setId(3L);
        Set<Role> multipleRoles = new HashSet<>();
        multipleRoles.add(candidateRole);
        multipleRoles.add(adminRole);
        testUser.setRoles(multipleRoles);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken("testuser", Set.of("ROLE_CANDIDATE", "ROLE_ADMIN")))
                .thenReturn("jwt.token.here");

        // When
        AuthResponse response = authService.authenticate("testuser", "password123");

        // Then
        assertThat(response.getRoles()).containsExactlyInAnyOrder("ROLE_CANDIDATE", "ROLE_ADMIN");
    }

    // ==================== REGISTER TESTS ====================

    @Test
    void register_WithValidCandidateData_CreatesUserAndProfile() {
        // Given
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_CANDIDATE")).thenReturn(Optional.of(candidateRole));

        User savedUser = new User("newuser", "new@example.com", "encodedPassword");
        savedUser.setId(2L);
        savedUser.setRoles(Set.of(candidateRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        boolean result = authService.register("newuser", "new@example.com", "Password123!", "ROLE_CANDIDATE");

        // Then
        assertThat(result).isTrue();

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(passwordEncoder).encode("Password123!");
        verify(roleRepository).findByName("ROLE_CANDIDATE");
        verify(userRepository).save(any(User.class));
        verify(candidateProfileRepository).save(any(CandidateProfile.class));
        verifyNoInteractions(employerProfileRepository);
    }

    @Test
    void register_WithValidEmployerData_CreatesUserAndEmployerProfile() {
        // Given
        when(userRepository.existsByUsername("employer1")).thenReturn(false);
        when(userRepository.existsByEmail("employer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_EMPLOYER")).thenReturn(Optional.of(employerRole));

        User savedUser = new User("employer1", "employer@example.com", "encodedPassword");
        savedUser.setId(3L);
        savedUser.setRoles(Set.of(employerRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        boolean result = authService.register("employer1", "employer@example.com", "Password123!", "ROLE_EMPLOYER");

        // Then
        assertThat(result).isTrue();
        verify(employerProfileRepository).save(any(EmployerProfile.class));
        verifyNoInteractions(candidateProfileRepository);
    }

    @Test
    void register_WithNullRole_DefaultsToCandidate() {
        // Given
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_CANDIDATE")).thenReturn(Optional.of(candidateRole));

        User savedUser = new User("newuser", "new@example.com", "encodedPassword");
        savedUser.setId(2L);
        savedUser.setRoles(Set.of(candidateRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        boolean result = authService.register("newuser", "new@example.com", "Password123!", null);

        // Then
        assertThat(result).isTrue();
        verify(roleRepository).findByName("ROLE_CANDIDATE");
        verify(candidateProfileRepository).save(any(CandidateProfile.class));
    }

    @Test
    void register_WhenRoleNotFound_CreatesNewRole() {
        // Given
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_CANDIDATE")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(inv -> {
            Role r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });

        User savedUser = new User("newuser", "new@example.com", "encodedPassword");
        savedUser.setId(2L);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        boolean result = authService.register("newuser", "new@example.com", "Password123!", "ROLE_CANDIDATE");

        // Then
        assertThat(result).isTrue();
        verify(roleRepository).save(argThat(role -> "ROLE_CANDIDATE".equals(role.getName())));
    }

    @Test
    void register_WithDuplicateUsername_ThrowsRuntimeException() {
        // Given
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> authService.register("existinguser", "new@example.com", "Password123!", "ROLE_CANDIDATE"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Username is already taken");

        verify(userRepository).existsByUsername("existinguser");
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_WithDuplicateEmail_ThrowsRuntimeException() {
        // Given
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> authService.register("newuser", "existing@example.com", "Password123!", "ROLE_CANDIDATE"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Email is already in use");

        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any());
    }

    // ==================== AVAILABILITY CHECK TESTS ====================

    @Test
    void isUsernameAvailable_WhenUsernameDoesNotExist_ReturnsTrue() {
        // Given
        when(userRepository.existsByUsername("available")).thenReturn(false);

        // When
        boolean available = authService.isUsernameAvailable("available");

        // Then
        assertThat(available).isTrue();
        verify(userRepository).existsByUsername("available");
    }

    @Test
    void isUsernameAvailable_WhenUsernameExists_ReturnsFalse() {
        // Given
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        // When
        boolean available = authService.isUsernameAvailable("taken");

        // Then
        assertThat(available).isFalse();
        verify(userRepository).existsByUsername("taken");
    }

    @Test
    void isEmailAvailable_WhenEmailDoesNotExist_ReturnsTrue() {
        // Given
        when(userRepository.existsByEmail("available@example.com")).thenReturn(false);

        // When
        boolean available = authService.isEmailAvailable("available@example.com");

        // Then
        assertThat(available).isTrue();
        verify(userRepository).existsByEmail("available@example.com");
    }

    @Test
    void isEmailAvailable_WhenEmailExists_ReturnsFalse() {
        // Given
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        // When
        boolean available = authService.isEmailAvailable("taken@example.com");

        // Then
        assertThat(available).isFalse();
        verify(userRepository).existsByEmail("taken@example.com");
    }
}