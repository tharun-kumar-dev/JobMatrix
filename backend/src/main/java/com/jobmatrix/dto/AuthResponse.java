package com.jobmatrix.dto;

import java.util.Set;

/**
 * Response returned after a successful login.
 *
 * <p>The JWT token is what the client stores and sends on subsequent
 * requests (in the Authorization header). The user id, email, and roles
 * are included so the frontend can populate the UI without an extra
 * profile request.
 */
public class AuthResponse {
    private String token;
    private String username;
    private Long userId;
    private String email;
    private Set<String> roles;

    public AuthResponse(String token, String username, Long userId, String email, Set<String> roles) {
        this.token = token;
        this.username = username;
        this.userId = userId;
        this.email = email;
        this.roles = roles;
    }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public Set<String> getRoles() { return roles; }
}