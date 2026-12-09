package com.jobmatrix.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for user registration.
 *
 * <p>This DTO carries bean-validation constraints ({@code @NotBlank}, {@code @Size},
 * {@code @Pattern}, {@code @Email}) that are enforced by Spring's
 * {@code @Valid} mechanism on the controller. When validation fails, a
 * {@code MethodArgumentNotValidException} is thrown and handled by
 * {@link com.jobmatrix.exception.GlobalExceptionHandler}, which returns a
 * 400 with the constraint violation messages.
 *
 * <p>The role is restricted to ROLE_CANDIDATE or ROLE_EMPLOYER via a regex
 * pattern - an attacker cannot register as ROLE_ADMIN.
 */
public class RegisterRequest {
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+$",
             message = "Password must contain at least one uppercase letter, one number, and one special character")
    private String password;

    @Pattern(regexp = "^(ROLE_CANDIDATE|ROLE_EMPLOYER)$", message = "Role must be ROLE_CANDIDATE or ROLE_EMPLOYER")
    @NotBlank(message = "Role is required")
    private String role; // ROLE_CANDIDATE, ROLE_EMPLOYER

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}