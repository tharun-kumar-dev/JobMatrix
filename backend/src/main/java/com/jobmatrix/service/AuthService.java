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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Service for authentication and user registration operations.
 *
 * <p>This service encapsulates all business logic related to:
 * <ul>
 *   <li>User authentication and JWT token generation</li>
 *   <li>User registration with role assignment</li>
 *   <li>Profile creation for new users</li>
 * </ul>
 *
 * <p>All methods are transactional to ensure data consistency.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       CandidateProfileRepository candidateProfileRepository,
                       EmployerProfileRepository employerProfileRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.employerProfileRepository = employerProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Authenticate a user and generate a JWT token.
     *
     * @param username the username to authenticate
     * @param password the password to verify
     * @return a map containing the JWT token and user details
     * @throws RuntimeException if authentication fails
     */
    @Transactional(readOnly = true)
    public AuthResponse authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(java.util.stream.Collectors.toSet());

        String token = jwtTokenProvider.generateToken(user.getUsername(), roles);

        return new AuthResponse(token, user.getUsername(), user.getId(), user.getEmail(), roles);
    }

    /**
     * Register a new user with the specified role.
     *
     * @param username the desired username
     * @param email the user's email
     * @param rawPassword the plain-text password (will be encoded)
     * @param roleName the role to assign (ROLE_CANDIDATE or ROLE_EMPLOYER)
     * @return true if registration successful
     * @throws RuntimeException if username or email already exists
     */
    @Transactional
    public boolean register(String username, String email, String rawPassword, String roleName) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already in use");
        }

        User user = new User(username, email, passwordEncoder.encode(rawPassword));

        // Assign or create role
        String roleStr = roleName != null ? roleName : "ROLE_CANDIDATE";
        Role role = roleRepository.findByName(roleStr)
                .orElseGet(() -> roleRepository.save(new Role(roleStr)));

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // Create profile based on role
        if ("ROLE_CANDIDATE".equals(roleStr)) {
            candidateProfileRepository.save(new CandidateProfile(savedUser.getId()));
        } else if ("ROLE_EMPLOYER".equals(roleStr)) {
            employerProfileRepository.save(new EmployerProfile(savedUser.getId()));
        }

        return true;
    }

    /**
     * Check if a username is available.
     */
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Check if an email is available.
     */
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }
}