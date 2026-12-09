package com.jobmatrix.config;

import com.jobmatrix.service.CustomUserDetailService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Spring Security filter that extracts and validates a JWT from the
 * Authorization header on every request.
 *
 * <p>Flow:
 * <ol>
 *   <li>Read the "Authorization: Bearer <token>" header.</li>
 *   <li>If present and valid, extract the username from the token claims.</li>
 *   <li>Load the user from the database and build a set of authorities
 *       from their roles.</li>
 *   <li>Create an {@code Authentication} object and store it in the
 *       {@code SecurityContextHolder} for the duration of the request.</li>
 * </ol>
 *
 * <p>This filter runs <strong>before</strong> the Spring Security filter chain
 * (because it extends {@code OncePerRequestFilter}), so controllers and
 * {@code @PreAuthorize} annotations see the populated authentication.
 *
 * <p>If the token is missing, malformed, expired, or invalid, the filter
 * simply does nothing - the request continues as an anonymous request.
 * The endpoint's {@code @PreAuthorize} will then reject it with 401/403
 * if authentication is required.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final CustomUserDetailService customUserDetailService;
    private final JwtTokenProvider tokenProvider;

    @Autowired
    public JwtAuthenticationFilter(CustomUserDetailService customUserDetailService,
                                   JwtTokenProvider tokenProvider) {
        this.customUserDetailService = customUserDetailService;
        this.tokenProvider = tokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getJwtFromRequest(request);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromToken(token);

            com.jobmatrix.model.User user = customUserDetailService.loadUserByAuthority(username);

            Set<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority(role.getName()))
                    .collect(Collectors.toSet());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}