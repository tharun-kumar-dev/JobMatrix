package com.jobmatrix.service;

import com.jobmatrix.model.User;
import com.jobmatrix.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Centralized helper for resolving the currently authenticated user.
 *
 * <p>This service replaces the duplicated {@code getCurrentUserId()} method
 * that previously lived in every controller. Controllers now inject this
 * service and call {@link #getCurrentUserId()} instead of re-implementing
 * the SecurityContext lookup.
 *
 * <p>The Spring Security context is populated by {@code JwtAuthenticationFilter}
 * on every request, so this service can safely read the current username and
 * translate it to a database user id.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Get the ID of the currently authenticated user.
     * Returns null if no user is authenticated or user not found in database.
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            return null;
        }
        Optional<User> user = userRepository.findByUsername(authentication.getName());
        return user.map(User::getId).orElse(null);
    }

    /**
     * Get the currently authenticated user entity.
     * Returns null if no user is authenticated or user not found in database.
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    /**
     * Get the username of the currently authenticated user.
     * Returns null if no user is authenticated.
     */
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return authentication.getName();
    }

    /**
     * Check if the current user has a specific role.
     */
    public boolean hasRole(String roleName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(roleName));
    }

    /**
     * Check if the current user is authenticated.
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null;
    }
}