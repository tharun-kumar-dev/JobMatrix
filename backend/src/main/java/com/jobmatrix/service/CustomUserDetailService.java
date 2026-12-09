package com.jobmatrix.service;

import com.jobmatrix.model.User;
import com.jobmatrix.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Bridges Spring Security's {@code UserDetailsService} contract with our
 * {@link com.jobmatrix.model.User} entity.
 *
 * <p>Two methods:
 * <ul>
 *   <li>{@code loadUserByUsername} - called by Spring Security's
 *       {@code DaoAuthenticationProvider} during login (password-based auth).
 *       Returns a minimal {@code UserDetails} with username, BCrypt hash, and
 *       authorities.</li>
 *   <li>{@code loadUserByAuthority} - called by {@code JwtAuthenticationFilter}
 *       after a JWT is validated. Returns the full {@link com.jobmatrix.model.User}
 *       entity so the filter can build authorities from the current roles.
 *       This is needed because JWT auth does not re-verify the password.</li>
 * </ul>
 *
 * <p>Both methods throw {@code UsernameNotFoundException} if the user is
 * missing, which Spring Security converts to a 401.
 */
@Service
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

    public User loadUserByAuthority(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}