package com.jobmatrix.service;

import com.jobmatrix.model.User;
import com.jobmatrix.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for user management operations.
 *
 * <p>This service encapsulates business logic for:
 * <ul>
 *   <li>User count and statistics</li>
 *   <li>User deletion (admin only)</li>
 * </ul>
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Get all users (admin only).
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get total number of users.
     */
    @Transactional(readOnly = true)
    public long getTotalUsers() {
        return userRepository.count();
    }

    /**
     * Delete a user (admin only).
     */
    @Transactional
    public boolean deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            return false;
        }
        userRepository.deleteById(userId);
        return true;
    }
}