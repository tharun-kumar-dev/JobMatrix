package com.jobmatrix.controller;

import com.jobmatrix.dto.AuthResponse;
import com.jobmatrix.dto.LoginRequest;
import com.jobmatrix.dto.RegisterRequest;
import com.jobmatrix.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * REST controller for authentication and registration.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/auth/login - authenticate a user and return a JWT</li>
 *   <li>POST /api/auth/register - create a new user account</li>
 * </ul>
 *
 * <p>Security notes:
 * <ul>
 *   <li>Passwords are never returned to the client.</li>
 *   <li>Registration is open but the role is restricted to the allowed set
 *       (see {@link RegisterRequest} {@code @Pattern} constraint).</li>
 *   <li>A new user is created with an empty role set if the requested role
 *       does not exist yet (first-time setup convenience).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Authenticate a user and return a JWT token.
     *
     * <p>The {@code @Valid} annotation triggers bean validation on
     * {@link LoginRequest} (e.g. @NotBlank on username/password). If validation
     * fails, Spring's {@code MethodArgumentNotValidException} is handled by
     * {@link com.jobmatrix.exception.GlobalExceptionHandler}.
     *
     * <p>The token is signed with the configured HS512 secret and contains the
     * username and the user's roles as claims.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse response = authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
        return ResponseEntity.ok(response);
    }

    /**
     * Register a new user account.
     *
     * <p>Steps:
     * <ol>
     *   <li>Reject duplicate username or email (400 with a clear message).</li>
     *   <li>Encode the password with BCrypt - never store the raw value.</li>
     *   <li>Assign the requested role, defaulting to ROLE_CANDIDATE.</li>
     *   <li>Create an empty profile row (candidate or employer) so the user
     *       has a place to store their details.</li>
     * </ol>
     *
     * <p>The response is a plain success string rather than a token because
     * the user must log in separately after registering.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            authService.register(
                    registerRequest.getUsername(),
                    registerRequest.getEmail(),
                    registerRequest.getPassword(),
                    registerRequest.getRole()
            );
            return ResponseEntity.ok("User registered successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}